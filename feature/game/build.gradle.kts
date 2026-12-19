// The game (PLANNING.md §2, §7.3, §7.4, §7.14): a game's page in its three scripts at their levels,
// with the grid, the keyboards and their marks, the refusals' line, Hard, a free number left, and the
// end card with what comes next.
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
