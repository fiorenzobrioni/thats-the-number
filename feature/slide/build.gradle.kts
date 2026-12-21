// Slide's pages (PLANNING.md §2, §7.24 to §7.26): the board, its one page for the four modes, with
// the tiles' motion, the four keys, the line, the actions and the classic's question (Phase 4).
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.slide"
}

dependencies {
    testImplementation(libs.androidx.junit)
    // The view model's tests keep their games in a real database, and the settings in a real file.
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.androidx.datastore.preferences)
}
