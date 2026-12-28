import com.gtnewhorizons.gtnhgradle.GTNHGradlePlugin
import com.gtnewhorizons.retrofuturagradle.MinecraftExtension
import com.gtnewhorizons.retrofuturagradle.mcp.ReobfuscatedJar
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import net.darkhax.curseforgegradle.CurseForgeGradlePlugin
import net.darkhax.curseforgegradle.TaskPublishCurseForge
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.tasks.Jar

// Forge compares a hash starting with a letter below every release. Keep the artifact version
// intact and give Forge the last release plus the build identifier for snapshots.
val buildVersion = extensions.extraProperties["modVersion"].toString()
val forgeVersion = if (buildVersion.matches(Regex("""[0-9a-fA-F]{7,}-snapshot.*"""))) {
    val release = providers.exec {
        commandLine("git", "describe", "--tags", "--abbrev=0", "--match", "[0-9]*.[0-9]*.[0-9]*")
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim().ifEmpty { "1.0.4" }
    "$release+$buildVersion"
} else {
    buildVersion
}
extensions.getByType<MinecraftExtension>().injectedTags.put("FML_VERSION", forgeVersion)

val angelicMavenName = "Angelic Maven"
val angelicMavenUrl = uri("https://maven.angelic.industries/releases")
val curseForgeLimitedMessage =
    "For enhanced file-related functionality, download AngelLib from a different source than CurseForge"

fun RepositoryHandler.keepAngelicMavenFirst() {
    fun currentAngelicRepo(): MavenArtifactRepository? = withType(MavenArtifactRepository::class.java)
        .firstOrNull { it.url == angelicMavenUrl || it.name == angelicMavenName }

    fun promoteAngelicRepo() {
        val angelicRepo = currentAngelicRepo() ?: maven {
            name = angelicMavenName
            url = angelicMavenUrl
        }
        if (firstOrNull() !== angelicRepo) {
            remove(angelicRepo)
            addFirst(angelicRepo)
        }
    }

    promoteAngelicRepo()
    whenObjectAdded {
        promoteAngelicRepo()
    }
}

gradle.allprojects {
    repositories.keepAngelicMavenFirst()
    buildscript.repositories.keepAngelicMavenFirst()
}

extensions.configure<PublishingExtension> {
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("AngelLib")
            description.set("A shared code library and tweak/fix mod from Angelic Industries.")
            url.set("https://github.com/AngelicIndustries/AngelLib")
            organization {
                name.set("Angelic Industries")
                url.set("https://angelic.industries/")
            }
            scm {
                url.set("https://github.com/AngelicIndustries/AngelLib")
                connection.set("scm:git:https://github.com/AngelicIndustries/AngelLib.git")
                developerConnection.set("scm:git:ssh://git@github.com/AngelicIndustries/AngelLib.git")
            }
            licenses {
                license {
                    name.set("GNU Lesser General Public License, version 3")
                    url.set("https://www.gnu.org/licenses/lgpl-3.0.html")
                    distribution.set("repo")
                }
            }
        }
    }
}

val configuredCurseForgeProjectId = providers.gradleProperty("curseForgeProjectId")
    .orNull
    ?.trim()
    .orEmpty()
val configuredCurseForgeRelations = providers.gradleProperty("curseForgeRelations")
    .orNull
    ?.trim()
    .orEmpty()
val configuredMinecraftVersion = providers.gradleProperty("minecraftVersion")
    .orNull
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
    ?: "1.7.10"
val configuredUsesMixins = providers.gradleProperty("usesMixins")
    .orNull
    ?.trim()
    ?.equals("true", ignoreCase = true) == true

extensions.findByType<GTNHGradlePlugin.GTNHExtension>()
    ?.configuration
    ?.curseForgeProjectId = ""

val sourceSets = extensions.getByType<SourceSetContainer>()
val mainSourceSet = sourceSets.named("main").get()
val curseForgeReplacementSourceSet = sourceSets.create("curseforgeReplacement") {
    java.srcDir("src/curseforge/java")
    resources.setSrcDirs(emptyList<String>())
    compileClasspath = mainSourceSet.compileClasspath + mainSourceSet.output
    runtimeClasspath = output + compileClasspath
}

tasks.named<JavaCompile>(curseForgeReplacementSourceSet.compileJavaTaskName).configure {
    sourceCompatibility = tasks.named<JavaCompile>("compileJava").get().sourceCompatibility
    targetCompatibility = tasks.named<JavaCompile>("compileJava").get().targetCompatibility
    options.encoding = "UTF-8"
    options.annotationProcessorPath = configurations.named("annotationProcessor").get()
}

// gtnhgradle 2.0.36 and newer expand mcmod.info in processMcmodInfo, older versions in processResources
val mcmodInfoTask = tasks.named(if ("processMcmodInfo" in tasks.names) "processMcmodInfo" else "processResources")
val curseForgeMcmodInfoFile = layout.buildDirectory.file("generated/curseforgeResources/mcmod.info")
val generateCurseForgeMcmodInfo = tasks.register("generateCurseForgeMcmodInfo") {
    val processedMcmodInfo = layout.buildDirectory.file(
        if (mcmodInfoTask.name == "processMcmodInfo") "generated/resources/mcmodInfo/mcmod.info" else "resources/main/mcmod.info",
    )

    notCompatibleWithConfigurationCache("Uses script-local JSON mutation for a generated CurseForge-only mcmod.info.")
    dependsOn(mcmodInfoTask)
    inputs.file(processedMcmodInfo)
    outputs.file(curseForgeMcmodInfoFile)

    doLast {
        val inputFile = processedMcmodInfo.get().asFile
        val parsed = JsonSlurper().parse(inputFile) as MutableMap<*, *>
        val modList = parsed["modList"] as? List<*> ?: emptyList<Any>()

        for (modEntry in modList) {
            @Suppress("UNCHECKED_CAST")
            val mod = modEntry as? MutableMap<String, Any?> ?: continue
            val currentDescription = mod["description"]?.toString().orEmpty()
            mod["description"] = if (currentDescription.contains(curseForgeLimitedMessage)) {
                currentDescription
            } else if (currentDescription.isBlank()) {
                curseForgeLimitedMessage
            } else {
                "$currentDescription\n\n$curseForgeLimitedMessage"
            }
        }

        val outputFile = curseForgeMcmodInfoFile.get().asFile
        outputFile.parentFile.mkdirs()
        outputFile.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(parsed)) + "\n")
    }
}

val curseForgeJar = tasks.register<Jar>("curseForgeJar") {
    group = "build"
    description = "Assembles a CurseForge-specific dev jar with the AWT-only FileUtil replacement."

    val normalJar = tasks.named<Jar>("jar")

    dependsOn(normalJar, tasks.named(curseForgeReplacementSourceSet.classesTaskName), generateCurseForgeMcmodInfo)
    archiveClassifier.set("curseforge-dev")
    manifest {
        attributes(
            "FMLCorePluginContainsFMLMod" to "true",
            "FMLCorePlugin" to "industries.angelic.angellib.core.EarlyMixinLoader",
            "TweakClass" to "org.spongepowered.asm.launch.MixinTweaker",
            "MixinConfigs" to "mixins.angellib.json",
            "ForceLoadAsMod" to "true",
        )
    }

    from(normalJar.map { zipTree(it.archiveFile.get().asFile) }) {
        exclude(
            "META-INF/MANIFEST.MF",
            "mcmod.info",
            "industries/angelic/angellib/util/FileUtil.class",
            "industries/angelic/angellib/util/FileUtil\$*.class",
        )
    }
    from(curseForgeReplacementSourceSet.output.classesDirs) {
        include(
            "industries/angelic/angellib/util/FileUtil.class",
            "industries/angelic/angellib/util/FileUtil\$*.class",
        )
    }
    from(curseForgeMcmodInfoFile) {
    }
}

val reobfCurseForgeJar = tasks.named<ReobfuscatedJar>("reobfCurseForgeJar") {
    archiveClassifier.set("curseforge")
    getExtraSrgFiles().from(layout.buildDirectory.file("tmp/mixins/mixins.srg"))
}

tasks.named("assemble").configure {
    dependsOn(reobfCurseForgeJar)
}

if (configuredCurseForgeProjectId.isNotEmpty()) {
    plugins.apply(CurseForgeGradlePlugin::class.java)

    val changelogFile = file(System.getenv("CHANGELOG_FILE") ?: "CHANGELOG.md")
    val modVersionProvider = providers.provider {
        val extras = extensions.extraProperties
        if (extras.has("modVersion")) {
            extras.get("modVersion").toString()
        } else {
            version.toString()
        }
    }

    val publishCurseforge = tasks.register<TaskPublishCurseForge>("publishCurseforge") {
        group = "publishing"
        description = "Publishes the CurseForge-specific AngelLib jar to CurseForge."
        dependsOn(reobfCurseForgeJar)

        apiToken = providers.environmentVariable("CURSEFORGE_TOKEN")
        disableVersionDetection()
        val artifact = upload(configuredCurseForgeProjectId, reobfCurseForgeJar.flatMap { it.archiveFile })
        if (changelogFile.exists()) {
            artifact.changelogType = "markdown"
            artifact.changelog = changelogFile
        }
        artifact.releaseType = modVersionProvider.map { if (it.endsWith("-pre")) "beta" else "release" }
        artifact.addGameVersion(configuredMinecraftVersion, "Forge")
        artifact.addModLoader("Forge")
        artifact.addEnvironment("Client", "Server")

        configuredCurseForgeRelations.split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .forEach { relation ->
                val parts = relation.split(":", limit = 2)
                if (parts.size == 2) {
                    artifact.addRelation(parts[1], parts[0])
                }
            }
        if (configuredUsesMixins) {
            artifact.addRelation("unimixins", "requiredDependency")
        }
    }

    if (providers.environmentVariable("CURSEFORGE_TOKEN").orNull != null) {
        tasks.named("publish").configure {
            dependsOn(publishCurseforge)
        }
    }
}

tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>().configureEach {
    exclude("META-INF/services/javax.imageio.spi.*")
}

tasks.withType<JavaExec>().configureEach {
    if (name.startsWith("runServer")) {
        // WawelAuth GUI stack is client-only. Strip these from dedicated-server
        // runtime right before launch (GTNH setup appends classpath later).
        doFirst("wawelauthStripClientOnlyMods") {
            classpath = classpath.filter { file ->
                val n = file.name
                !n.contains("ModularUI2", ignoreCase = true) && !n.contains("Baubles-Expanded", ignoreCase = true) && !n.contains("angelica", ignoreCase = true)
            }
        }
    }
}
