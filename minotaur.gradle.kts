import com.modrinth.minotaur.Minotaur
import com.modrinth.minotaur.ModrinthExtension
import com.modrinth.minotaur.TaskModrinthUpload
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters

buildscript {
    repositories {
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.modrinth.minotaur:com.modrinth.minotaur.gradle.plugin:2.10.0")
    }
}

abstract class ModrinthUploadLock : BuildService<BuildServiceParameters.None>

val modrinthUploadLock = gradle.sharedServices.registerIfAbsent("modrinthUploadLock", ModrinthUploadLock::class.java) {
    maxParallelUsages.set(1)
}

fun modrinthSortKey(projectName: String): List<Int> {
    val parts = projectName.split("-", limit = 2)
    val ver = parts[0].split('.').map { it.toIntOrNull() ?: 0 }
    val major = ver.getOrElse(0) { 0 }
    val minor = ver.getOrElse(1) { 0 }
    val patch = ver.getOrElse(2) { 0 }
    // Oldest -> newest; within same MC version: forge -> neoforge -> fabric
    // so Modrinth's reverse-chronological list shows newest Fabric on top.
    val loaderRank = when (parts.getOrElse(1) { "" }) {
        "forge" -> 0
        "neoforge" -> 1
        "fabric" -> 2
        else -> 3
    }
    return listOf(major, minor, patch, loaderRank)
}

val versionComparator = Comparator<String> { a, b ->
    val ka = modrinthSortKey(a)
    val kb = modrinthSortKey(b)
    for (i in 0 until minOf(ka.size, kb.size)) {
        val cmp = ka[i].compareTo(kb[i])
        if (cmp != 0) return@Comparator cmp
    }
    a.compareTo(b)
}

val orderedUploadNames: List<String> = subprojects
    .map { it.name }
    .filter { it.contains("-") }
    .sortedWith(versionComparator)

val modrinthProjectId = (findProperty("modrinth_project_id")?.toString()
    ?: findProperty("mod_id")?.toString()
    ?: rootProject.name.lowercase())
val modDisplayName = findProperty("mod_name")?.toString() ?: rootProject.name
val modId = findProperty("mod_id")?.toString() ?: rootProject.name.lowercase()
val modVersion = findProperty("mod_version")?.toString() ?: "0.1.0"
// Official Minotaur 2.10+ Environment values:
// client_only, server_only, dedicated_server_only, client_and_server,
// client_only_server_optional, server_only_client_optional,
// client_or_server_prefers_both, client_or_server, singleplayer_only
val defaultEnv = findProperty("modrinth_environment")?.toString() ?: "client_only"

val envChoices = linkedMapOf(
    "Client-side only (client_only)" to "client_only",
    "Client & server — prefers both (client_or_server_prefers_both)" to "client_or_server_prefers_both",
    "Client required, server optional (client_only_server_optional)" to "client_only_server_optional",
    "Client & server required (client_and_server)" to "client_and_server",
    "Server required, client optional (server_only_client_optional)" to "server_only_client_optional",
    "Server-side only (server_only)" to "server_only",
    "Dedicated server only (dedicated_server_only)" to "dedicated_server_only",
    "Client or server (client_or_server)" to "client_or_server",
    "Singleplayer only (singleplayer_only)" to "singleplayer_only",
    "Don't set (use project default)" to ""
)

val isModrinthRun = gradle.startParameter.taskNames.any { it.contains("modrinth", ignoreCase = true) }
val isGradleDryRun = gradle.startParameter.isDryRun

if (isModrinthRun) {
    val cliDryRun = findProperty("modrinthDryRun")?.toString()?.equals("true", ignoreCase = true)
    val cliReleaseType = findProperty("releaseType")?.toString()
    val cliChangelog = findProperty("changelog")?.toString()
    val cliAttachSources = findProperty("attachSources")?.toString()?.equals("true", ignoreCase = true)
    val cliEnvironment = findProperty("environment")?.toString()
    val headlessMode = isGradleDryRun ||
        findProperty("modrinthHeadless")?.toString()?.equals("true", ignoreCase = true) == true

    val tokenFile = rootProject.file("modrinth.token")
    val tokenVal = if (tokenFile.exists()) tokenFile.readText().trim() else System.getenv("MODRINTH_TOKEN")?.trim()
    if (tokenVal.isNullOrBlank() && !(isGradleDryRun || cliDryRun == true)) {
        throw GradleException("No Modrinth token found! Create a 'modrinth.token' file in the project root or set MODRINTH_TOKEN.")
    }
    extra.set("modrinthToken", tokenVal ?: "dryrun_token")

    if (headlessMode) {
        extra.set("modrinthReleaseType", cliReleaseType ?: "release")
        extra.set("modrinthChangelog", cliChangelog ?: "")
        extra.set("modrinthSkippedJars", emptyList<String>())
        extra.set("modrinthAttachSources", cliAttachSources ?: true)
        extra.set("modrinthEnvironment", cliEnvironment ?: defaultEnv)
        extra.set("modrinthDryRun", isGradleDryRun || (cliDryRun == true))
    } else {
        System.setProperty("java.awt.headless", "false")

        val releaseType = cliReleaseType ?: run {
            val options = arrayOf("release", "beta", "alpha")
            val selection = javax.swing.JOptionPane.showInputDialog(
                null,
                "Select Release Type:",
                "Modrinth Upload ($modDisplayName $modVersion)",
                javax.swing.JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            ) ?: throw GradleException("Modrinth upload cancelled by user.")
            selection.toString()
        }

        val changelogInput = cliChangelog ?: run {
            val textArea = javax.swing.JTextArea(10, 48)
            val scrollPane = javax.swing.JScrollPane(textArea)
            val result = javax.swing.JOptionPane.showConfirmDialog(
                null,
                scrollPane,
                "Enter Changelog ($modDisplayName $modVersion)",
                javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE
            )
            if (result != javax.swing.JOptionPane.OK_OPTION) {
                throw GradleException("Modrinth upload cancelled by user.")
            }
            textArea.text
        }

        val panel = javax.swing.JPanel()
        panel.layout = javax.swing.BoxLayout(panel, javax.swing.BoxLayout.Y_AXIS)
        panel.add(javax.swing.JLabel("Ready to upload JARs to Modrinth project '$modrinthProjectId' (oldest -> newest)"))
        panel.add(javax.swing.JLabel("Release Type: $releaseType  |  Version: $modVersion"))
        panel.add(javax.swing.Box.createRigidArea(java.awt.Dimension(0, 8)))

        val checkBoxes = linkedMapOf<String, javax.swing.JCheckBox>()
        val cbListPanel = javax.swing.JPanel()
        cbListPanel.layout = javax.swing.BoxLayout(cbListPanel, javax.swing.BoxLayout.Y_AXIS)

        orderedUploadNames.forEach { projName ->
            val parts = projName.split("-", limit = 2)
            val mcVer = parts[0]
            val loader = parts[1]
            val loaderCap = when (loader) {
                "neoforge" -> "NeoForge"
                else -> loader.replaceFirstChar { it.uppercaseChar() }
            }
            val cb = javax.swing.JCheckBox("$modDisplayName $modVersion $loaderCap $mcVer  ($projName)")
            cb.isSelected = true
            checkBoxes[projName] = cb
            cbListPanel.add(cb)
        }

        val toggleRow = javax.swing.JPanel(java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0))
        val selectAllBtn = javax.swing.JButton("Select All").apply {
            addActionListener { checkBoxes.values.forEach { it.isSelected = true } }
        }
        val deselectAllBtn = javax.swing.JButton("Deselect All").apply {
            addActionListener { checkBoxes.values.forEach { it.isSelected = false } }
        }
        val fabricOnlyBtn = javax.swing.JButton("Fabric Only").apply {
            addActionListener { checkBoxes.forEach { (k, cb) -> cb.isSelected = k.endsWith("-fabric") } }
        }
        toggleRow.add(selectAllBtn)
        toggleRow.add(deselectAllBtn)
        toggleRow.add(fabricOnlyBtn)
        panel.add(toggleRow)

        val cbScroll = javax.swing.JScrollPane(cbListPanel)
        cbScroll.preferredSize = java.awt.Dimension(520, 260)
        panel.add(cbScroll)

        panel.add(javax.swing.Box.createRigidArea(java.awt.Dimension(0, 8)))
        val attachSourcesCb = javax.swing.JCheckBox(
            "Attach sources JAR (official sources-jar type for Modrinth Maven)",
            cliAttachSources ?: true
        )
        panel.add(attachSourcesCb)
        val dryRunCb = javax.swing.JCheckBox(
            "Dry-run (Minotaur debugMode — validate & print upload payloads without uploading)",
            cliDryRun == true
        )
        panel.add(dryRunCb)

        panel.add(javax.swing.Box.createRigidArea(java.awt.Dimension(0, 8)))
        panel.add(javax.swing.JLabel("Environment (official Minotaur field):"))
        val envBox = javax.swing.JComboBox(envChoices.keys.toTypedArray())
        val initialEnvKey = envChoices.entries.firstOrNull { it.value.equals(cliEnvironment ?: defaultEnv, ignoreCase = true) }?.key
            ?: envChoices.keys.first()
        envBox.selectedItem = initialEnvKey
        panel.add(envBox)

        panel.add(javax.swing.Box.createRigidArea(java.awt.Dimension(0, 8)))
        panel.add(javax.swing.JLabel("Changelog:"))
        val clArea = javax.swing.JTextArea(5, 48).apply {
            text = changelogInput
            isEditable = false
            font = java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12)
        }
        panel.add(javax.swing.JScrollPane(clArea))

        val finalConfirm = javax.swing.JOptionPane.showConfirmDialog(
            null,
            panel,
            "Confirm Modrinth Upload ($modDisplayName $modVersion)",
            javax.swing.JOptionPane.OK_CANCEL_OPTION,
            javax.swing.JOptionPane.PLAIN_MESSAGE
        )
        if (finalConfirm != javax.swing.JOptionPane.OK_OPTION) {
            throw GradleException("Modrinth upload cancelled by user.")
        }

        val selectedEnvValue = envChoices[envBox.selectedItem?.toString()] ?: ""

        extra.set("modrinthReleaseType", releaseType)
        extra.set("modrinthChangelog", changelogInput)
        extra.set("modrinthSkippedJars", checkBoxes.filter { !it.value.isSelected }.map { it.key })
        extra.set("modrinthAttachSources", attachSourcesCb.isSelected)
        extra.set("modrinthEnvironment", selectedEnvValue)
        extra.set("modrinthDryRun", dryRunCb.isSelected)
    }
} else {
    extra.set("modrinthToken", "")
    extra.set("modrinthReleaseType", "release")
    extra.set("modrinthChangelog", "")
    extra.set("modrinthSkippedJars", emptyList<String>())
    extra.set("modrinthAttachSources", false)
    extra.set("modrinthEnvironment", defaultEnv)
    extra.set("modrinthDryRun", false)
}

subprojects {
    if (!name.contains("-")) return@subprojects

    afterEvaluate {
        apply<Minotaur>()

        val rangeLabel = if (extra.has("mcRangeLabel")) extra["mcRangeLabel"].toString() else name.substringBefore("-")
        val loaderStr = if (extra.has("modrinthLoader")) extra["modrinthLoader"].toString() else name.substringAfter("-")
        val loaderCap = when (loaderStr) {
            "neoforge" -> "NeoForge"
            else -> loaderStr.replaceFirstChar { it.uppercaseChar() }
        }
        @Suppress("UNCHECKED_CAST")
        val gameVers: List<String> = if (extra.has("modrinthGameVersions")) {
            extra["modrinthGameVersions"] as List<String>
        } else {
            listOf(name.substringBefore("-"))
        }
        val jarTaskName = if (extra.has("releaseJarTaskName")) extra["releaseJarTaskName"].toString() else "remapJar"
        val attachSources = rootProject.extra["modrinthAttachSources"] as? Boolean ?: false
        val envValue = rootProject.extra["modrinthEnvironment"]?.toString().orEmpty()
        val dryRun = rootProject.extra["modrinthDryRun"] as? Boolean ?: false
        val sourcesTaskName = if (tasks.findByName("remapSourcesJar") != null) "remapSourcesJar" else "sourcesJar"

        val skippedJars = rootProject.extra["modrinthSkippedJars"] as? List<*> ?: emptyList<Any>()
        val myIdx = orderedUploadNames.indexOf(project.name)
        val precedingUploadTasks = if (myIdx > 0) orderedUploadNames.subList(0, myIdx).map { ":$it:modrinth" } else emptyList()

        tasks.withType<TaskModrinthUpload>().configureEach {
            onlyIf { !skippedJars.contains(project.name) }
            usesService(modrinthUploadLock)
            precedingUploadTasks.forEach { mustRunAfter(it) }
            doFirst {
                val tag = if (dryRun) "DRY-RUN" else "UPLOAD"
                println("[Modrinth $tag ${myIdx + 1}/${orderedUploadNames.size}] $modDisplayName $modVersion ($rangeLabel $loaderCap) -> $gameVers")
            }
            doLast {
                if (!dryRun) {
                    // Guarantee strictly increasing 1s-resolution Modrinth timestamps & stay gentle on rate limits
                    Thread.sleep(1100)
                }
            }
        }

        extensions.configure<ModrinthExtension>("modrinth") {
            token.set(rootProject.extra["modrinthToken"].toString())
            projectId.set(modrinthProjectId)
            versionName.set("$modDisplayName $modVersion ($rangeLabel $loaderCap)")
            versionNumber.set("$modVersion+$rangeLabel-$loaderStr")
            versionType.set(rootProject.extra["modrinthReleaseType"].toString())
            changelog.set(rootProject.extra["modrinthChangelog"].toString())
            if (envValue.isNotBlank()) {
                environment.set(envValue)
            }
            debugMode.set(dryRun)
            uploadFile.set(tasks.named(jarTaskName))
            if (attachSources && tasks.findByName(sourcesTaskName) != null) {
                additionalFiles {
                    sourcesJar(tasks.named(sourcesTaskName))
                }
            }
            gameVersions.addAll(gameVers)
            loaders.add(loaderStr)

            dependencies {
                if (loaderStr == "fabric") {
                    required.project("fabric-api")
                }
            }
        }
    }
}
