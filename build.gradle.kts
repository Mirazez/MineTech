import net.minecrell.pluginyml.bukkit.BukkitPluginDescription
import net.minecrell.pluginyml.paper.PaperPluginDescription
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

plugins {
    kotlin("jvm")                     version "2.4.10"
    id("com.gradleup.shadow")         version "9.6.1"
    id("co.uzzu.dotenv.gradle")       version "4.0.0"

    id("de.eldoria.plugin-yml.paper") version "0.9.0"

    id("maven-publish")
}

val minecraft   = "1.21.4"
val craftengine = "26.10"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.momirealms.net/releases/")
    mavenLocal()
}

dependencies {
    compileOnly("dev.folia:folia-api:$minecraft-R0.1-SNAPSHOT")

    compileOnly("net.momirealms:craft-engine-core:$craftengine")
    compileOnly("net.momirealms:craft-engine-bukkit:$craftengine")
    compileOnly("net.momirealms:craft-engine-bukkit-proxy:${craftengine}")

    paperLibrary("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
}

paper {
    authors = listOf("mirashz (mozarez)")
    website = "https://discord.gg/NRKHFvtEZ3"

    load    = BukkitPluginDescription.PluginLoadOrder.STARTUP
    main    = "me.mozarez.aurora.minetech.MineTech"
    loader  = "me.mozarez.aurora.minetech.MineTechLoader"

    apiVersion            = minecraft
    generateLibrariesJson = true
    foliaSupported        = true

    serverDependencies {
        register("CraftEngine") {
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
            joinClasspath = true
        }

    }
}

kotlin {
    jvmToolchain(21)
}

version = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yy.L.d"))

tasks.register("cleanServerFull") {
    val serverFolder = "${env.server_folder.value}/plugins"
    val files = ArrayList<File>()
    File(serverFolder).listFiles { it.nameWithoutExtension.startsWith(project.name, true) }?.let { files += it }
    File("$serverFolder/craftEngine/resources").listFiles() { it.nameWithoutExtension.startsWith(project.name, true) }?.let { files += it }

    for (file in files) file.deleteRecursively()
}

tasks.register<Copy>("copyToServer") {
    val pluginFolder = "${env.server_folder.value}/plugins"

    from(tasks.named("shadowJar"))
    into(pluginFolder)
}

tasks {
    test {
        useJUnitPlatform()
    }
    generatePaperPluginDescription {
        repos.set(repos.get().filterValues { !it.startsWith("file:") })
        useDefaultCentralProxy()
    }
    shadowJar {
        archiveClassifier.set("")
        destinationDirectory.set(file("$rootDir/dist"))
        minimize()
    }
    build {
        dependsOn(shadowJar)
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["shadow"])
        }
    }
}
