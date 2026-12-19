// The games' pages (PLANNING.md §2, §7.3 to §7.8): Target's, with its table, its operations, its
// line, its actions and its end card; Riddle's joins it with Phase 1's step 5.
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.game"
}

dependencies {
    testImplementation(libs.androidx.junit)
    // The view model's tests keep their games in a real database, and the settings in a real file.
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.androidx.datastore.preferences)
}
