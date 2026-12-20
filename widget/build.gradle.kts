// The home-screen card «Today's numbers» (PLANNING.md §8, Phase 3, step 6), on Jetpack Glance: which
// of today's two games are done and the streaks, on the family's card; its receiver, its settings page
// with the real card as its preview, and what keeps it fresh (a move that changes a row, the
// non-wakeup midnight alarm, the exempt broadcasts).
plugins {
    alias(libs.plugins.thatsthenumber.android.library)
    alias(libs.plugins.thatsthenumber.android.compose)
    alias(libs.plugins.thatsthenumber.android.hilt)
}

android {
    namespace = "com.callbackdev.thatsthenumber.widget"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    testImplementation(project(":core:testing"))

    implementation(libs.androidx.glance.appwidget)
    // Glance runs its sessions on WorkManager; named here so the version pinned in the catalog is
    // the one that resolves (PLANNING.md §1).
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.junit)
    // The updater's test reads a real database and settings file, as the app does.
    testImplementation(libs.androidx.room.runtime)
}
