package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.callbackdev.thatsthenumber.core.model.SlideProblem

/**
 * A frozen file of Slide (PLANNING.md §6.5): `slide/<name>-<level>.txt` in `:core:domain`'s
 * resources, written once by `tools/make_slide.py`, a line a puzzle. Read whole at the first ask
 * and kept; the first ask is the caller's to make off the main thread, as the base pool's is.
 */
abstract class SlideFile<T : Any>(private val name: String) {
    private val read: Map<Level, Lazy<List<T>>> = Level.entries.associateWith { level -> lazy { load(level) } }

    /** Every puzzle of [level], in the file's order. */
    fun all(level: Level): List<T> = read.getValue(level).value

    /** How many puzzles [level]'s file holds. */
    fun count(level: Level): Int = all(level).size

    /** The puzzle on line [place] of [level]'s file, from 0. */
    fun at(level: Level, place: Int): T {
        val puzzles = all(level)
        require(place in puzzles.indices) { "$name-${level.ordinal + 1} has no line $place" }
        return puzzles[place]
    }

    /** The lines of [level]'s file as written, for the tests that pin them. */
    fun lines(level: Level): List<String> {
        val path = "/slide/$name-${level.ordinal + 1}.txt"
        val stream = checkNotNull(SlideFile::class.java.getResourceAsStream(path)) { "$path is not in the resources" }
        return stream.bufferedReader(Charsets.US_ASCII).use { reader -> reader.readLines().filter { it.isNotBlank() } }
    }

    /** One line read: what it says, or an [IllegalArgumentException] for a line that is not one. */
    protected abstract fun parse(fields: List<String>): T

    private fun load(level: Level): List<T> = lines(level).mapIndexed { k, line ->
        try {
            parse(line.split('|').map { it.trim() })
        } catch (e: IllegalArgumentException) {
            throw IllegalStateException("$name-${level.ordinal + 1}, line ${k + 1}: ${e.message}", e)
        }
    }

    protected fun board(field: String): SlideBoard = SlideBoard(numbers(field))

    protected fun numbers(field: String): List<Int> = field.split(' ').filter { it.isNotEmpty() }.map { it.toInt() }

    protected fun way(field: String): List<Push> = field.map { letter ->
        WayLetters.push(letter) ?: throw IllegalArgumentException("'$letter' is not a push")
    }
}

/** A push as a way is written in the files, a letter each: `l`, `u`, `r`, `d`. */
object WayLetters {
    fun of(push: Push): Char = when (push) {
        Push.LEFT -> 'l'
        Push.UP -> 'u'
        Push.RIGHT -> 'r'
        Push.DOWN -> 'd'
    }

    fun push(letter: Char): Push? = Push.entries.firstOrNull { of(it) == letter }
}

/** The Problems' files (PLANNING.md §6.5): `cells | tiles to come | goal | N | way`. */
object Problems : SlideFile<SlideProblem>("problems") {
    override fun parse(fields: List<String>): SlideProblem {
        require(fields.size == 5) { "a Problem has five fields" }
        return SlideProblem(
            board = board(fields[0]),
            queue = numbers(fields[1]),
            goal = fields[2].toInt(),
            fewest = fields[3].toInt(),
            way = way(fields[4]),
        )
    }
}

/** The Quotients boards' files (PLANNING.md §6.5): `cells | fewest | way`. */
object Quotients : SlideFile<QuotientsBoard>("quotients") {
    override fun parse(fields: List<String>): QuotientsBoard {
        require(fields.size == 3) { "a board has three fields" }
        return QuotientsBoard(board = board(fields[0]), fewest = fields[1].toInt(), way = way(fields[2]))
    }
}
