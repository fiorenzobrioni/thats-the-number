// Pure Kotlin/JVM: the game engines (PLANNING.md §4). Target and Riddle, their generators and pool,
// the daily, free play, the streak and the calendar's month, every rule tested on the JVM; the three
// scripts' engine aside under `scripts` until its last users leave. No Android: if a class here needs
// a `Context`, it is in the wrong module.
plugins {
    alias(libs.plugins.thatsthenumber.jvm.library)
}

dependencies {
    api(project(":core:model"))
}
