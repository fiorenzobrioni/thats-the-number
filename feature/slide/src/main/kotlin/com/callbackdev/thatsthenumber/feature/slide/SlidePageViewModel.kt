package com.callbackdev.thatsthenumber.feature.slide

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.NewFree
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.SlideRepository
import com.callbackdev.thatsthenumber.core.domain.slide.SlideDay
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.SlideMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * Slide's page (PLANNING.md §7.24): what is kept, read as it changes, and each door of its cards. A
 * door opens a game that is there or begins one, and says its id once it is ([NextSlide]).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SlidePageViewModel @Inject constructor(
    ticker: DayTicker,
    private val slides: SlideRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    /** The page; null until what is kept is read. A classic is played again from hundreds of pushes: off the main thread. */
    val state: StateFlow<SlidePageUiState?> = ticker.dates.flatMapLatest { date ->
        combine(
            slides.dayGames(date),
            slides.underWay(),
            slides.observeCounted(),
            settings.settings,
        ) { day, underWay, counted, settings ->
            SlidePageUiState.of(
                date = date,
                day = SlideDay(day.map { it.state }),
                underWay = underWay.mapValues { it.value.state },
                counted = counted,
                settings = settings,
            )
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), null)

    private var opening: Job? = null

    /**
     * Make the 256 of [date], begun now if it was not. [date] is the one the page showed when it was
     * touched: a game of a day just past, never begun, is not begun any more, and nothing opens.
     */
    fun openMake(date: LocalDate, onOpen: (NextSlide) -> Unit) = open(onOpen) { slides.dayGame(date)?.let(::NextSlide) }

    /** Make the 256 of [date], over, played again as practice (PLANNING.md §4.13). */
    fun practiceMake(date: LocalDate, onOpen: (NextSlide) -> Unit) =
        open(onOpen) { NextSlide(slides.practice(SlideMode.DAY, null, date)) }

    /** The Problem or the board of [date] at [level]: to play, to take up, or over, at its end. */
    fun openPuzzle(mode: SlideMode, level: Level, date: LocalDate, onOpen: (NextSlide) -> Unit) = open(onOpen) {
        when (mode) {
            SlideMode.PROBLEM -> slides.problem(level, date)
            SlideMode.QUOTIENTS -> slides.quotients(level, date)
            SlideMode.CLASSIC, SlideMode.DAY -> null
        }?.let(::NextSlide)
    }

    /** The free Problem or board under way taken up, whatever its level. */
    fun takeUpFree(mode: SlideMode, onOpen: (NextSlide) -> Unit) = open(onOpen) {
        val level = settings.current().level(mode)
        when (mode) {
            SlideMode.PROBLEM -> slides.freeProblem(level)
            SlideMode.QUOTIENTS -> slides.freeQuotients(level)
            SlideMode.CLASSIC, SlideMode.DAY -> null
        }?.let { NextSlide(it.id) }
    }

    /**
     * A new free Problem or board at the player's level: drawn, one never played giving way; or, over
     * one with a push, that one opened with the question whether to leave it.
     */
    fun newFree(mode: SlideMode, onOpen: (NextSlide) -> Unit) = open(onOpen) {
        val level = settings.current().level(mode)
        when (mode) {
            SlideMode.PROBLEM -> slides.newFreeProblem(level)
            SlideMode.QUOTIENTS -> slides.newFreeQuotients(level)
            SlideMode.CLASSIC, SlideMode.DAY -> null
        }?.let { NextSlide(it.id, askToLeave = it is NewFree.Tried) }
    }

    /** The classic under way taken up, or a new one begun. */
    fun openClassic(onOpen: (NextSlide) -> Unit) = open(onOpen) { NextSlide(slides.classic()) }

    /** "A new game" over a classic under way: it opens with the question, whose yes ends it. */
    fun newClassic(onOpen: (NextSlide) -> Unit) = open(onOpen) { NextSlide(slides.classic(), askToLeave = true) }

    /** The level free ones are drawn at, kept at a touch as the player's (PLANNING.md §4.10). */
    fun setLevel(mode: SlideMode, level: Level) {
        viewModelScope.launch { settings.setLevel(mode, level) }
    }

    /** One game opened at a time: a second touch while the first is opening opens nothing more. */
    private fun open(onOpen: (NextSlide) -> Unit, begin: suspend () -> NextSlide?) {
        if (opening?.isActive == true) return
        opening = viewModelScope.launch { begin()?.let(onOpen) }
    }

    private companion object {
        /** A turn of the phone is not a page left: the flows live through it. */
        const val STOP_AFTER_MILLIS = 5_000L
    }
}
