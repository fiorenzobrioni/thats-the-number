package com.callbackdev.thatsthenumber.core.designsystem.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.callbackdev.thatsthenumber.core.designsystem.R
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Sharing a result (PLANNING.md §4.16, §7.19): the picture, shown as it will be sent, and two ways
 * to send it: as the picture, through a `FileProvider` (no permission), or as the text any messaging
 * app takes. Both without the number; the system's chooser picks where it goes.
 *
 * @param line the sheet's own line, and [description] the picture as TalkBack reads it: each says what
 *   the game's picture leaves out.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareSheet(
    spec: PictureSpec,
    text: String,
    onDismiss: () -> Unit,
    line: String = stringResource(R.string.share_sheet_line),
    description: String = stringResource(R.string.share_picture_description),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val title = stringResource(R.string.end_share)
    var drawn by remember(spec) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(spec) {
        drawn = withContext(Dispatchers.Default) { ResultPicture.draw(context, spec) }
    }
    // Read here, outside the sheet: its content is composed in the sheet's own window, where a
    // state read only inside was seen not to draw again when the picture came (PLANNING.md §15).
    val picture = drawn
    // Opened whole, never half: the picture is the sheet.
    val sheet = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet, modifier = Modifier.testTag(PageTags.SHEET)) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(
                text = line,
                style = MaterialTheme.typography.bodyMedium.balanced(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            val frame = RoundedCornerShape(20.dp)
            // The picture at its own proportions, as large as the sheet allows on a phone held upright.
            Box(
                Modifier
                    .heightIn(max = PREVIEW_HEIGHT)
                    .aspectRatio(ResultPicture.WIDTH / ResultPicture.HEIGHT.toFloat())
                    .clip(frame)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, frame),
            ) {
                picture?.let { shown ->
                    Image(
                        bitmap = remember(shown) { shown.asImageBitmap() },
                        contentDescription = description,
                        modifier = Modifier.fillMaxWidth().testTag(PageTags.PICTURE),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val shown = picture ?: return@Button
                        scope.launch {
                            val sent = withContext(Dispatchers.IO) { sharePicture(context, shown, title) }
                            if (sent) onDismiss()
                        }
                    },
                    enabled = picture != null,
                    colors = inkButtonColors(),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag(PageTags.SHARE_PICTURE),
                ) {
                    Text(stringResource(R.string.share_picture), style = MaterialTheme.typography.titleMedium)
                }
                OutlinedButton(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                        runCatching { context.startActivity(Intent.createChooser(send, title)) }
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag(PageTags.SHARE_TEXT),
                ) {
                    Text(
                        stringResource(R.string.share_as_text),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/** The picture written to the cache's one shared folder and handed to the chooser, with a read grant. */
private fun sharePicture(context: Context, picture: Bitmap, title: String): Boolean = try {
    val folder = File(context.cacheDir, SHARED_FOLDER).apply { mkdirs() }
    val file = File(folder, PICTURE_FILE)
    file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, context.packageName + AUTHORITY_SUFFIX, file)
    val send = Intent(Intent.ACTION_SEND)
        .setType("image/png")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri(PICTURE_FILE, uri)
    context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: IOException) {
    false
} catch (_: IllegalArgumentException) {
    false
} catch (_: ActivityNotFoundException) {
    false
}

/** The cache's folder the provider serves (`res/xml/share_paths.xml`), and the picture's name in it. */
private const val SHARED_FOLDER = "shared"
private const val PICTURE_FILE = "thats-the-number.png"
private const val AUTHORITY_SUFFIX = ".share"
private val PREVIEW_HEIGHT = 420.dp
