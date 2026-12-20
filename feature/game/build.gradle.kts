// The games' pages (PLANNING.md §2, §7.3 to §7.8): Target's, with its table, its operations, its
// line, its actions and its end card; Riddle's; the number's card and sharing a result (Phase 2).
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.game"
}

dependencies {
    // The shared picture's FileProvider (PLANNING.md §7.19): AndroidX core, the catalog's already.
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.androidx.junit)
    // The view model's tests keep their games in a real database, and the settings in a real file.
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.androidx.datastore.preferences)
}
