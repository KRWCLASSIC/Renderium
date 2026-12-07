// Resource processing, JAR licensing, collection, Minotaur extras, and Maven publishing (applied from build.gradle.kts).
// Reads:  extra["mcVersion"] (Int), extra["mcVersionStr"] (String), extra["loaderStr"] (String),
//         extra["isUnobfuscated"] (Boolean), extra["mcRangeLabel"] (String),
//         extra["fabricMcRange"] (String), extra["forgeMcRange"] (String), extra["forgeLoaderRange"] (String)
// Writes: extra["modrinthLoader"] (String), extra["releaseJarTaskName"] (String)

import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.jvm.tasks.Jar
import org.gradle.language.jvm.tasks.ProcessResources

val mcVersion = extra["mcVersion"] as Int
val mcVersionStr = extra["mcVersionStr"] as String
val loaderStr = extra["loaderStr"] as String
val isUnobfuscated = extra["isUnobfuscated"] as Boolean
val rangeLabel = extra["mcRangeLabel"] as String
val fabricMcRange = extra["fabricMcRange"].toString()
val forgeMcRange = extra["forgeMcRange"].toString()
val forgeLoaderRange = extra["forgeLoaderRange"].toString()

val modId = property("mod_id").toString()
val modName = property("mod_name").toString()
val modVersion = property("mod_version").toString()
val modDescription = property("mod_description").toString()
val modLicense = property("mod_license").toString()
val modHomepage = property("mod_homepage").toString()
val modSources = property("mod_sources").toString()
val modIssues = property("mod_issues").toString()

val isFabric = loaderStr == "fabric"
val usesLegacyModsToml = loaderStr == "forge" || (loaderStr == "neoforge" && mcVersion < 12005)
val fabricApiModId = if (mcVersion >= 11903) "fabric-api" else "fabric"

tasks.named<ProcessResources>("processResources") {
    val props = mapOf(
        "id" to modId,
        "name" to modName,
        "version" to modVersion,
        "description" to modDescription,
        "license" to modLicense,
        "homepage" to modHomepage,
        "sources" to modSources,
        "issues" to modIssues,
        "mcVersion" to mcVersionStr,
        "fabricMcRange" to fabricMcRange,
        "fabricApiModId" to fabricApiModId,
        "forgeMcRange" to forgeMcRange,
        "forgeLoaderRange" to forgeLoaderRange
    )
    inputs.properties(props)
    filesMatching(listOf("fabric.mod.json", "META-INF/mods.toml", "META-INF/neoforge.mods.toml")) {
        expand(props)
    }
    if (isFabric) {
        exclude("META-INF/mods.toml", "META-INF/neoforge.mods.toml", "pack.mcmeta")
    } else if (usesLegacyModsToml) {
        exclude("fabric.mod.json", "META-INF/neoforge.mods.toml")
    } else {
        exclude("fabric.mod.json", "META-INF/mods.toml")
    }
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_${modId}" }
    }
}

val releaseJarTaskName = if (isUnobfuscated) "jar" else "remapJar"
extra["modrinthLoader"] = loaderStr
extra["releaseJarTaskName"] = releaseJarTaskName

tasks.register<Copy>("collectJar") {
    group = "renderium"
    dependsOn(releaseJarTaskName)
    from(tasks.named(releaseJarTaskName))
    into(rootProject.layout.buildDirectory.dir("jars"))
}

extensions.configure<PublishingExtension>("publishing") {
    publications {
        create<MavenPublication>("mavenJava") {
            groupId = project.group.toString()
            artifactId = "${modId}-${rangeLabel}-${loaderStr}"
            version = modVersion
            artifact(tasks.named(releaseJarTaskName))
            artifact(tasks.named("sourcesJar"))
            pom {
                licenses {
                    license {
                        name.set(modLicense)
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
            }
        }
    }
}
