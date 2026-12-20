// The first run (PLANNING.md §2, §4.17, §7.20): the welcome, the level for both games, then the
// guided first game, which is :feature:game's.
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.onboarding"
}

dependencies {
    // The system's back, page by page through the run.
    implementation(libs.androidx.activity.compose)

    testImplementation(libs.androidx.junit)
    // The view model's tests keep their games in a real database, and the settings in a real file.
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.androidx.datastore.preferences)
}
