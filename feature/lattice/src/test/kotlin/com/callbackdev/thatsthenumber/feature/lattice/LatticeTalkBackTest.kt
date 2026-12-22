package com.callbackdev.thatsthenumber.feature.lattice

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalSoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.sound.SoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeReason
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.testing.TalkBack
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.almost
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.clashing
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.filled
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.numbers
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.open
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.quietlyWrong
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.solved
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

/**
 * Whole grids of the Lattice walked by what TalkBack hears (PLANNING.md §7.8, §7.28, §7.29; §11, Phase 5,
 * step 7): the board drawn from its view model, on Room and the real engine, played by double taps on
 * what is read, every touch followed by the sentences the phone would speak ([TalkBack]): a cell with
 * its borders, a number set and taken away, each clash, the notes of both hands, the help with the cells
 * it names and its second touch, the check, an undo of each move, the question, a grid full and not
 * right; then the end card read through as a swipe reads it, and the Lattice's page. A first grid is
 * walked by its lines (§4.17), said as they happen and once (Phase 6, step 3); the others are walked on a
 * phone past them.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class LatticeTalkBackTest {
    @get:Rule val compose = createComposeRule()

    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val calendar =
        DailyCalendar(Clock.fixed(LocalDate.of(2027, 1, 14).atTime(21, 30).atZone(rome).toInstant(), rome))
    private val settingsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var database: ThatsTheNumberDatabase
    private lateinit var model: LatticeViewModel

    private val settings by lazy {
        SettingsRepository(
            PreferenceDataStoreFactory.create(scope = settingsScope) { File(folder.root, "settings.preferences_pb") },
        )
    }

    @Before
    fun open() {
        Dispatchers.setMain(UnconfinedTestDispatcher(TestCoroutineScheduler()))
        database = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
    }

    @After
    fun close() {
        database.close()
        settingsScope.cancel()
        Dispatchers.resetMain()
    }

    private fun lattices() = LatticeRepository(database) { calendar }

    /**
     * Game [id]'s page, from its view model, the clock the test's; and what TalkBack hears of it. On a
     * phone past the first lines, a grid of 18 solved, unless the grid is a [first] one.
     */
    private fun page(id: Long, first: Boolean = false): TalkBack {
        if (!first) played(LatticeGame.grid(18, Level.BASE, 49).solved())
        model = LatticeViewModel(id, SavedStateHandle(), lattices(), settings)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ThatsTheNumberTheme {
                CompositionLocalProvider(LocalSoundPlayer provides SoundPlayer {}) {
                    val state by model.state.collectAsState()
                    state?.let {
                        LatticeScreen(
                            it,
                            LatticeActions(
                                onCell = model::choose,
                                onStep = model::step,
                                onDivisor = model::touch,
                                onUndo = model::undo,
                                onClear = model::clear,
                                onNotes = model::toggleNotes,
                                onHelp = model::help,
                                onCheck = model::check,
                                onAskAgain = model::askToStartAgain,
                                onStartAgain = model::startAgain,
                                onKeep = model::keep,
                            ),
                        )
                    }
                }
            }
        }
        // Who writes the notes is read off the disk, on its own thread; then TalkBack listens from the
        // page's first frame: what the page says as it opens is heard.
        runBlocking { withTimeout(10_000) { model.state.filterNotNull().first() } }
        compose.mainClock.advanceTimeByFrame()
        return TalkBack(compose)
    }

    private fun game(): LatticeState = checkNotNull(model.state.value).game

    private fun begun(number: Int, level: Level, place: Int = 0): Long =
        runBlocking { lattices().grid(number, level, place) }

    /** [game]'s grid begun, and played as far as [game] is. */
    private fun played(game: LatticeState): Long = begun(game.grid.number, game.grid.level, game.grid.place)
        .also { id -> runBlocking { lattices().save(id, game) } }

    private fun solution(cell: Int): Int = game().grid.solution[cell]

    /** What is heard after a double tap on the part of the page tagged [tag]. */
    private fun TalkBack.touch(tag: String): List<String> {
        compose.onNodeWithTag(tag).performClick()
        return listen(MOVE_MILLIS)
    }

    private fun TalkBack.key(divisor: Int): List<String> = touch(LatticeTags.key(divisor))

    /** A cell chosen, which its own label says and no voice: "Selected", and nothing of the others. */
    private fun TalkBack.choose(cell: Int) {
        assertThat(touch(LatticeTags.cell(cell))).isEmpty()
        assertThat(state(LatticeTags.cell(cell))).isEqualTo("Selected")
    }

    private fun TalkBack.cell(cell: Int): String = read(LatticeTags.cell(cell)).single()

    /** Nothing said by a node that came with its words, and no words under others. */
    private fun TalkBack.assertWhole() {
        assertThat(appeared).isEmpty()
        assertThat(covered()).isEmpty()
    }

    private fun TalkBack.readFrom(first: String): List<String> =
        read(LatticeTags.PAGE).let { it.subList(it.indexOf(first), it.size) }

    @Test
    fun `a grid as it opens, its cells read with their borders and nothing said of what is not chosen`() {
        val talk = page(begun(6, Level.BASE))
        assertThat(talk.listen()).isEmpty()
        val read = talk.read(LatticeTags.PAGE)
        assertThat(read).containsAtLeast(
            "14 to fill",
            "Row 1, column 1: empty. It divides the one on the right; it divides the one below.",
            "Row 1, column 4: 3, given. The one below divides it; with the one on the left, neither divides the other.",
            "Row 4, column 4: empty. With the one on the left, neither divides the other; it divides the one above.",
            "Each divisor of 6 stands once in every row and column. The sign looks at the one that divides: " +
                "2 divides 6. No sign: neither divides the other.",
            "1, 4 to place",
            "3, 2 to place",
            "Undo",
            "Start again",
        ).inOrder()
        assertThat(read.filter { it.startsWith("Row ") }).hasSize(16)
        for (cell in 0 until 16) assertThat(talk.state(LatticeTags.cell(cell))).isNull()
        talk.choose(0)
        talk.choose(3)
        assertThat(talk.state(LatticeTags.cell(0))).isNull()
        talk.assertWhole()
    }

    @Test
    fun `what is no move is told, and a number set, taken away and brought back`() {
        val talk = page(begun(12, Level.BASE))
        assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Nothing to undo.")
        // The same answer twice is heard twice.
        repeat(2) { assertThat(talk.key(4)).containsExactly("Choose a cell first.") }
        talk.choose(game().grid.given.first())
        assertThat(talk.key(4)).containsExactly("This number is given.")
        talk.choose(0)
        assertThat(talk.touch(LatticeTags.CLEAR)).containsExactly("The cell is already empty.")

        assertThat(talk.key(1)).containsExactly("1 in row 1, column 1.")
        assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Undone: 1 in row 1, column 1.")
        talk.key(1)
        // Its own key again takes it away, and so does Clear: undone, it is a clearing that is taken back.
        for (tag in listOf(LatticeTags.key(1), LatticeTags.CLEAR)) {
            assertThat(talk.touch(tag)).containsExactly("Row 1, column 1: empty.")
            assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Undone: cell cleared in row 1, column 1.")
            assertThat(talk.cell(0)).startsWith("Row 1, column 1: 1. ")
        }
        talk.assertWhole()
    }

    @Test
    fun `a clash of each kind, told, and its two cells read as marked`() {
        val talk = page(begun(12, Level.BASE))
        val clashes = listOf(
            game().clashing<Clash.Twice>() to "3 is already in this column.",
            game().clashing<Clash.Sign>() to "The sign says that 3 divides 1, and it does not.",
            game().clashing<Clash.NoSign>() to "There is no sign here, and 1 divides 3.",
        )
        for ((set, why) in clashes) {
            val (cell, divisor) = set
            talk.choose(cell)
            val put = "$divisor in row ${cell / 6 + 1}, column ${cell % 6 + 1}."
            assertThat(talk.key(divisor)).containsExactly(put, why).inOrder()
            assertThat(talk.read(LatticeTags.PAGE).count { ", to look at again. " in it }).isEqualTo(2)
            assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Undone: $put")
            assertThat(talk.read(LatticeTags.PAGE).none { "to look at again" in it }).isTrue()
        }
        talk.assertWhole()
    }

    @Test
    fun `notes by hand, written, taken away and undone`() {
        val talk = page(begun(12, Level.BASE))
        talk.choose(0)
        assertThat(talk.state(LatticeTags.NOTES)).isEqualTo("Off")
        assertThat(talk.touch(LatticeTags.NOTES)).isEmpty()
        assertThat(talk.state(LatticeTags.NOTES)).isEqualTo("On")
        assertThat(talk.read(LatticeTags.KEYS))
            .containsExactly("Note 1", "Note 2", "Note 4", "Note 3", "Note 6", "Note 12").inOrder()
        assertThat(talk.key(2)).containsExactly("Row 1, column 1: empty, note 2.")
        assertThat(talk.key(4)).containsExactly("Row 1, column 1: empty, notes 2 and 4.")
        assertThat(talk.key(2)).containsExactly("Row 1, column 1: empty, note 4.")
        assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Undone: note 2 taken from row 1, column 1.")
        assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Undone: note 4 in row 1, column 1.")
        assertThat(talk.cell(0)).startsWith("Row 1, column 1: empty, note 2. ")
        talk.assertWhole()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, the app's notes, struck and brought back`() {
        runBlocking { settings.setLatticeNotes(LatticeNotes.APP) }
        val talk = page(begun(12, Level.INTERMEDIATE, 6))
        assertThat(talk.cell(0)).isEqualTo(
            "Riga 1, colonna 1: vuota, note 2, 3, 4 e 6. Quella a destra la divide; " +
                "con quella sotto, nessuna divide l’altra.",
        )
        talk.touch(LatticeTags.cell(0))
        talk.touch(LatticeTags.NOTES)
        assertThat(talk.key(1)).containsExactly("Qui l’app non ha una nota per 1.")
        assertThat(talk.key(2)).containsExactly("Riga 1, colonna 1: vuota, note 3, 4 e 6.")
        assertThat(talk.key(2)).containsExactly("Riga 1, colonna 1: vuota, note 2, 3, 4 e 6.")
        assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Annullato: nota 2 in riga 1, colonna 1.")
        assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Annullato: nota 2 tolta da riga 1, colonna 1.")
        assertThat(talk.cell(0)).startsWith("Riga 1, colonna 1: vuota, note 2, 3, 4 e 6. ")
        talk.assertWhole()
    }

    @Test
    fun `the check, a wrong number found by both, and the question`() {
        val talk = page(begun(12, Level.BASE))
        repeat(2) { assertThat(talk.touch(LatticeTags.CHECK)).containsExactly("All right so far.") }
        val wrong = game().quietlyWrong().moves.last() as LatticeMove.Put
        talk.choose(wrong.cell)
        assertThat(talk.key(wrong.divisor)).hasSize(1)
        for (tag in listOf(LatticeTags.CHECK, LatticeTags.CHECK, LatticeTags.HELP)) {
            assertThat(talk.touch(tag)).containsExactly(
                "One number to look at again: it is marked.",
                "Row 1, column 1: ${wrong.divisor}, to look at again.",
            ).inOrder()
        }
        assertThat(wrong.cell).isEqualTo(0)
        val question = "Start this grid again?"
        assertThat(talk.touch(LatticeTags.START_AGAIN)).containsExactly(question)
        assertThat(talk.readFrom(question)).containsExactly(
            question,
            "Its numbers and its notes go. The helps stay counted.",
            "Keep playing",
            "Start again",
        ).inOrder()
        assertThat(talk.touch(PageTags.LEAVE_NO)).isEmpty()
        assertThat(talk.touch(LatticeTags.START_AGAIN)).containsExactly(question)
        assertThat(talk.touch(PageTags.LEAVE_YES)).containsExactly("Back to the start.")
        talk.assertWhole()
    }

    @Test
    fun `a keyboard's arrow says the cell it comes to, borders too`() {
        val talk = page(begun(6, Level.BASE))
        fun press(key: Key): List<String> {
            compose.onRoot().performKeyInput { pressKey(key) }
            return talk.listen(MOVE_MILLIS)
        }
        val first = "Row 1, column 1: empty. It divides the one on the right; it divides the one below."
        assertThat(press(Key.DirectionRight)).containsExactly(first)
        assertThat(press(Key.DirectionDown).single()).startsWith("Row 2, column 1: empty. ")
        // At the grid's edge it stays, and says nothing.
        assertThat(press(Key.DirectionLeft)).isEmpty()
        assertThat(press(Key.DirectionUp)).containsExactly(first)
        assertThat(press(Key.One)).containsExactly("1 in row 1, column 1.")
        talk.assertWhole()
    }

    /** Twelve's first advanced grid whose help is led by cells that share their numbers, as far as that. */
    private fun ledByCells(): LatticeState = LatticeGame.helped(12, Level.ADVANCED) {
        (it.hint as? LatticeHint.Next)?.after is LatticeReason.Group
    }

    @Test
    fun `the help names the cells it rings, and its second touch sets the number`() {
        val talk = page(played(ledByCells()))
        assertThat(talk.listen()).isEmpty()
        assertThat(talk.touch(LatticeTags.HELP)).containsExactly(
            "Row 3, column 2: empty.",
            "Two cells of a row share two numbers. In this row, 6 can only go here.",
            "Those cells: row 4, column 3; row 4, column 6.",
        ).inOrder()
        assertThat(talk.state(LatticeTags.cell(13))).isEqualTo("Selected")
        assertThat(talk.read(LatticeTags.PAGE).filter { "named by the help" in it }.map { it.substringBefore(". ") })
            .containsExactly(
                "Row 4, column 3: empty, named by the help",
                "Row 4, column 6: empty, named by the help",
            )
        assertThat(talk.read(LatticeTags.HELP)).containsExactly("Set it")
        assertThat(talk.touch(LatticeTags.HELP)).containsExactly("6 in row 3, column 2.")
        assertThat(talk.read(LatticeTags.HELP)).containsExactly("Help")
        assertThat(talk.read(LatticeTags.PAGE).none { "named by the help" in it }).isTrue()
        talk.assertWhole()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, the help and the cells it names`() {
        val talk = page(played(ledByCells()))
        assertThat(talk.touch(LatticeTags.HELP)).containsExactly(
            "Riga 3, colonna 2: vuota.",
            "Due caselle di una riga si dividono due numeri. In questa riga, 6 può stare solo qui.",
            "Quelle caselle: riga 4, colonna 3; riga 4, colonna 6.",
        ).inOrder()
        assertThat(talk.cell(20)).startsWith("Riga 4, colonna 3: vuota, indicata dall’aiuto. ")
        assertThat(talk.touch(LatticeTags.HELP)).containsExactly("6 in riga 3, colonna 2.")
        talk.touch(LatticeTags.CLEAR)
        assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Annullato: casella svuotata in riga 3, colonna 2.")
        talk.assertWhole()
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, every sentence in its words`() {
        val talk = page(played(ledByCells()))
        assertThat(talk.cell(18)).isEqualTo(
            "Fila 4, columna 1: vacía. Con la de la derecha, ninguna divide a la otra; " +
                "con la de abajo, ninguna divide a la otra; con la de arriba, ninguna divide a la otra.",
        )
        assertThat(talk.touch(LatticeTags.HELP)).containsExactly(
            "Fila 3, columna 2: vacía.",
            "Dos casillas de una fila se reparten dos números. En esta fila, 6 solo puede ir aquí.",
            "Esas casillas: fila 4, columna 3; fila 4, columna 6.",
        ).inOrder()
        assertThat(talk.cell(20)).startsWith("Fila 4, columna 3: vacía, señalada por la ayuda. ")
        talk.touch(LatticeTags.HELP)
        talk.touch(LatticeTags.CLEAR)
        assertThat(talk.touch(LatticeTags.UNDO))
            .containsExactly("Deshecho: casilla vaciada en la fila 3, columna 2.")
        talk.touch(LatticeTags.CLEAR)
        talk.touch(LatticeTags.NOTES)
        talk.key(2)
        assertThat(talk.key(2)).containsExactly("Fila 3, columna 2: vacía.")
        assertThat(talk.touch(LatticeTags.UNDO)).containsExactly("Deshecho: nota 2 quitada de la fila 3, columna 2.")
        talk.assertWhole()
    }

    @Test
    fun `a grid by the help alone, from its first cell to its end`() {
        val talk = page(begun(6, Level.BASE))
        while (!game().status.finished) {
            val open = game().toFill
            val told = talk.touch(LatticeTags.HELP)
            assertWithMessage("$open to fill").that(told).hasSize(2)
            assertThat(told[0]).matches("Row \\d, column \\d: empty\\.")
            assertThat(told[1]).matches("(Only \\d fits here|In this (row|column), \\d can only go here)\\.")
            val set = talk.touch(LatticeTags.HELP)
            assertThat(set.first()).matches("\\d in row \\d, column \\d\\.")
            assertThat(set.drop(1)).isEqualTo(if (open == 1) listOf(WHOLE) else emptyList<String>())
        }
        assertThat(talk.readFrom(WHOLE)).containsExactly(
            WHOLE,
            "6",
            "2 times 3",
            "Solved with 14 helps.",
            "The divisors of 6, each joined to its multiples.",
            "Each line joins a number to its next multiples. 2 and 3 are not joined: neither divides the other.",
            "Next: grid 2",
            "Play it again, as practice",
            "Share the result",
            "The card of 6",
            "4 divisors",
            "1, 2, 3, 6",
            "Below 6 they add up to 6 itself: it is perfect.",
            "Triangular: 1 plus 2 plus 3.",
            "In Roman numerals: V, I",
            "In binary: 1, 1, 0",
            "The first perfect number: the divisors below it, 1, 2 and 3, add up to 6, and multiply to 6 as well. " +
                "Euclid gave a rule that makes even perfect numbers, and Euler showed that it makes them all.",
        ).inOrder()
        talk.assertWhole()
    }

    @Test
    fun `a grid full with a clash, then right`() {
        val talk = page(played(LatticeGame.grid(8, Level.BASE, 0).almost()))
        val last = game().open().single()
        val wrong = game().numbers().first { it != solution(last) }
        val where = "row ${last / 4 + 1}, column ${last % 4 + 1}."
        talk.choose(last)
        assertThat(talk.key(wrong))
            .containsExactly("$wrong in $where", "$wrong is already in this row.", "Full, but something clashes.")
            .inOrder()
        assertThat(talk.key(solution(last))).containsExactly("${solution(last)} in $where", WHOLE).inOrder()
        assertThat(talk.readFrom(WHOLE)).containsAtLeast(
            "Solved without help.",
            "Each line joins a number to its next multiples. Here they all stand in line: " +
                "each divides the ones after it.",
        ).inOrder()
        talk.assertWhole()
    }

    @Test
    fun `the last twenty numbers of the great lattice, to its end and its milestone`() {
        val given = LatticeGame.withGiven()
        val talk = page(played(given.filled(given.open().size - LAST)))
        assertThat(talk.listen()).isEmpty()
        val cells = game().open()
        for (cell in cells.dropLast(1)) {
            // A number after the other, as fast as a sentence comes: none is lost.
            compose.onNodeWithTag(LatticeTags.cell(cell)).performClick()
            compose.onNodeWithTag(LatticeTags.key(solution(cell))).performClick()
            assertThat(talk.listen(millis = 300))
                .containsExactly("${solution(cell)} in row ${cell / 9 + 1}, column ${cell % 9 + 1}.")
        }
        val last = cells.last()
        talk.choose(last)
        assertThat(talk.key(solution(last)).drop(1)).containsExactly(
            WHOLE,
            "Milestone: The great lattice. An advanced grid of 36 solved without help.",
        ).inOrder()
        assertThat(talk.readFrom(WHOLE).take(6)).containsExactly(
            WHOLE,
            "Milestone: The great lattice. An advanced grid of 36 solved without help.",
            "36",
            "2 times 2 times 3 times 3",
            "Solved without help.",
            "The divisors of 36, each joined to its multiples.",
        ).inOrder()
        talk.assertWhole()
    }

    // -- A first grid, by its lines -------------------------------------------------------------

    @Test
    fun `a first grid of 8 says the cell, the sign as it is read, what a note is and the help, each once`() {
        val talk = page(begun(8, Level.BASE), first = true)
        val cell = "Touch a cell, then a number. Each stands once in every row and column."
        val sign = "Each cell says which neighbour divides which. 1 divides them all, and all divide 8: " +
            "start with those."
        val note = "A note is a reminder for you: the numbers still possible in a cell."
        val help = "Stuck? Help says where the next number goes, and why. A mistake costs nothing."
        // At rest as the page opens: read in its place, said by nothing.
        assertThat(talk.listen()).isEmpty()
        assertThat(talk.read(LatticeTags.SAYING)).containsExactly(cell)
        // A touch that is no move is answered first, and the lesson comes back unsaid.
        assertThat(talk.key(1)).containsExactly("Choose a cell first.")
        val open = game().open()
        assertThat(talk.touch(LatticeTags.cell(open[0]))).containsExactly(sign)
        assertThat(talk.read(LatticeTags.SAYING)).containsExactly(sign)
        assertThat(talk.touch(LatticeTags.NOTES)).containsExactly(note)
        assertThat(talk.touch(LatticeTags.NOTES)).isEmpty()
        assertThat(talk.read(LatticeTags.SAYING)).containsExactly(sign)

        fun put(cell: Int) = "${solution(cell)} in row ${cell / 4 + 1}, column ${cell % 4 + 1}."
        assertThat(talk.key(solution(open[0]))).containsExactly(put(open[0]), help).inOrder()
        assertThat(talk.touch(LatticeTags.cell(open[1]))).isEmpty()
        assertThat(talk.key(solution(open[1]))).containsExactly(put(open[1]))
        assertThat(talk.read(LatticeTags.SAYING)).containsExactly(help)
        // The question hides it, and it is back as it was.
        assertThat(talk.touch(LatticeTags.START_AGAIN)).containsExactly("Start this grid again?")
        assertThat(talk.touch(PageTags.LEAVE_NO)).isEmpty()
        assertThat(talk.read(LatticeTags.SAYING)).containsExactly(help)
        talk.assertWhole()
    }

    @Test
    fun `the first grid after one of 8 says the silent border's alone, and a clash goes before a lesson`() {
        played(LatticeGame.grid(8, Level.BASE, 0).solved())
        val silent = "Where there is no sign, neither divides the other: 2 and 3, for example."
        val talk = page(begun(6, Level.BASE), first = true)
        assertThat(talk.listen()).isEmpty()
        assertThat(talk.read(LatticeTags.SAYING)).containsExactly(silent)
        val (cell, divisor) = game().clashing<Clash.Twice>()
        assertThat(talk.touch(LatticeTags.cell(cell))).isEmpty()
        assertThat(talk.key(divisor)).hasSize(2)
        assertThat(talk.read(LatticeTags.SAYING).single()).contains("is already in this")
        // Taken back, the grid is not begun: the line is there again, and not said.
        assertThat(talk.touch(LatticeTags.UNDO)).hasSize(1)
        assertThat(talk.read(LatticeTags.SAYING)).containsExactly(silent)
        assertThat(talk.key(solution(cell))).hasSize(1)
        assertThat(talk.read(LatticeTags.SAYING).single()).startsWith("Each divisor of 6 stands once")
        talk.assertWhole()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a first grid that is not of 8 says the silent border's from its first number to its third`() {
        val talk = page(begun(6, Level.BASE), first = true)
        val silent = "Dove non c’è segno, nessuno dei due divide l’altro: 2 e 3, per esempio."
        val help = "Se ti fermi, Aiuto dice dove va il prossimo numero, e perché. Un errore non costa nulla."
        val open = game().open()
        assertThat(talk.touch(LatticeTags.cell(open[0]))).containsExactly(
            "Ogni casella dice chi divide chi, tra lei e le vicine. L’1 divide tutti, e tutti dividono 6: " +
                "comincia da loro.",
        )
        val said = open.take(5).map { cell ->
            talk.touch(LatticeTags.cell(cell))
            talk.key(solution(cell)).drop(1)
        }
        assertThat(said).containsExactly(
            listOf(silent),
            emptyList<String>(),
            emptyList<String>(),
            listOf(help),
            emptyList<String>(),
        ).inOrder()
        talk.assertWhole()
    }

    @Test
    fun `the Lattice's page read through, its numbers, its grids as they stand and its door`() {
        val state = LatticePageUiState.of(LatticePages.half())
        compose.setContent { ThatsTheNumberTheme { LatticePageScreen(state, LatticePageActions()) } }
        val talk = TalkBack(compose)
        val read = talk.read(LatticePageTags.PAGE).map { it.replace('\u00A0', ' ') }
        assertThat(read).containsAtLeast(
            "Every grid belongs to a number, and is filled with its divisors.",
            "8, 4 by 4, all solved",
            "12, 6 by 6",
            "36, 9 by 9",
            "The divisors of 12: 1, 2, 3, 4, 6, 12",
            "The signs between empty cells are needed too.",
            "Grid 3, solved",
            "Grid 4, solved with help",
            "Grid 7, under way",
            "Grid 14, to play",
            "12 of 50 solved",
            "Take up grid 7",
            "The notes",
            "By hand",
        ).inOrder()
        assertThat(read.filter { it.matches(Regex("Grid \\d+, .+")) }).hasSize(50)
        assertThat(talk.covered()).isEmpty()
    }

    private companion object {
        /** How many cells of the great lattice are walked, the ones before them filled. */
        const val LAST = 20

        const val WHOLE = "The lattice is whole."

        /** A move's every moment: the numbers lifted, the end risen, and what each says. */
        const val MOVE_MILLIS = 1_200L
    }
}
