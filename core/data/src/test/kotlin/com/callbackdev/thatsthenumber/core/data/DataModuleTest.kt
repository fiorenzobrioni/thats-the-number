package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.data.di.DataModule
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.ZoneId
import java.util.TimeZone

/**
 * What the app is given (PLANNING.md §5): the database and the settings in the two files the
 * backup's allowlist names, and the phone's own clock.
 */
@RunWith(AndroidJUnit4::class)
class DataModuleTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `the database and the settings are the files the backup carries`() = runTest {
        val database = DataModule.database(context)
        try {
            // Opened in earnest: Room makes its file at the first query, not when it is built.
            assertThat(GameRepository(database) { DailyCalendar(DataModule.clock()) }.load(1)).isNull()
            assertThat(database.openHelper.databaseName).isEqualTo(ThatsTheNumberDatabase.NAME)
            assertThat(ThatsTheNumberDatabase.NAME).isEqualTo("thatsthenumber.db")
            assertThat(context.getDatabasePath("thatsthenumber.db").exists()).isTrue()
        } finally {
            database.close()
        }

        SettingsRepository(DataModule.settings(context)).setPalette(AppPalette.PAPER)
        assertThat(context.filesDir.resolve("datastore/settings.preferences_pb").exists()).isTrue()
    }

    @Test
    fun `the clock is the phone's, in the zone it is in now`() {
        val home = TimeZone.getDefault()
        try {
            for (zone in listOf("Europe/Rome", "Asia/Tokyo", "America/Los_Angeles")) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone))
                // Asked again after the phone has moved, the clock is the new zone's: never kept.
                assertThat(DataModule.clock().zone).isEqualTo(ZoneId.of(zone))
                assertThat(DataModule.calendar(DataModule.clock()).today()).isEqualTo(LocalDate.now(ZoneId.of(zone)))
            }
        } finally {
            TimeZone.setDefault(home)
        }
    }
}
