package com.callbackdev.thatsthenumber.core.designsystem.sound

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

/**
 * The sounds (PLANNING.md §6.6): ten, each a file `tools/make_sounds.py` writes, none in the build
 * that no sound plays. That the files are the script's own bytes is CI's `make_sounds.py --check`.
 */
class GameSoundsTest {
    @Test
    fun `ten sounds, each with its file, and no file without its sound`() {
        assertThat(GameSound.entries.map { it.name }).containsExactly(
            "KEY",
            "STEP",
            "REFUSAL",
            "HIGHER",
            "LOWER",
            "CLUE",
            "WIN",
            "MILESTONE",
            "SLIDE",
            "JOIN",
        ).inOrder()
        val files = File("src/main/res/raw").listFiles().orEmpty().map { it.name }
        assertThat(files).containsExactlyElementsIn(GameSound.entries.map { "sound_${it.name.lowercase()}.wav" })
    }

    @Test
    fun `a join's note climbs with the tile made, within what the phone can play`() {
        val rates = (0..10).map(SlideNote::rate)
        assertThat(rates).isInStrictOrder()
        assertThat(rates.first()).isEqualTo(0.5f)
        assertThat(rates[5]).isEqualTo(1f)
        assertThat(rates.last()).isEqualTo(2f)
        // Past the last step, a 131072 say, the last note.
        assertThat(SlideNote.rate(15)).isEqualTo(2f)
    }

    @Test
    fun `the feel is on until turned off`() {
        assertThat(Feel()).isEqualTo(Feel(sound = true, haptics = true))
    }
}
