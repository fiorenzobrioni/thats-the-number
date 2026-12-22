// The Lattice's pages (PLANNING.md §2, §7.27 to §7.29): the ladder of its numbers and their grids; the
// grid, with its cells and their signs, the keys in the number's shape, the line, the actions and their
// question; its end (Phase 5).
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.lattice"
}

dependencies {
    testImplementation(libs.androidx.junit)
    // The view model's tests keep their games in a real database, and the settings in a real file.
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.androidx.datastore.preferences)
}
