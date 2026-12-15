import net.ltgt.gradle.errorprone.errorprone

plugins {
    id("net.fabricmc.fabric-loom-remap") version "1.17-SNAPSHOT"
    id("me.modmuss50.mod-publish-plugin") version "2.2.0"
    id("net.ltgt.errorprone") version "5.1.1"
    id("com.diffplug.spotless") version "8.11.0"
    checkstyle
}

fun prop(name: String) = property(name) as String

version = "${prop("mod_version")}+${prop("minecraft_version")}"
group = prop("maven_group")
base.archivesName = prop("mod_id")

configurations.configureEach {
    exclude(group = "org.lwjgl.lwjgl")
}

repositories {
    maven("https://repo.polyfrost.org/releases") {
        content { includeGroup("org.polyfrost.oneconfig") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${prop("minecraft_version")}")
    // 1.20.4 Fabric port: Mojang mappings instead of 1.8.9 Ploceus/Feather (see PORTING.md)
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${prop("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.97.0+1.20.4")
    // Sinytra Connector is a runtime dependency only (declared in fabric.mod.json);
    // this wrapper references none of its classes, so no compile dependency is needed.
    // Log4j ships with Minecraft itself, so no explicit log4j-api dependency is needed.
    errorprone("com.google.errorprone:error_prone_core:2.51.0")
}

val stubs = file("src/stub").listFiles()!!.map { dir ->
    tasks.register<Zip>("${dir.name}Stub") {
        archiveFileName = "${dir.name}-stub.jar"
        destinationDirectory = layout.buildDirectory.dir("stub")
        from(dir)
    }
}

loom {
    mods {
        register("forgecompat") { sourceSet(sourceSets.main.get()) }
    }
    runConfigs.all {
        preferGradleTask = true
        runDirectory = file("run")
    }
    runConfigs.named("client") {
        programArgs("--uuid", "00000000000000000000000000000000")
        vmArg("-Dfabric.addMods=" + stubs.joinToString(File.pathSeparator) { it.get().archiveFile.get().asFile.path })
    }
}

// 1.20.4 runs on Java 17
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.apply {
            release = 17
            encoding = "UTF-8"

            // Error Prone needs a JDK 21+ javac; this project compiles with a Java 17 toolchain
        }
        val sourceSetName = sourceSets.find { it.compileJavaTaskName == name }!!.name
        finalizedBy("spotlessJavaCheck", "checkstyle${sourceSetName.capitalize()}")
    }

    named("runClient") { dependsOn(stubs) }

    processResources {
        val props = mapOf("version" to project.version, "loader_version" to prop("loader_version"))
        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }
        from(stubs) { into("META-INF/jars") }
    }
}

spotless {
    java {
        importOrder("", "javax|java", "\\#")
        removeUnusedImports()
    }
}

publishMods {
    val modrinthToken = providers.gradleProperty("publish.modrinth.token")
        .orElse(providers.gradleProperty("modrinth.token"))

    file = tasks.remapJar.flatMap { it.archiveFile }
    displayName = project.version.toString()
    version = "v${project.version}"
    changelog = rootProject.file("CHANGELOG.md").takeIf { it.exists() }?.readText() ?: "No changelog provided."
    type = if ("beta" in project.version.toString()) BETA else STABLE
    modLoaders.add("fabric")
    dryRun = !modrinthToken.isPresent

    modrinth {
        projectId = "NKspqYSQ"
        accessToken = modrinthToken
        minecraftVersions.add("1.20.4")
        environment = CLIENT_ONLY
        requires("fabric-api")
    }
}
