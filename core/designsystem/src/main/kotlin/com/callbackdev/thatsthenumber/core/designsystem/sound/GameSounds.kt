package com.callbackdev.thatsthenumber.core.designsystem.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.view.View
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.callbackdev.thatsthenumber.core.designsystem.R
import java.util.concurrent.ConcurrentHashMap

/**
 * The game's sounds (PLANNING.md §6.6), written by `tools/make_sounds.py`: a key, a step, a refusal,
 * an attempt missed higher or lower, a clue, a number found, a milestone; Slide's tiles pushed and
 * joined. A game lost has none.
 */
enum class GameSound(@param:RawRes val res: Int) {
    KEY(R.raw.sound_key),
    STEP(R.raw.sound_step),
    REFUSAL(R.raw.sound_refusal),
    HIGHER(R.raw.sound_higher),
    LOWER(R.raw.sound_lower),
    CLUE(R.raw.sound_clue),
    WIN(R.raw.sound_win),
    MILESTONE(R.raw.sound_milestone),
    SLIDE(R.raw.sound_slide),

    /** One note, played higher with the tile made: [SlideNote] gives its rate. */
    JOIN(R.raw.sound_join),
}

/**
 * The player's feel (PLANNING.md §7.7): the sounds and the vibration, each with its own switch, on
 * until turned off. The app provides it from the settings; a page reads it through [LocalFeel].
 */
data class Feel(val sound: Boolean = true, val haptics: Boolean = true)

val LocalFeel = staticCompositionLocalOf { Feel() }

/**
 * Where a page's sounds go: the phone's [GameSounds] in the app, a list a test reads when a test
 * provides one. None provided, the page makes its own.
 */
fun interface SoundPlayer {
    fun play(sound: GameSound)

    /** [sound] at [rate] times its pitch and at [volume]: Slide's joins alone ask for another than their own. */
    fun play(sound: GameSound, rate: Float, volume: Float) = play(sound)
}

/** What a page plays its sounds with ([rememberSounds]): a sound as it is, or at a rate and a volume of its own. */
@Stable
class PageSounds internal constructor(private val player: () -> SoundPlayer?) {
    operator fun invoke(sound: GameSound) {
        player()?.play(sound)
    }

    operator fun invoke(sound: GameSound, rate: Float, volume: Float) {
        player()?.play(sound, rate, volume)
    }
}

val LocalSoundPlayer = staticCompositionLocalOf<SoundPlayer?> { null }

/**
 * The sounds, decoded into a [SoundPool] for as long as this object lives: a game page makes one
 * when it is started and releases it when it stops (PLANNING.md §9). A sound not decoded yet is
 * skipped, never waited for: no sound is information.
 *
 * Silent whenever the phone is on silent or vibrate (the twin's, its owner's choice): the ringer's
 * mode is read at each sound, so a phone switched to silent mid-game is obeyed at once.
 */
class GameSounds(context: Context) : SoundPlayer {
    private val audio: AudioManager? = context.getSystemService(AudioManager::class.java)
    private val loaded = ConcurrentHashMap.newKeySet<Int>()
    private val pool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
        .apply { setOnLoadCompleteListener { _, id, status -> if (status == 0) loaded += id } }
    private val ids = GameSound.entries.associateWith { pool.load(context, it.res, 1) }

    override fun play(sound: GameSound) = play(sound, 1f, 1f)

    override fun play(sound: GameSound, rate: Float, volume: Float) {
        if (audio?.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        val id = ids.getValue(sound)
        if (id in loaded) pool.play(id, volume, volume, 1, 0, rate)
    }

    fun release() {
        loaded.clear()
        pool.release()
    }

    private companion object {
        /** A step's notes ring out under the next touch's tick; four leave room for a win over them. */
        const val MAX_STREAMS = 4
    }
}

/**
 * The sounds for a page, while it is started: decoded at its start, released at its stop, and none
 * at all while the player's switch is off ([LocalFeel]). What it answers plays a sound, or nothing.
 * A [LocalSoundPlayer] provided (a test's) takes them instead, under the same switch.
 */
@Composable
fun rememberSounds(): PageSounds {
    val enabled = LocalFeel.current.sound
    val provided = LocalSoundPlayer.current
    val on by rememberUpdatedState(enabled)
    if (provided != null) return remember(provided) { PageSounds { provided.takeIf { on } } }
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val holder = remember { arrayOfNulls<GameSounds>(1) }
    DisposableEffect(owner, enabled) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (enabled && holder[0] == null) holder[0] = GameSounds(context)

                Lifecycle.Event.ON_STOP -> {
                    holder[0]?.release()
                    holder[0] = null
                }

                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            holder[0]?.release()
            holder[0] = null
        }
    }
    return remember { PageSounds { holder[0].takeIf { on } } }
}

/**
 * The touch felt under a number, a key, a refusal and a win (PLANNING.md §7.7): the view's own
 * constants, so the phone's touch feedback is followed and no permission is asked; nothing while
 * the player's switch is off ([LocalFeel]).
 */
@Composable
fun rememberHaptics(): (Int) -> Unit {
    val view: View = LocalView.current
    val on by rememberUpdatedState(LocalFeel.current.haptics)
    return remember(view) { { constant -> if (on) view.performHapticFeedback(constant) } }
}
