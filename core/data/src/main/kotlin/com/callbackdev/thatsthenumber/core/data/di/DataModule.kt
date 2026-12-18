package com.callbackdev.thatsthenumber.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.callbackdev.thatsthenumber.core.data.SETTINGS_FILE
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.data.settingsStore
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    /** Never built to drop what it holds: a version it cannot migrate from is an error, not a clean start. */
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): ThatsTheNumberDatabase =
        Room.databaseBuilder(context, ThatsTheNumberDatabase::class.java, ThatsTheNumberDatabase.NAME)
            .addMigrations(*ThatsTheNumberDatabase.MIGRATIONS)
            .build()

    @Provides
    @Singleton
    fun settings(@ApplicationContext context: Context): DataStore<Preferences> =
        settingsStore { context.preferencesDataStoreFile(SETTINGS_FILE) }

    /**
     * Not a singleton: each read takes the zone the phone is in now, so a phone carried across a
     * time zone gives the local date it is there (PLANNING.md §4.6).
     */
    @Provides
    fun clock(): Clock = Clock.systemDefaultZone()

    /** The one reader of the time (PLANNING.md §3), made anew at every read for the same reason. */
    @Provides
    fun calendar(clock: Clock): DailyCalendar = DailyCalendar(clock)
}
