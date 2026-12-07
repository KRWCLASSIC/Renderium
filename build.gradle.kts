import net.fabricmc.loom.api.LoomGradleExtensionAPI

plugins {
    java
    `maven-publish`
    alias(libs.plugins.architecturyPlugin)
}

data class Platform(
    val mcMajor: Int,
    val mcMinor: Int,
    val mcPatch: Int,
    val loader: Loader
) {
    val mcVersion = mcMajor * 10000 + mcMinor * 100 + mcPatch
    val mcVersionStr = if (mcMajor >= 26) {
        if (mcPatch == 0) "$mcMajor.$mcMinor" else "$mcMajor.$mcMinor.$mcPatch"
    } else {
        listOf(mcMajor, mcMinor, mcPatch).dropLastWhile { it == 0 }.joinToString(".")
    }
    val loaderStr = loader.name.lowercase()
    val isFabric = loader == Loader.Fabric
    val isForge = loader == Loader.Forge
    val isNeoForge = loader == Loader.NeoForge
    val isUnobfuscated = mcVersion >= 260100

    enum class Loader { Fabric, Forge, NeoForge }

    companion object {
        fun of(project: Project): Platform {
            val (versionStr, loaderStr) = project.name.split("-", limit = 2)
            val parts = versionStr.split('.').map { it.toInt() }
            val major = parts[0]
            val minor = parts.getOrElse(1) { 0 }
            val patch = parts.getOrElse(2) { 0 }
            val loader = Loader.values().first { it.name.equals(loaderStr, ignoreCase = true) }
            return Platform(major, minor, patch, loader)
        }
    }
}

val modPlatform = Platform.of(project)

extra["mcVersion"] = modPlatform.mcVersion
extra["mcVersionStr"] = modPlatform.mcVersionStr
extra["loaderStr"] = modPlatform.loaderStr
extra["isUnobfuscated"] = modPlatform.isUnobfuscated
extra["loom.platform"] = modPlatform.loaderStr

apply(plugin = if (modPlatform.isUnobfuscated) "dev.architectury.loom-no-remap" else "dev.architectury.loom")
apply(plugin = "com.replaymod.preprocess")
apply(from = rootProject.file("gradle/versions.gradle.kts"))
apply(from = rootProject.file("gradle/jdk-auto.gradle.kts"))

val modId = property("mod_id").toString()
val modVersion = property("mod_version").toString()
val rangeLabel = extra["mcRangeLabel"].toString()

version = "${modVersion}+${rangeLabel}-${modPlatform.loaderStr}"
group = "krw.mods"
base.archivesName.set(modId)

java {
    withSourcesJar()
}

architectury {
    platformSetupLoomIde()
    when (modPlatform.loader) {
        Platform.Loader.Fabric -> fabric()
        Platform.Loader.Forge -> forge()
        Platform.Loader.NeoForge -> neoForge()
    }
}

extensions.configure<com.replaymod.gradle.preprocess.PreprocessExtension>("preprocess") {
    vars.put("MC", modPlatform.mcVersion)
    vars.put("FABRIC", if (modPlatform.isFabric) 1 else 0)
    vars.put("FORGE", if (modPlatform.isForge) 1 else 0)
    vars.put("NEOFORGE", if (modPlatform.isNeoForge) 1 else 0)
    vars.put("FORGELIKE", if (modPlatform.isForge || modPlatform.isNeoForge) 1 else 0)
    vars.put("UNOBF", if (modPlatform.isUnobfuscated) 1 else 0)
}

extensions.configure<LoomGradleExtensionAPI>("loom") {
    runs {
        named("client") {
            name("Renderium Client (${project.name})")
            runDir("run/client")
            programArgs("--username", "RenderiumDev", "--width", "1280", "--height", "720")
        }
    }
}

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
    maven("https://maven.minecraftforge.net/")
    maven("https://maven.neoforged.net/releases")
    maven("https://maven.architectury.dev/")
    maven("https://jitpack.io")
}

dependencies {
    "minecraft"("com.mojang:minecraft:${modPlatform.mcVersionStr}")

    if (!modPlatform.isUnobfuscated) {
        val loomExt = project.extensions.getByType(LoomGradleExtensionAPI::class.java)
        if (modPlatform.mcVersion == 11601 && modPlatform.isForge) {
            // Forge 1.16.1 patches AbstractWidget (dng) to declare getHeight()I, which collides with Mojang's
            // dng.e()I -> getHeight. Rename the Mojang method in the named layer only; remapJar goes named -> srg.
            "mappings"(loomExt.layered {
                officialMojangMappings()
                addLayer(object : net.fabricmc.loom.api.mappings.layered.spec.MappingsSpec<net.fabricmc.loom.api.mappings.layered.MappingLayer> {
                    override fun createLayer(context: net.fabricmc.loom.api.mappings.layered.MappingContext) =
                        object : net.fabricmc.loom.api.mappings.layered.MappingLayer {
                            override fun getSourceNamespace() = net.fabricmc.loom.api.mappings.layered.MappingsNamespace.OFFICIAL
                            override fun visit(visitor: net.fabricmc.mappingio.MappingVisitor) {
                                val tree = net.fabricmc.mappingio.tree.MemoryMappingTree()
                                tree.visitNamespaces("official", listOf("named"))
                                // AbstractWidget.getHeight()I (dng.e) -> mc_getHeight
                                if (tree.visitClass("dng")) {
                                    tree.visitDstName(net.fabricmc.mappingio.MappedElementKind.CLASS, 0, "net/minecraft/client/gui/components/AbstractWidget")
                                    if (tree.visitMethod("e", "()I")) {
                                        tree.visitDstName(net.fabricmc.mappingio.MappedElementKind.METHOD, 0, "mc_getHeight")
                                    }
                                }
                                tree.visitEnd()
                                tree.accept(visitor)
                            }
                        }
                })
            })
        } else {
            "mappings"(loomExt.officialMojangMappings())
        }
    }

    val modDepCfg = if (modPlatform.isUnobfuscated) "implementation" else "modImplementation"

    when {
        modPlatform.isFabric -> {
            modDepCfg("net.fabricmc:fabric-loader:${project.extra["fabricLoaderVersion"]}")
            modDepCfg("net.fabricmc.fabric-api:fabric-api:${project.extra["fabricApiVersion"]}")
        }
        modPlatform.isForge -> {
            "forge"("net.minecraftforge:forge:${modPlatform.mcVersionStr}-${project.extra["forgeVersion"]}")
        }
        modPlatform.isNeoForge -> {
            "neoForge"("net.neoforged:neoforge:${project.extra["neoforgeVersion"]}")
        }
    }
}

apply(from = rootProject.file("gradle/packaging.gradle.kts"))
