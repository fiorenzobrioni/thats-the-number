// Pure Kotlin/JVM: the game engines (PLANNING.md §4). Target and Riddle, their generators and pool,
// the daily, free play, the streak and the calendar's month; the number's card, the Notebook, the
// statistics and the milestones, the backup file and the share text; every rule tested on the JVM.
// No Android: if a class here needs a `Context`, it is in the wrong module.
plugins {
    alias(libs.plugins.thatsthenumber.jvm.library)
    // The backup file (PLANNING.md §4.15): the library is the catalog's, the shell's already.
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    api(project(":core:model"))
    implementation(libs.kotlinx.serialization.json)
}
