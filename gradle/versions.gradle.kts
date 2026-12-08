// Per-Minecraft-version ranges and loader/API dependency versions (applied from build.gradle.kts).
// Reads:  extra["mcVersion"] (Int), extra["mcVersionStr"] (String), extra["loaderStr"] (String)
// Writes: extra["mcRangeLabel"] (String), extra["fabricMcRange"] (String), extra["forgeMcRange"] (String),
//         extra["modrinthGameVersions"] (List<String>), extra["forgeLoaderRange"] (String),
//         extra["fabricLoaderVersion"] (String), extra["fabricApiVersion"] (String),
//         extra["forgeVersion"] (String), extra["neoforgeVersion"] (String)

data class McRange(
    val label: String,
    val fabric: String,
    val forge: String,
    val modrinthVersions: List<String>,
    /** Per-loader override of [modrinthVersions] (key = loaderStr) for releases a loader never shipped for. */
    val loaderVersions: Map<String, List<String>> = emptyMap()
) {
    fun versionsFor(loaderStr: String): List<String> = loaderVersions[loaderStr] ?: modrinthVersions
    fun labelFor(loaderStr: String): String {
        val v = loaderVersions[loaderStr] ?: return label
        return if (v.size == 1) v.first() else "${v.first()}-${v.last()}"
    }
}

val mcVersion = extra["mcVersion"] as Int
val mcVersionStr = extra["mcVersionStr"] as String
val loaderStr = extra["loaderStr"] as String

val mcRange = when (mcVersion) {
    11601  -> McRange("1.16-1.16.1",    ">=1.16 <=1.16.1",    "[1.16.1,1.16.2)", listOf("1.16", "1.16.1"), mapOf("forge" to listOf("1.16.1")))
    11605  -> McRange("1.16.2-1.16.5",  ">=1.16.2 <=1.16.5",  "[1.16.2,1.17)",   listOf("1.16.2", "1.16.3", "1.16.4", "1.16.5"))
    11701  -> McRange("1.17-1.17.1",    ">=1.17 <=1.17.1",    "[1.17.1,1.18)",   listOf("1.17", "1.17.1"), mapOf("forge" to listOf("1.17.1")))
    11802  -> McRange("1.18-1.18.2",    ">=1.18 <=1.18.2",    "[1.18,1.19)",     listOf("1.18", "1.18.1", "1.18.2"))
    11902  -> McRange("1.19-1.19.2",    ">=1.19 <=1.19.2",    "[1.19,1.19.3)",   listOf("1.19", "1.19.1", "1.19.2"))
    11903  -> McRange("1.19.3",         "1.19.3",             "[1.19.3,1.19.4)", listOf("1.19.3"))
    11904  -> McRange("1.19.4",         "1.19.4",             "[1.19.4,1.20)",   listOf("1.19.4"))
    12001  -> McRange("1.20-1.20.1",    ">=1.20 <=1.20.1",    "[1.20,1.20.2)",   listOf("1.20", "1.20.1"))
    12004  -> McRange("1.20.2-1.20.4",  ">=1.20.2 <=1.20.4",  "[1.20.2,1.20.5)", listOf("1.20.2", "1.20.3", "1.20.4"))
    12006  -> McRange("1.20.5-1.20.6",  ">=1.20.5 <=1.20.6",  "[1.20.5,1.21)",   listOf("1.20.5", "1.20.6"))
    12101  -> McRange("1.21-1.21.1",    ">=1.21 <=1.21.1",    "[1.21,1.21.2)",   listOf("1.21", "1.21.1"))
    12104  -> McRange("1.21.2-1.21.4",  ">=1.21.2 <=1.21.4",  "[1.21.2,1.21.5)", listOf("1.21.2", "1.21.3", "1.21.4"))
    12105  -> McRange("1.21.5",         "1.21.5",             "[1.21.5,1.21.6)", listOf("1.21.5"))
    12108  -> McRange("1.21.6-1.21.8",  ">=1.21.6 <=1.21.8",  "[1.21.6,1.21.9)", listOf("1.21.6", "1.21.7", "1.21.8"))
    12110  -> McRange("1.21.9-1.21.10", ">=1.21.9 <=1.21.10", "[1.21.9,1.21.11)",listOf("1.21.9", "1.21.10"))
    12111  -> McRange("1.21.11",        "1.21.11",            "[1.21.11,26.1)",  listOf("1.21.11"))
    260102 -> McRange("26.1-26.1.2",    ">=26.1 <=26.1.2",    "[26.1,26.2)",     listOf("26.1", "26.1.1", "26.1.2"))
    260200 -> McRange("26.2",           "26.2",               "[26.2,26.3)",     listOf("26.2"))
    260300 -> McRange("26.3",           ">=26.3 <26.4",       "[26.3,26.4)",     listOf("26.3"))
    260400 -> McRange("26.4",           ">=26.4 <26.5",       "[26.4,26.5)",     listOf("26.4"))
    else   -> McRange(mcVersionStr, mcVersionStr, "[$mcVersionStr]", listOf(mcVersionStr))
}

extra["mcRangeLabel"] = mcRange.labelFor(loaderStr)
extra["fabricMcRange"] = mcRange.fabric
extra["forgeMcRange"] = mcRange.forge
extra["modrinthGameVersions"] = mcRange.versionsFor(loaderStr)
extra["forgeLoaderRange"] = when {
    loaderStr == "neoforge" -> "[2,)"
    mcVersion < 11700 -> "[32,)"
    else -> "[37,)"
}

if (loaderStr == "fabric") {
    extra["fabricLoaderVersion"] = if (mcVersion >= 12100) "0.20.1" else "0.15.11"
    extra["fabricApiVersion"] = when (mcVersion) {
        11601, 11605 -> "0.42.0+1.16"
        11701  -> "0.46.1+1.17"
        11802  -> "0.77.0+1.18.2"
        11902  -> "0.77.0+1.19.2"
        11903  -> "0.76.1+1.19.3"
        11904  -> "0.87.2+1.19.4"
        12001  -> "0.92.13+1.20.1"
        12004  -> "0.97.3+1.20.4"
        12006  -> "0.100.8+1.20.6"
        12101  -> "0.116.19+1.21.1"
        12104  -> "0.119.4+1.21.4"
        12105  -> "0.128.2+1.21.5"
        12108  -> "0.136.1+1.21.8"
        12110  -> "0.138.4+1.21.10"
        12111  -> "0.141.7+1.21.11"
        260102 -> "0.155.4+26.1.2"
        260200 -> "0.161.1+26.2"
        260300 -> "0.169.0+26.3"
        260400 -> "0.169.2+26.4"
        else   -> error("No Fabric API version for $mcVersionStr")
    }
} else if (loaderStr == "forge") {
    extra["forgeVersion"] = when (mcVersion) {
        11601 -> "32.0.108"
        11605 -> "36.2.42"
        11701 -> "37.1.1"
        11802 -> "40.3.12"
        11902 -> "43.5.2"
        11903 -> "44.1.23"
        11904 -> "45.4.5"
        12001 -> "47.4.5"
        12004 -> "49.2.13"
        else  -> error("No Forge version for $mcVersionStr")
    }
} else if (loaderStr == "neoforge") {
    extra["neoforgeVersion"] = when (mcVersion) {
        12004  -> "20.4.253"
        12006  -> "20.6.144"
        12101  -> "21.1.268"
        12104  -> "21.4.161"
        12105  -> "21.5.101"
        12108  -> "21.8.57"
        12110  -> "21.10.64"
        12111  -> "21.11.48"
        260102 -> "26.1.2.130"
        260200 -> "26.2.0.95"
        260300 -> "26.3.0.119"
        260400 -> "26.4.0.0-beta"
        else   -> error("No NeoForge version for $mcVersionStr")
    }
}
