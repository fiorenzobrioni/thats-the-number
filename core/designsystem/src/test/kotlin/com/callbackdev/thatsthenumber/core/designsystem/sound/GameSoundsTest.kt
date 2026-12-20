package com.callbackdev.thatsthenumber.core.designsystem.sound

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

/**
 * The sounds (PLANNING.md §6.6): eight, each a file `tools/make_sounds.py` writes, none in the build
 * that no sound plays. That the files are the script's own bytes is CI's `make_sounds.py --check`.
 */
class GameSoundsTest {
    @Test
    fun `eight sounds, each with its file, and no file without its sound`() {
        assertThat(GameSound.entries.map { it.name }).containsExactly(
            "KEY",
            "STEP",
            "REFUSAL",
            "HIGHER",
            "LOWER",
            "CLUE",
            "WIN",
            "MILESTONE",
        ).inOrder()
        val files = File("src/main/res/raw").listFiles().orEmpty().map { it.name }
        assertThat(files).containsExactlyElementsIn(GameSound.entries.map { "sound_${it.name.lowercase()}.wav" })
    }

    @Test
    fun `the feel is on until turned off`() {
        assertThat(Feel()).isEqualTo(Feel(sound = true, haptics = true))
    }
}
