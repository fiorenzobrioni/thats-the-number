// The start page (PLANNING.md §2, §7.12, §7.13): today's three numbers with their streaks, the
// calendar of the dailies and its days, free play at a level, and Hard.
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.home"
}

dependencies {
    testImplementation(libs.androidx.junit)
    // The view model's tests keep their games in a real database, and the settings in a real file.
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.androidx.datastore.preferences)
}
