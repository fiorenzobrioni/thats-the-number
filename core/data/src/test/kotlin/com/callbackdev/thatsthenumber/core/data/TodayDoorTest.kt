package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

/**
 * The one door into a game of today (PLANNING.md §8): each game's row of the home-screen card asks
 * for its own game, by its stored name, and the app reads back that game and nothing else.
 */
@RunWith(AndroidJUnit4::class)
class TodayDoorTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun aLauncherActivity() {
        // The app's own launcher entry, as the merged manifest gives it in the app.
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(context.packageName)
        val info = ActivityInfo().apply {
            packageName = context.packageName
            name = "MainActivity"
            applicationInfo = ApplicationInfo().apply { packageName = context.packageName }
        }
        shadowOf(context.packageManager).addResolveInfoForIntent(
            launcher,
            android.content.pm.ResolveInfo().apply { activityInfo = info },
        )
    }

    @Test
    fun `each game's row asks for its own game, and is read back as it`() {
        val target = checkNotNull(TodayDoor.intent(context, GameKind.TARGET))
        val riddle = checkNotNull(TodayDoor.intent(context, GameKind.RIDDLE))
        assertThat(TodayDoor.kindOf(target)).isEqualTo(GameKind.TARGET)
        assertThat(TodayDoor.kindOf(riddle)).isEqualTo(GameKind.RIDDLE)
        assertThat(target.getStringExtra(TodayDoor.EXTRA_TODAY_GAME)).isEqualTo("target")
        // Two rows, two pending intents: their data tell them apart.
        assertThat(target.filterEquals(riddle)).isFalse()
    }

    @Test
    fun `an intent that asks for no game, or for one this version does not know, opens none`() {
        assertThat(TodayDoor.kindOf(null)).isNull()
        assertThat(TodayDoor.kindOf(Intent())).isNull()
        assertThat(TodayDoor.kindOf(Intent().putExtra(TodayDoor.EXTRA_TODAY_GAME, "slide"))).isNull()
    }
}
