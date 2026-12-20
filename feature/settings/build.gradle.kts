// The settings (PLANNING.md §2, §7.22): the page of choices, how to play, the licences and sources;
// and Your data, its first page (§7.18, Open 51), a copy of the games, the milestones and the
// choices saved to a file and one brought back.
plugins {
    alias(libs.plugins.thatsthenumber.android.feature)
}

android {
    namespace = "com.callbackdev.thatsthenumber.feature.settings"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        // The libraries' versions on the licences page, from the catalog: written in one place,
        // never copied into a string that would fall behind it.
        mapOf(
            "KOTLIN" to libs.versions.kotlin,
            "COROUTINES" to libs.versions.kotlinxCoroutines,
            "SERIALIZATION" to libs.versions.kotlinxSerialization,
            "ACTIVITY" to libs.versions.activityCompose,
            "COMPOSE_BOM" to libs.versions.composeBom,
            "LIFECYCLE" to libs.versions.lifecycle,
            "NAVIGATION3" to libs.versions.navigation3,
            "ROOM" to libs.versions.room,
            "DATASTORE" to libs.versions.datastore,
            "HILT" to libs.versions.hilt,
            "HILT_ANDROIDX" to libs.versions.hiltAndroidx,
            "GLANCE" to libs.versions.glance,
            "WORK" to libs.versions.work,
        ).forEach { (name, version) ->
            buildConfigField("String", "VERSION_$name", "\"${version.get()}\"")
        }
    }
}

dependencies {
    // The file pickers of the Storage Access Framework: no storage permission.
    implementation(libs.androidx.activity.compose)

    testImplementation(libs.androidx.junit)
    // The view models' tests keep their games in a real database, and the settings in a real file.
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.androidx.datastore.preferences)
}
