// The Notebook (PLANNING.md §2, §4.14, §7.16): the numbers the counted games ended on, in pages of
// a hundred, each with its standing and its card; a number found by typing it, and the card's facts
// as lenses.
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.notebook"
}

dependencies {
    testImplementation(libs.androidx.junit)
    // The view model's tests keep their games in a real database.
    testImplementation(libs.androidx.room.runtime)
}
