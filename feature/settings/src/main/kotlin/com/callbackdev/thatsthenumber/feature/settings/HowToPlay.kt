package com.callbackdev.thatsthenumber.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.GameActionKey
import com.callbackdev.thatsthenumber.core.designsystem.components.GameKey
import com.callbackdev.thatsthenumber.core.designsystem.components.GameTile
import com.callbackdev.thatsthenumber.core.designsystem.components.SlideTile
import com.callbackdev.thatsthenumber.core.designsystem.components.TileLook
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.LatticeShares
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.RIM_WIDTH
import com.callbackdev.thatsthenumber.core.designsystem.theme.SlideTones
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.latticeColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/**
 * How to play (PLANNING.md §7.23; Open 62), Settings' first card, for whoever comes back after a
 * while and wants the rules again: no guide, a part a game, its name, its rule in two lines and a
 * small picture drawn with the game's own pieces, at rest and said to TalkBack as an example; then
 * the guided first game again, a quiet button.
 */
@Composable
internal fun HowToPlay(onPlayGuided: () -> Unit, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    val title = stringResource(R.string.how_title)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = GroupShape,
        modifier = modifier
            .fillMaxWidth()
            .testTag(SettingsTags.HOW_TO_PLAY),
    ) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title.uppercase(locale),
                style = ThatsTheNumberTheme.type.eyebrow,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = title
                    heading()
                },
            )
            Spacer(Modifier.height(20.dp))
            GamePart(gameName(GameKind.TARGET), R.string.how_target) { TargetPicture() }
            Spacer(Modifier.height(28.dp))
            GamePart(gameName(GameKind.RIDDLE), R.string.how_riddle) { RiddlePicture() }
            Spacer(Modifier.height(28.dp))
            GamePart(DSR.string.slide_name, R.string.how_slide) { SlidePicture() }
            Spacer(Modifier.height(28.dp))
            GamePart(DSR.string.lattice_name, R.string.how_lattice) { LatticePicture() }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = onPlayGuided,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(SettingsTags.PLAY_GUIDED),
            ) {
                Text(stringResource(R.string.how_again), textAlign = TextAlign.Center)
            }
        }
    }
}

/** A game's part: its name, its rule, its picture. */
@Composable
private fun GamePart(@StringRes name: Int, @StringRes rule: Int, picture: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(name),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(rule),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        picture()
    }
}

/**
 * Target's picture: the mark's gesture, 2 × 3 = 6. The two tiles in the ink blue, the × key
 * neutral, an `=` in the quiet ink, and the 6 they make chosen in amber, the picture's one amber.
 */
@Composable
private fun TargetPicture() {
    val numbers = numberFormat()
    val two = numbers.format(2)
    val three = numbers.format(3)
    val six = numbers.format(6)
    val said = stringResource(R.string.how_target_said, two, three, six)
    Row(
        Modifier
            .testTag(SettingsTags.TARGET_PICTURE)
            .clearAndSetSemantics { contentDescription = said },
        horizontalArrangement = Arrangement.spacedBy(PICTURE_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GameTile(two, TileLook.NUMBER, size = PIECE)
        GameKey(symbol = TIMES, label = TIMES, onClick = null, modifier = Modifier.size(PIECE))
        GameTile(three, TileLook.NUMBER, size = PIECE)
        Equals()
        GameTile(six, TileLook.CHOSEN, size = PIECE)
    }
}

/** The `=` of a picture, in the quiet ink. */
@Composable
private fun Equals() {
    Text(
        text = "=",
        style = ThatsTheNumberTheme.type.tileSymbol.copy(fontWeight = FontWeight.SemiBold),
        fontSize = with(LocalDensity.current) { (PIECE * EQUALS).toSp() },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * Slide's picture (PLANNING.md §7.23), its two rules one under the other, in Slide's own tiles and tones
 * (§7.2) and its page's own key (§7.25): 2 and 2 pushed left make a 4; in Quotients, 12 and 3 leave a 4.
 */
@Composable
private fun SlidePicture() {
    val said = stringResource(R.string.how_slide_said, "2", "4", "12", "3")
    Column(
        Modifier
            .testTag(SettingsTags.SLIDE_PICTURE)
            .clearAndSetSemantics { contentDescription = said },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SlidePush(2 to 0, 2 to 0, 4 to 1)
        SlidePush(12 to 2, 3 to 0, 4 to 1)
    }
}

/** Two tiles side by side, the key that pushes them left, and what they leave; each its number and its tone's step. */
@Composable
private fun SlidePush(first: Pair<Int, Int>, second: Pair<Int, Int>, made: Pair<Int, Int>) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PICTURE_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for ((value, step) in listOf(first, second)) SlideTile(value, SlideTones.of(step), size = PIECE)
        // Its label is never heard: the picture is one sentence.
        GameActionKey(GameIcons.ArrowLeft, label = "", onClick = null, modifier = Modifier.size(PIECE))
        Equals()
        SlideTile(made.first, SlideTones.of(made.second), size = PIECE)
    }
}

/**
 * The Riddle's picture: three cells of the board, as the board draws them (PLANNING.md §7.2,
 * §7.4): 50 tried, its arrow down; 25 tried, its arrow up; 37, the number found.
 */
@Composable
private fun RiddlePicture() {
    val numbers = numberFormat()
    val fifty = numbers.format(50)
    val twentyFive = numbers.format(25)
    val found = numbers.format(37)
    val said = stringResource(R.string.how_riddle_said, fifty, twentyFive, found)
    Row(
        Modifier
            .testTag(SettingsTags.RIDDLE_PICTURE)
            .clearAndSetSemantics { contentDescription = said },
        horizontalArrangement = Arrangement.spacedBy(PICTURE_GAP),
    ) {
        Cell(fifty, PieceColors.Number, PieceColors.OnNumber, arrow = LOWER, rim = numberRim())
        Cell(twentyFive, PieceColors.Number, PieceColors.OnNumber, arrow = HIGHER, rim = numberRim())
        Cell(found, PieceColors.Chosen, PieceColors.OnChosen, arrow = null, rim = null)
    }
}

/**
 * The Lattice's picture: two neighbours of a grid, 3 given and 12, the sign between them looking at the 3,
 * and beside them 4 and 6 with none, as its board draws them (PLANNING.md §7.2, §7.28).
 */
@Composable
private fun LatticePicture() {
    val numbers = numberFormat()
    val (three, twelve, four, six) = listOf(3, 12, 4, 6).map { numbers.format(it) }
    val said = stringResource(R.string.how_lattice_said, three, twelve, four, six)
    Row(
        Modifier
            .testTag(SettingsTags.LATTICE_PICTURE)
            .clearAndSetSemantics { contentDescription = said },
        horizontalArrangement = Arrangement.spacedBy(NEIGHBOURS_GAP),
    ) {
        Neighbours(three, twelve, given = true, sign = true)
        Neighbours(four, six, given = false, sign = false)
    }
}

/** Two cells side by side on the grid's ground; the first a number [given], or as open as the second. */
@Composable
private fun Neighbours(first: String, second: String, given: Boolean, sign: Boolean) {
    val colors = latticeColors()
    val margin = LATTICE_CELL * LatticeShares.MARGIN
    val side = LATTICE_CELL - margin * 2
    Row(
        Modifier
            .background(colors.board, RoundedCornerShape(side * TILE_CORNER_PERCENT / 100 + margin))
            .drawWithContent {
                drawContent()
                if (sign) {
                    // On the border between the two, its tip toward the one that divides.
                    val pitch = LATTICE_CELL.toPx()
                    val tip = pitch * LatticeShares.SIGN_DEPTH
                    val half = pitch * LatticeShares.SIGN_HEIGHT
                    val path = Path().apply {
                        moveTo(center.x + tip, center.y - half)
                        lineTo(center.x - tip, center.y)
                        lineTo(center.x + tip, center.y + half)
                    }
                    val stroke =
                        Stroke(pitch * LatticeShares.SIGN_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    drawPath(path, colors.ink, style = stroke)
                }
            }
            .padding(margin),
        horizontalArrangement = Arrangement.spacedBy(margin * 2),
    ) {
        if (given) GameTile(first, TileLook.NUMBER, size = side) else OpenCell(first, side)
        OpenCell(second, side)
    }
}

/** An open cell with its number, sized as the given one's beside it. */
@Composable
private fun OpenCell(number: String, side: Dp) = Cell(
    number = number,
    ground = latticeColors().open,
    ink = latticeColors().ink,
    arrow = null,
    rim = null,
    size = side,
    figures = OPEN_FIGURES,
)

/** One cell of the board at rest, in the board's shares of its side. */
@Composable
private fun Cell(
    number: String,
    ground: Color,
    ink: Color,
    arrow: String?,
    rim: Color?,
    size: Dp = PIECE,
    figures: Float = FIGURES,
) {
    val density = LocalDensity.current
    val shape = RoundedCornerShape(TILE_CORNER_PERCENT)
    val figure = with(density) { (size * figures).toSp() }
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .background(ground)
            .then(if (rim != null) Modifier.border(RIM_WIDTH, rim, shape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number,
            style = ThatsTheNumberTheme.type.tileSymbol.tabular().copy(
                fontSize = figure,
                lineHeight = figure,
                textAlign = TextAlign.Center,
            ),
            color = ink,
            maxLines = 1,
            softWrap = false,
            // A tried number steps a little away from its arrow, toward the cell's free corner.
            modifier = if (arrow !=
                null
            ) {
                Modifier.offset(x = -size * FIGURE_SHIFT, y = size * FIGURE_SHIFT)
            } else {
                Modifier
            },
        )
        if (arrow != null) {
            val small = with(density) { (size * ARROW).toSp() }
            Text(
                text = arrow,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = small,
                    lineHeight = small,
                    fontWeight = FontWeight.Bold,
                ),
                color = ink,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = size * ARROW_INSET, end = size * ARROW_INSET),
            )
        }
    }
}

/** The pictures' pieces: smaller than the game's, a picture and not a table. */
private val PIECE = 44.dp
private val PICTURE_GAP = 8.dp

/** A cell of the Lattice's with its margin, and what stands between its picture's two pairs. */
private val LATTICE_CELL = 48.dp
private val NEIGHBOURS_GAP = 28.dp

/** A number in an open cell of the Lattice's, as a share of the cell: a given tile's. */
private const val OPEN_FIGURES = 0.5f

/** A picture's `=`, as a share of a piece. */
private const val EQUALS = 0.5f

/** The board's shares (PLANNING.md §7.4): a number's figures, the arrow, and their distances. */
private const val FIGURES = 0.42f
private const val ARROW = 0.26f
private const val ARROW_INSET = 0.06f
private const val FIGURE_SHIFT = 0.05f

/** The symbols, the same in every language, as the game's. */
private const val TIMES = "\u00D7"
private const val HIGHER = "\u2191"
private const val LOWER = "\u2193"
