pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.minecraftforge.net")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.architectury.dev/")
        maven("https://maven.fabricmc.net")
        maven("https://jitpack.io") {
            content {
                includeGroupByRegex("com\\.github\\..*")
            }
        }
    }

    resolutionStrategy.eachPlugin {
        when (requested.id.id) {
            "com.replaymod.preprocess" -> useModule("com.github.ReplayMod:preprocessor:dc13fe6d5b")
            "com.replaymod.preprocess-root" -> useModule("com.github.ReplayMod:preprocessor:dc13fe6d5b")
        }
    }
}

dependencyResolutionManagement {
    versionCatalogs.create("libs")
}

rootProject.name = "Renderium"
rootProject.buildFileName = "root.gradle.kts"

listOf(
    // 1.16 - 1.16.1
    "1.16.1-fabric",
    "1.16.1-forge",
    // 1.16.2 - 1.16.5
    "1.16.5-fabric",
    "1.16.5-forge",
    // 1.17 - 1.17.1
    "1.17.1-fabric",
    "1.17.1-forge",
    // 1.18 - 1.18.2
    "1.18.2-fabric",
    "1.18.2-forge",
    // 1.19 - 1.19.2
    "1.19.2-fabric",
    "1.19.2-forge",
    // 1.19.3
    "1.19.3-fabric",
    "1.19.3-forge",
    // 1.19.4
    "1.19.4-fabric",
    "1.19.4-forge",
    // 1.20 - 1.20.1
    "1.20.1-fabric",
    "1.20.1-forge",
    // 1.20.2 - 1.20.4
    "1.20.4-fabric",
    "1.20.4-forge",
    "1.20.4-neoforge",
    // 1.20.5 - 1.20.6
    "1.20.6-fabric",
    "1.20.6-neoforge",
    // 1.21 - 1.21.1
    "1.21.1-fabric",
    "1.21.1-neoforge",
    // 1.21.2 - 1.21.4
    "1.21.4-fabric",
    "1.21.4-neoforge",
    // 1.21.5
    "1.21.5-fabric",
    "1.21.5-neoforge",
    // 1.21.6 - 1.21.8
    "1.21.8-fabric",
    "1.21.8-neoforge",
    // 1.21.9 - 1.21.10
    "1.21.10-fabric",
    "1.21.10-neoforge",
    // 1.21.11
    "1.21.11-fabric",
    "1.21.11-neoforge",
    // 26.1 - 26.1.2 (unobfuscated)
    "26.1.2-fabric",
    "26.1.2-neoforge",
    // 26.2 (unobfuscated)
    "26.2-fabric",
    "26.2-neoforge",
    // 26.3 (unobfuscated)
    "26.3-fabric",
    "26.3-neoforge",
    // 26.4 (unobfuscated)
    "26.4-fabric",
    "26.4-neoforge"
).forEach { version ->
    include(":$version")
    project(":$version").apply {
        val dir = file("versions/$version")
        dir.mkdirs()
        projectDir = dir
        buildFileName = "../../build.gradle.kts"
    }
}
