pluginManagement {
    // The convention plugins: every module's Android, Kotlin, Compose, Hilt
    // and Room setup is written once, in build-logic/, and applied by id.
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "thats-the-number"

// core:model and core:domain are pure Kotlin/JVM; feature modules depend on core:*, never on each
// other; :app wires everything together. A module joins here with its first code.
include(":app")
include(":core:model")
include(":core:domain")
include(":core:data")
include(":core:designsystem")
include(":core:testing")
// The two pages of the three scripts, out of the build since Phase 1's step 2 (PLANNING.md §15,
// Open 41): their sources wait in feature/ for the steps that change them in place, step 4 the
// game page and step 6 the start page, each joining here again with its step.
