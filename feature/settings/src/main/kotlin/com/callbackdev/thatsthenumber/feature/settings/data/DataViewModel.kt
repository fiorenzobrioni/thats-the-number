package com.callbackdev.thatsthenumber.feature.settings.data

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.BackupRepository
import com.callbackdev.thatsthenumber.core.data.DataContents
import com.callbackdev.thatsthenumber.core.domain.backup.Backup
import com.callbackdev.thatsthenumber.core.domain.backup.BackupCodec
import com.callbackdev.thatsthenumber.core.domain.backup.BackupRead
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Provider

/** What Your data is doing now (PLANNING.md §7.18); each holds the buttons until it is done. */
enum class DataTask { SAVING, READING, RESTORING }

/** Why a copy could not be saved or brought back (PLANNING.md §7.18): each its own sentence. */
enum class DataFailure {
    /** The file could not be written: the place refused it, or ran out of room. */
    WRITE,

    /** The file could not be opened or read, or is far too large to be a copy. */
    READ,

    /** Not a file the app wrote. */
    NOT_A_BACKUP,

    /** A copy from a newer version: this one needs an update to read it. */
    TOO_NEW,

    /** A copy cut short, or changed into something the app never writes (PLANNING.md §4.15). */
    DAMAGED,

    /** The copy was read and checked, and writing it failed: nothing of it was kept. */
    RESTORE,
}

/** What the last copy saved or read came to, said under its card until it is closed. */
sealed interface DataOutcome {
    /** A copy written to [file], as the file app names it (none when it would not say). */
    data class Saved(val file: String?) : DataOutcome

    data class Restored(val contents: DataContents) : DataOutcome

    data class Failed(val reason: DataFailure) : DataOutcome

    /** Whether it came from a copy saved, said under "Keep a copy"; else under "Bring one back". */
    val saving: Boolean get() = this is Saved || (this is Failed && reason == DataFailure.WRITE)
}

/** A copy read and checked, waiting for the player's yes: what it holds, and the day it was saved. */
data class RestorePreview(val backup: Backup, val contents: DataContents, val savedOn: LocalDate)

/**
 * Your data, from what this phone holds and what the page is doing (PLANNING.md §7.18).
 *
 * @property preview a copy read and checked, asked about before anything is written.
 */
data class DataUiState(
    val contents: DataContents,
    val task: DataTask? = null,
    val outcome: DataOutcome? = null,
    val preview: RestorePreview? = null,
)

/**
 * Your data (PLANNING.md §4.15, §7.18): a copy saved to a file, a copy brought back. The files come
 * from the Storage Access Framework, so the app asks for no permission and sends nothing: the
 * player picks where a copy goes and which one is opened. A copy is read whole and checked first,
 * then asked about, and nothing is written before the player's yes.
 */
@HiltViewModel
class DataViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val backups: BackupRepository,
    private val calendar: Provider<DailyCalendar>,
) : ViewModel() {
    private val task = MutableStateFlow<DataTask?>(null)
    private val outcome = MutableStateFlow<DataOutcome?>(null)
    private val preview = MutableStateFlow<RestorePreview?>(null)

    /** Null until what the phone holds is counted: a page drawn before would say it holds nothing. */
    val state: StateFlow<DataUiState?> = combine(backups.contents, task, outcome, preview, ::DataUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), null)

    /** The name the system's file picker offers, today's: `thatsthenumber-backup-2027-01-14.json`. */
    fun fileName(): String = BackupCodec.fileName(calendar.get().today())

    /** Writes the whole copy to [uri], a file the player just made. */
    fun save(uri: Uri) = run(DataTask.SAVING) {
        val backup = backups.backup(appVersion())
        if (write(uri, BackupCodec.encode(backup))) {
            DataOutcome.Saved(displayName(uri))
        } else {
            DataOutcome.Failed(DataFailure.WRITE)
        }
    }

    /** Reads [uri] whole and, when it is a copy this version can take, asks about it. */
    fun read(uri: Uri) = run(DataTask.READING) {
        val text = readText(uri) ?: return@run DataOutcome.Failed(DataFailure.READ)
        when (val read = BackupCodec.decode(text)) {
            is BackupRead.Ok -> {
                if (!backups.fits(read.backup)) return@run DataOutcome.Failed(DataFailure.DAMAGED)
                preview.value = RestorePreview(read.backup, backups.contentsOf(read.backup), savedOn(read.backup))
                null
            }

            BackupRead.NotABackup -> DataOutcome.Failed(DataFailure.NOT_A_BACKUP)

            is BackupRead.TooNew -> DataOutcome.Failed(DataFailure.TOO_NEW)

            BackupRead.Damaged -> DataOutcome.Failed(DataFailure.DAMAGED)
        }
    }

    /** The player said yes: this phone's games, milestones and choices are the copy's. */
    fun confirmRestore() {
        val pending = preview.value ?: return
        preview.value = null
        run(DataTask.RESTORING) {
            try {
                DataOutcome.Restored(backups.restore(pending.backup))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // The transaction kept nothing of it: say so, rather than leave the player guessing.
                DataOutcome.Failed(DataFailure.RESTORE)
            }
        }
    }

    /** "Not now": the copy is let go, and nothing is changed. */
    fun cancelRestore() {
        preview.value = null
    }

    fun dismissOutcome() {
        outcome.value = null
    }

    /** One task at a time; its outcome takes the last one's place. */
    private fun run(kind: DataTask, work: suspend () -> DataOutcome?) {
        if (task.value != null) return
        task.value = kind
        outcome.value = null
        // Off the main thread, and to its end even if the page is left meanwhile: a file half
        // written, or a restore stopped between its games and its choices, is worse than one done.
        viewModelScope.launch(Dispatchers.Default) {
            try {
                outcome.value = withContext(NonCancellable) { work() }
            } finally {
                task.value = null
            }
        }
    }

    /** The day a copy was saved, in the zone it was saved in. */
    private fun savedOn(backup: Backup): LocalDate {
        val zone = try {
            ZoneId.of(backup.zone)
        } catch (_: DateTimeException) {
            calendar.get().zone()
        }
        return Instant.ofEpochMilli(backup.exportedAtMillis).atZone(zone).toLocalDate()
    }

    private suspend fun write(uri: Uri, text: String): Boolean = withContext(Dispatchers.IO) {
        try {
            // "wt": a file picked again is replaced, not written over its old end.
            context.contentResolver.openOutputStream(uri, "wt")
                ?.use { it.write(text.toByteArray(Charsets.UTF_8)) } != null
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private suspend fun readText(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                // Far past years of games: a larger file is not a copy, and is not read whole into
                // memory to find that out.
                val bytes = input.readNBytes(MAX_BACKUP_BYTES + 1)
                if (bytes.size > MAX_BACKUP_BYTES) null else bytes.toString(Charsets.UTF_8)
            }
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }

    /** The file's name as the player's file app shows it, for the line that says where it went. */
    private fun displayName(uri: Uri): String? = try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    } catch (_: RuntimeException) {
        null
    } ?: uri.lastPathSegment?.takeIf { uri.scheme == "file" }

    /** The version name the copy says it was saved by. */
    private fun appVersion(): String = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    } catch (_: PackageManager.NameNotFoundException) {
        ""
    }

    private companion object {
        const val STOP_AFTER_MILLIS = 5_000L

        /** A year of every game, every day, is a few hundred kilobytes. */
        const val MAX_BACKUP_BYTES = 32 * 1024 * 1024
    }
}
