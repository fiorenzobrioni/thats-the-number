package com.callbackdev.thatsthenumber.feature.slide

import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideDay
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.DAY
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.play
import java.time.LocalDate

/** Slide's page at its moments, as the tests draw it: 14 January 2027, #28. */
internal object SlidePages {
    /** The game with its first [n] pushes of its way played. */
    fun SlideState.along(n: Int): SlideState = play(*checkNotNull(setup.way).take(n).toTypedArray())

    /** The day half played: Make the 256 under way, a Problem perfect, one under way, a board longer, one's way seen. */
    fun half(): List<SlideState> = listOf(
        SlideGame.corner(SlideGame.day(), 87),
        SlideGame.solved(SlideGame.problem(Level.BASE)),
        SlideGame.problem(Level.INTERMEDIATE).along(3),
        SlideGame.solved(SlideGame.quotients(Level.BASE), over = true),
        Slide.seeTheWay(SlideGame.quotients(Level.INTERMEDIATE)),
    )

    /** The day whole, Make the 256 over. */
    fun whole(): List<SlideState> = listOf(
        SlideGame.corner(SlideGame.day(), 1_000),
        SlideGame.solved(SlideGame.problem(Level.BASE), over = true),
        SlideGame.solved(SlideGame.problem(Level.INTERMEDIATE)),
        Slide.seeTheWay(SlideGame.problem(Level.ADVANCED)),
    ) + Level.entries.map { SlideGame.solved(SlideGame.quotients(it)) }

    /** The three of no day, each with a push. */
    fun underWay(): Map<SlideMode, SlideState> = mapOf(
        SlideMode.CLASSIC to SlideGame.corner(SlideGame.classic(), 100),
        SlideMode.PROBLEM to SlideGame.free(SlideMode.PROBLEM).along(1),
        SlideMode.QUOTIENTS to SlideGame.free(SlideMode.QUOTIENTS, Level.ADVANCED).along(2),
    )

    /** The classic of seed 37 as counted: 6212, its highest a 512. */
    fun records(): List<SlideRecord> {
        val game = SlideGame.corner(SlideGame.classic(), 1_000)
        return listOf(
            SlideRecord(
                id = 1,
                mode = SlideMode.CLASSIC,
                level = null,
                date = null,
                startedOn = DAY,
                status = game.status,
                left = false,
                moves = game.moves,
                fewest = null,
                score = game.score,
                top = game.top,
                finishedAt = 1,
            ),
        )
    }

    fun page(
        date: LocalDate = DAY,
        day: List<SlideState> = emptyList(),
        underWay: Map<SlideMode, SlideState> = emptyMap(),
        counted: List<SlideRecord> = emptyList(),
        settings: UserSettings = UserSettings(),
    ): SlidePageUiState = SlidePageUiState.of(date, SlideDay(day), underWay, counted, settings)
}
