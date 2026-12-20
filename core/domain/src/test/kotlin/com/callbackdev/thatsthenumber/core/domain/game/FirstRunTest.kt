package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The first run's gate (PLANNING.md §4.17): once, and never on a phone that already plays. */
class FirstRunTest {
    @Test
    fun `a clean phone meets it, a phone that saw it or holds a game does not`() {
        assertThat(FirstRun.done(UserSettings(), hasGames = false)).isFalse()
        assertThat(FirstRun.done(UserSettings(firstRunDone = true), hasGames = false)).isTrue()
        assertThat(FirstRun.done(UserSettings(), hasGames = true)).isTrue()
    }
}
