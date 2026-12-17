package com.callbackdev.thatsthenumber.buildlogic

import org.gradle.api.Project
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters

/**
 * The build's KSP runs, one at a time. KSP2 runs in Gradle's own process, and two of its runs side
 * by side, in two modules, can leave one of them with nothing written and no error, about every
 * other run with the build parallel and never with it serial. So the KSP tasks take turns, and
 * everything else stays parallel.
 */
abstract class KspTurn : BuildService<BuildServiceParameters.None>

/**
 * Every KSP task of this module takes its turn at the build's one [KspTurn], and each run for a
 * variant is checked for what it had to write ([KspOutputCheck]). Once a module, whichever of the
 * conventions that bring KSP asks first.
 */
internal fun Project.kspOneAtATime() {
    if (extensions.extraProperties.has(GUARDED)) return
    extensions.extraProperties.set(GUARDED, true)
    val turn = gradle.sharedServices.registerIfAbsent("kspTurn", KspTurn::class.java) {
        maxParallelUsages.set(1)
    }
    val sources = file("src/main")
    tasks.matching { it.name.startsWith("ksp") && it.name.endsWith("Kotlin") }.configureEach {
        usesService(turn)
        // The variants' own runs (kspDebugKotlin, kspReleaseKotlin), not the tests'.
        val variant = KspOutputCheck.variantOf(name) ?: return@configureEach
        doLast(KspOutputCheck(path, sources, layout.buildDirectory.dir("generated/ksp/$variant").get().asFile))
    }
}

private const val GUARDED = "thatsthenumber.kspOneAtATime"
