// What the player did and chose (PLANNING.md §5): the games and their rows in Room, the settings
// in DataStore, the clock the daily reads and the ticker of the day's change. The repositories
// speak the domain's types; nothing above this module sees an entity.
plugins {
    alias(libs.plugins.thatsthenumber.android.library)
    alias(libs.plugins.thatsthenumber.android.hilt)
    alias(libs.plugins.thatsthenumber.android.room)
}

android {
    namespace = "com.callbackdev.thatsthenumber.core.data"
}

dependencies {
    api(project(":core:domain"))

    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
}
