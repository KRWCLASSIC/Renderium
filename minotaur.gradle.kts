import com.modrinth.minotaur.Minotaur
import com.modrinth.minotaur.ModrinthExtension
import com.modrinth.minotaur.TaskModrinthUpload

buildscript {
    repositories {
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.modrinth.minotaur:com.modrinth.minotaur.gradle.plugin:2.8.7")
    }
}

val modrinthProjectId = (findProperty("modrinth_project_id")?.toString()
    ?: findProperty("mod_id")?.toString()
    ?: rootProject.name.lowercase())
val modDisplayName = findProperty("mod_name")?.toString() ?: rootProject.name
val modId = findProperty("mod_id")?.toString() ?: rootProject.name.lowercase()
val modVersion = findProperty("mod_version")?.toString() ?: "0.1.0"
val defaultEnv = findProperty("modrinth_default_env")?.toString() ?: "Client-side only"

val isModrinthRun = gradle.startParameter.taskNames.any { it.contains("modrinth", ignoreCase = true) }

if (isModrinthRun) {
    val tokenFile = rootProject.file("modrinth.token")
    val tokenVal = if (tokenFile.exists()) tokenFile.readText().trim() else System.getenv("MODRINTH_TOKEN")?.trim()
    if (tokenVal.isNullOrBlank()) {
        throw GradleException("No Modrinth token found! Create a 'modrinth.token' file in the project root or set MODRINTH_TOKEN.")
    }
    extra.set("modrinthToken", tokenVal)

    val cliReleaseType = findProperty("releaseType")?.toString()
    val cliChangelog = findProperty("changelog")?.toString()
    val cliAttachSources = findProperty("attachSources")?.toString()?.equals("true", ignoreCase = true)
    val headlessMode = findProperty("modrinthHeadless")?.toString()?.equals("true", ignoreCase = true) == true

    if (headlessMode) {
        extra.set("modrinthReleaseType", cliReleaseType ?: "release")
        extra.set("modrinthChangelog", cliChangelog ?: "")
        extra.set("modrinthSkippedJars", emptyList<String>())
        extra.set("modrinthAttachSources", cliAttachSources ?: true)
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
        panel.add(javax.swing.JLabel("Ready to upload JARs to Modrinth project '$modrinthProjectId'"))
        panel.add(javax.swing.JLabel("Release Type: $releaseType  |  Version: $modVersion"))
        panel.add(javax.swing.Box.createRigidArea(java.awt.Dimension(0, 8)))

        val checkBoxes = linkedMapOf<String, javax.swing.JCheckBox>()
        val cbListPanel = javax.swing.JPanel()
        cbListPanel.layout = javax.swing.BoxLayout(cbListPanel, javax.swing.BoxLayout.Y_AXIS)

        val versionProjects = subprojects.filter { it.name.contains("-") }.sortedBy { it.name }
        versionProjects.forEach { sub ->
            val parts = sub.name.split("-", limit = 2)
            val mcVer = parts[0]
            val loader = parts[1]
            val loaderCap = loader.replaceFirstChar { it.uppercaseChar() }
            val cb = javax.swing.JCheckBox("$modDisplayName $modVersion $loaderCap $mcVer  (${sub.name})")
            cb.isSelected = true
            checkBoxes[sub.name] = cb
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
            "Attach sources JAR (-sources.jar for Modrinth Maven IDE browsing)",
            cliAttachSources ?: true
        )
        panel.add(attachSourcesCb)

        panel.add(javax.swing.Box.createRigidArea(java.awt.Dimension(0, 8)))
        panel.add(javax.swing.JLabel("Modrinth Environment Setting:"))
        val envOptions = arrayOf(
            "Don't change / Keep current",
            "Client-side only",
            "Client and server (optional on both, works best when installed on both sides)",
            "Client and server (optional on server)",
            "Client and server (required on both)",
            "Client and server (optional on client)",
            "Server-side only"
        )
        val envBox = javax.swing.JComboBox(envOptions)
        envBox.selectedItem = if (envOptions.contains(defaultEnv)) defaultEnv else envOptions[0]
        val updateEnvCb = javax.swing.JCheckBox("Update Modrinth project environment to selected option", false)
        panel.add(updateEnvCb)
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

        if (updateEnvCb.isSelected && envBox.selectedItem != "Don't change / Keep current") {
            val selectedEnv = envBox.selectedItem?.toString() ?: ""
            val (clientSide, serverSide) = when (selectedEnv) {
                "Client-side only" -> "required" to "unsupported"
                "Client and server (optional on server)" -> "required" to "optional"
                "Client and server (optional on both, works best when installed on both sides)" -> "optional" to "optional"
                "Client and server (required on both)" -> "required" to "required"
                "Client and server (optional on client)" -> "optional" to "required"
                "Server-side only" -> "unsupported" to "required"
                else -> null to null
            }
            if (clientSide != null && serverSide != null) {
                try {
                    val client = java.net.http.HttpClient.newHttpClient()
                    val req = java.net.http.HttpRequest.newBuilder()
                        .uri(java.net.URI.create("https://api.modrinth.com/v2/project/$modrinthProjectId"))
                        .header("Authorization", tokenVal)
                        .header("Content-Type", "application/json")
                        .method("PATCH", java.net.http.HttpRequest.BodyPublishers.ofString("""{"client_side":"$clientSide","server_side":"$serverSide"}"""))
                        .build()
                    val resp = client.send(req, java.net.http.HttpResponse.BodyHandlers.ofString())
                    if (resp.statusCode() in 200..299) {
                        println("[Modrinth] Updated project environment to '$selectedEnv'.")
                    } else {
                        println("[Modrinth] Environment update response (${resp.statusCode()}): ${resp.body()}")
                    }
                } catch (e: Exception) {
                    println("[Modrinth] Failed to update project environment: ${e.message}")
                }
            }
        }

        extra.set("modrinthReleaseType", releaseType)
        extra.set("modrinthChangelog", changelogInput)
        extra.set("modrinthSkippedJars", checkBoxes.filter { !it.value.isSelected }.map { it.key })
        extra.set("modrinthAttachSources", attachSourcesCb.isSelected)
    }
} else {
    extra.set("modrinthToken", "")
    extra.set("modrinthReleaseType", "release")
    extra.set("modrinthChangelog", "")
    extra.set("modrinthSkippedJars", emptyList<String>())
    extra.set("modrinthAttachSources", false)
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
        val sourcesTaskName = if (tasks.findByName("remapSourcesJar") != null) "remapSourcesJar" else "sourcesJar"

        val skippedJars = rootProject.extra["modrinthSkippedJars"] as? List<*> ?: emptyList<Any>()
        tasks.withType<TaskModrinthUpload>().configureEach {
            onlyIf { !skippedJars.contains(project.name) }
        }

        extensions.configure<ModrinthExtension>("modrinth") {
            token.set(rootProject.extra["modrinthToken"].toString())
            projectId.set(modrinthProjectId)
            versionName.set("$modDisplayName $modVersion ($rangeLabel $loaderCap)")
            versionNumber.set("$modVersion+$rangeLabel-$loaderStr")
            versionType.set(rootProject.extra["modrinthReleaseType"].toString())
            changelog.set(rootProject.extra["modrinthChangelog"].toString())
            uploadFile.set(tasks.named(jarTaskName))
            if (attachSources && tasks.findByName(sourcesTaskName) != null) {
                additionalFiles.add(tasks.named(sourcesTaskName))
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

gradle.projectsEvaluated {
    val uploadProjects = subprojects
        .filter { it.tasks.findByName("modrinth") != null }
        .sortedBy { it.name }
    for (i in 0 until uploadProjects.size - 1) {
        uploadProjects[i + 1].tasks.named("modrinth").configure {
            mustRunAfter(uploadProjects[i].tasks.named("modrinth"))
        }
    }
}
