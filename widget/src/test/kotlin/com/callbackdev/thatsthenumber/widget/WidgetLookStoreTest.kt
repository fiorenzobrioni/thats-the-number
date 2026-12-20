package com.callbackdev.thatsthenumber.widget

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.model.WidgetCardColor
import com.callbackdev.thatsthenumber.core.model.WidgetFinish
import com.callbackdev.thatsthenumber.core.model.WidgetGround
import com.callbackdev.thatsthenumber.core.model.WidgetLook
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class WidgetLookStoreTest {
    @get:Rule val folder = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val file by lazy {
        PreferenceDataStoreFactory.create(scope = scope) { File(folder.root, "look.preferences_pb") }
    }
    private val store by lazy { WidgetLookStore(file) }

    @After
    fun close() = scope.cancel()

    @Test
    fun `a card nobody configured wears the defaults`() = runTest {
        val look = store.lookFor(7)
        assertThat(look).isEqualTo(WidgetLook())
        assertThat(look.ground).isEqualTo(WidgetGround.COLOR)
        // The azure, the nearest of the seven to the pavone (Open 63).
        assertThat(look.cardColor).isEqualTo(WidgetCardColor.AZURE)
        assertThat(look.opacityPct).isEqualTo(100)
        assertThat(look.finish).isEqualTo(WidgetFinish.FLAT)
        assertThat(look.showStreak).isTrue()
        assertThat(look.showDate).isTrue()
    }

    @Test
    fun `each card keeps its own look`() = runTest {
        val ochre = WidgetLook(
            cardColor = WidgetCardColor.OCHRE,
            opacityPct = 40,
            finish = WidgetFinish.AURORA,
        )
        val light =
            WidgetLook(ground = WidgetGround.LIGHT, finish = WidgetFinish.GLASS, showStreak = false, showDate = false)
        store.set(1, ochre)
        store.set(2, light)
        assertThat(store.lookFor(1)).isEqualTo(ochre)
        assertThat(store.lookFor(2)).isEqualTo(light)
    }

    @Test
    fun `a removed card leaves nothing behind`() = runTest {
        store.set(3, WidgetLook(finish = WidgetFinish.GLOW))
        store.forget(intArrayOf(3))
        assertThat(store.lookFor(3)).isEqualTo(WidgetLook())
    }

    @Test
    fun `an opacity out of range in the file is clamped, a name this version does not know is the default`() = runTest {
        file.edit {
            it[intPreferencesKey("opacity_4")] = 140
            it[stringPreferencesKey("card_color_4")] = "SAPPHIRE"
        }
        assertThat(store.lookFor(4).opacityPct).isEqualTo(100)
        assertThat(store.lookFor(4).cardColor).isEqualTo(WidgetLook().cardColor)
    }

    @Test
    fun `the file is the one the backup's allowlist never names`() {
        assertThat(WidgetLookStore.FILE_NAME).isEqualTo("widgets")
    }
}
