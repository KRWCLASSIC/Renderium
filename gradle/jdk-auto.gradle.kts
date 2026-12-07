// Java toolchain wiring for a version subproject (applied from build.gradle.kts).
// Reads:  extra["mcVersion"] (Int)
// Writes: extra["targetJava"] (Int) - the Java release the mod is compiled for
//
// - sets source/target compatibility
// - scans the machine (vendor-agnostic) for installed JDKs, cached once on the root project
// - compiles with a forked javac from a matching JDK when the Gradle JVM is older than the target
// - runs `run*` tasks on the Java version the Minecraft version needs

import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainService
import java.io.File

val mcVersion = extra["mcVersion"] as Int

val targetJava = when {
    mcVersion >= 260100 -> 25
    mcVersion >= 12005 -> 21
    mcVersion >= 11800 -> 17
    mcVersion >= 11700 -> 16
    else -> 8
}
val runJava = when {
    mcVersion >= 260100 -> 25
    mcVersion >= 12005 -> 21
    mcVersion >= 11700 -> 17
    else -> 8
}
extra["targetJava"] = targetJava

val targetJavaEnum = when (targetJava) {
    25 -> JavaVersion.VERSION_25
    21 -> JavaVersion.VERSION_21
    17 -> JavaVersion.VERSION_17
    16 -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}
extensions.configure<JavaPluginExtension> {
    sourceCompatibility = targetJavaEnum
    targetCompatibility = targetJavaEnum
}

val isWin = System.getProperty("os.name").lowercase().contains("win")
val javaBin = if (isWin) "java.exe" else "java"
val javacBin = if (isWin) "javac.exe" else "javac"

@Suppress("UNCHECKED_CAST")
val discoveredJdks: Map<Int, File> = if (rootProject.extra.has("discoveredJdks")) {
    rootProject.extra["discoveredJdks"] as Map<Int, File>
} else {
    val found = linkedMapOf<Int, File>()

    fun parseMajor(releaseFile: File): Int? {
        if (!releaseFile.isFile) return null
        val line = releaseFile.useLines { lines -> lines.firstOrNull { it.startsWith("JAVA_VERSION=") } } ?: return null
        val raw = line.substringAfter('=').trim().trim('"')
        val parts = raw.split('.', '_', '-', '+')
        return if (parts.firstOrNull() == "1" && parts.size > 1) parts[1].toIntOrNull() else parts.firstOrNull()?.toIntOrNull()
    }

    fun inspectHome(dir: File?) {
        if (dir == null || !dir.isDirectory) return
        val home = if (File(dir, "Contents/Home/bin/$javaBin").isFile) File(dir, "Contents/Home") else dir
        if (!File(home, "bin/$javaBin").isFile) return
        val major = parseMajor(File(home, "release")) ?: return
        val hasJavac = File(home, "bin/$javacBin").isFile
        val existing = found[major]
        if (existing == null || (hasJavac && !File(existing, "bin/$javacBin").isFile)) {
            found[major] = home
        }
    }

    // Current JVM, JAVA_HOME, and PATH entries
    inspectHome(File(System.getProperty("java.home")))
    System.getenv("JAVA_HOME")?.let { inspectHome(File(it)) }
    System.getenv("PATH")?.split(File.pathSeparator)?.forEach { entry ->
        val f = File(entry)
        if (f.name.equals("bin", ignoreCase = true)) inspectHome(f.parentFile)
    }

    // Standard user & OS JVM installation roots (vendor-agnostic)
    val userHome = File(System.getProperty("user.home"))
    val scanParents = mutableListOf(
        File(userHome, ".jdks"),
        File(userHome, ".gradle/jdks"),
        File(userHome, ".sdkman/candidates/java"),
        File(userHome, "Library/Java/JavaVirtualMachines"),
        File("/Library/Java/JavaVirtualMachines"),
        File("/usr/lib/jvm")
    )
    if (isWin) {
        listOfNotNull(System.getenv("ProgramFiles"), System.getenv("ProgramFiles(x86)"), System.getenv("LOCALAPPDATA")?.let { "$it\\Programs" })
            .map { File(it) }
            .filter { it.isDirectory }
            .forEach { pf ->
                pf.listFiles()?.filter { it.isDirectory }?.forEach { vendorDir ->
                    inspectHome(vendorDir)
                    scanParents.add(vendorDir)
                }
            }
    }
    scanParents.filter { it.isDirectory }.forEach { parent ->
        parent.listFiles()?.filter { it.isDirectory }?.forEach { inspectHome(it) }
    }

    rootProject.extra.set("discoveredJdks", found)
    found
}

val toolchainService = extensions.getByType<JavaToolchainService>()

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(targetJava)
    if (targetJava > JavaVersion.current().majorVersion.toInt()) {
        val compileJdk = discoveredJdks[targetJava]
            ?: discoveredJdks.entries.filter { it.key >= targetJava }.minByOrNull { it.key }?.value
        if (compileJdk != null && File(compileJdk, "bin/$javacBin").isFile) {
            options.isFork = true
            options.forkOptions.javaHome = compileJdk
        } else {
            javaCompiler.set(toolchainService.compilerFor {
                languageVersion.set(JavaLanguageVersion.of(targetJava))
            })
        }
    }
}

tasks.withType<JavaExec>().configureEach {
    if (name.startsWith("run")) {
        val runJdk = discoveredJdks[runJava]
        if (runJdk != null) {
            executable(File(runJdk, "bin/$javaBin").absolutePath)
        } else {
            javaLauncher.set(toolchainService.launcherFor {
                languageVersion.set(JavaLanguageVersion.of(runJava))
            })
        }
    }
}
