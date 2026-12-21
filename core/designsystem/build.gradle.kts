// The Material 3 theme, typography, motion and the shared components: the
// family's design language (docs/adr/0002-design-language.md), with the game's own tiles.
plugins {
    alias(libs.plugins.thatsthenumber.android.library)
    alias(libs.plugins.thatsthenumber.android.compose)
}

android {
    namespace = "com.callbackdev.thatsthenumber.core.designsystem"
}

dependencies {
    // The settings the theme reads (the dress, the face).
    api(project(":core:model"))

    // The BOM is exported with the libraries, so every module that reaches Compose through this
    // one resolves the same versions.
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.material3)

    // The shared picture's FileProvider too (PLANNING.md §7.19).
    implementation(libs.androidx.core.ktx)
    // The sounds live as long as a game page is started (PLANNING.md §9): its lifecycle.
    implementation(libs.androidx.lifecycle.runtime.compose)

    testImplementation(libs.androidx.junit)
}
