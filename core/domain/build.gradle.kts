// Pure Kotlin/JVM: the game engine (PLANNING.md §4). The three scripts, the marks, a game, the seeded
// generator, the daily's pools and orders, every rule tested on the JVM. No Android: if a class here
// needs a `Context`, it is in the wrong module.
plugins {
    alias(libs.plugins.thatsthenumber.jvm.library)
}

dependencies {
    api(project(":core:model"))
}
