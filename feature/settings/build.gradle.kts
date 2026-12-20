// The settings (PLANNING.md §2): Your data, its first page (§7.18, Open 51), a copy of the games,
// the milestones and the choices saved to a file and one brought back; Phase 3's page of choices
// joins it.
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.settings"
}

dependencies {
    // The file pickers of the Storage Access Framework: no storage permission.
    implementation(libs.androidx.activity.compose)

    testImplementation(libs.androidx.junit)
    // The view model's tests keep their games in a real database, and the settings in a real file.
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.androidx.datastore.preferences)
}
