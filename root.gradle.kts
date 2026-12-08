plugins {
    alias(libs.plugins.loom) apply false
    alias(libs.plugins.loomNoRemap) apply false
    alias(libs.plugins.architecturyPlugin) apply false
    alias(libs.plugins.preprocessorRoot)
    alias(libs.plugins.minotaur) apply false
}

preprocess {
    val fabric11605 = createNode("1.16.5-fabric", 11605, "mojmap")
    val forge11605 = createNode("1.16.5-forge", 11605, "mojmap")
    forge11605.link(fabric11605)

    val fabric11601 = createNode("1.16.1-fabric", 11601, "mojmap")
    fabric11601.link(fabric11605)
    val forge11601 = createNode("1.16.1-forge", 11601, "mojmap")
    forge11601.link(fabric11601)

    val fabric11701 = createNode("1.17.1-fabric", 11701, "mojmap")
    fabric11701.link(fabric11605)
    val forge11701 = createNode("1.17.1-forge", 11701, "mojmap")
    forge11701.link(fabric11701)

    val fabric11802 = createNode("1.18.2-fabric", 11802, "mojmap")
    fabric11802.link(fabric11701)
    val forge11802 = createNode("1.18.2-forge", 11802, "mojmap")
    forge11802.link(fabric11802)

    val fabric11902 = createNode("1.19.2-fabric", 11902, "mojmap")
    fabric11902.link(fabric11802)
    val forge11902 = createNode("1.19.2-forge", 11902, "mojmap")
    forge11902.link(fabric11902)

    val fabric11903 = createNode("1.19.3-fabric", 11903, "mojmap")
    fabric11903.link(fabric11902)
    val forge11903 = createNode("1.19.3-forge", 11903, "mojmap")
    forge11903.link(fabric11903)

    val fabric11904 = createNode("1.19.4-fabric", 11904, "mojmap")
    fabric11904.link(fabric11903)
    val forge11904 = createNode("1.19.4-forge", 11904, "mojmap")
    forge11904.link(fabric11904)

    val fabric12001 = createNode("1.20.1-fabric", 12001, "mojmap")
    fabric12001.link(fabric11904)
    val forge12001 = createNode("1.20.1-forge", 12001, "mojmap")
    forge12001.link(fabric12001)

    val fabric12004 = createNode("1.20.4-fabric", 12004, "mojmap")
    fabric12004.link(fabric12001)
    val forge12004 = createNode("1.20.4-forge", 12004, "mojmap")
    forge12004.link(fabric12004)
    val neo12004 = createNode("1.20.4-neoforge", 12004, "mojmap")
    neo12004.link(fabric12004)

    val fabric12006 = createNode("1.20.6-fabric", 12006, "mojmap")
    fabric12006.link(fabric12004)
    val neo12006 = createNode("1.20.6-neoforge", 12006, "mojmap")
    neo12006.link(fabric12006)

    val fabric12101 = createNode("1.21.1-fabric", 12101, "mojmap")
    fabric12101.link(fabric12006)
    val neo12101 = createNode("1.21.1-neoforge", 12101, "mojmap")
    neo12101.link(fabric12101)

    val fabric12104 = createNode("1.21.4-fabric", 12104, "mojmap")
    fabric12104.link(fabric12101)
    val neo12104 = createNode("1.21.4-neoforge", 12104, "mojmap")
    neo12104.link(fabric12104)

    val fabric12105 = createNode("1.21.5-fabric", 12105, "mojmap")
    fabric12105.link(fabric12104)
    val neo12105 = createNode("1.21.5-neoforge", 12105, "mojmap")
    neo12105.link(fabric12105)

    val fabric12108 = createNode("1.21.8-fabric", 12108, "mojmap")
    fabric12108.link(fabric12105)
    val neo12108 = createNode("1.21.8-neoforge", 12108, "mojmap")
    neo12108.link(fabric12108)

    val fabric12110 = createNode("1.21.10-fabric", 12110, "mojmap")
    fabric12110.link(fabric12108)
    val neo12110 = createNode("1.21.10-neoforge", 12110, "mojmap")
    neo12110.link(fabric12110)

    val fabric12111 = createNode("1.21.11-fabric", 12111, "mojmap")
    fabric12111.link(fabric12110)
    val neo12111 = createNode("1.21.11-neoforge", 12111, "mojmap")
    neo12111.link(fabric12111)

    val fabric260102 = createNode("26.1.2-fabric", 260102, null)
    fabric260102.link(fabric12111)
    val neo260102 = createNode("26.1.2-neoforge", 260102, null)
    neo260102.link(fabric260102)

    val fabric2602 = createNode("26.2-fabric", 260200, null)
    fabric2602.link(fabric260102)
    val neo2602 = createNode("26.2-neoforge", 260200, null)
    neo2602.link(fabric2602)

    val fabric2603 = createNode("26.3-fabric", 260300, null)
    fabric2603.link(fabric2602)
    val neo2603 = createNode("26.3-neoforge", 260300, null)
    neo2603.link(fabric2603)

    val fabric2604 = createNode("26.4-fabric", 260400, null)
    fabric2604.link(fabric2603)
    val neo2604 = createNode("26.4-neoforge", 260400, null)
    neo2604.link(fabric2604)
}

apply(from = "minotaur.gradle.kts")
