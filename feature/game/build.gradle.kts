// The game (PLANNING.md §2, §7.3, §7.4): the daily's page in its three scripts, with the grid, the
// keyboards and their marks, the refusals' line and the end card.
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.game"
}

dependencies {
    testImplementation(libs.androidx.junit)
    // The view model's tests keep their games in a real database.
    testImplementation(libs.androidx.room.runtime)
}
