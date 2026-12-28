import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.5.0"
    id("net.fabricmc.fabric-loom") version "1.20-SNAPSHOT"
    id("me.modmuss50.mod-publish-plugin") version "2.2.1"
    id("maven-publish")
}

version = providers.exec {
    commandLine("git", "describe", "--tags", "--always", "--dirty")
    isIgnoreExitValue = true
}.standardOutput.asText.get().trim().ifEmpty { "unknown" } + "+${project.property("minecraft_version")}"

group = project.property("maven_group") as String

base {
    archivesName.set(project.property("archives_base_name") as String)
}

val targetJavaVersion = 25
java {
    toolchain.languageVersion = JavaLanguageVersion.of(targetJavaVersion)
    withSourcesJar()
}

loom {
    splitEnvironmentSourceSets()

    mods {
        register("dragons-revamped") {
            sourceSet("main")
            sourceSet("client")
        }
    }

    runs {
        named("client") {
            programArgs(listOf("--username", "rolyPolyVole"))
        }
    }
}

repositories {
}

dependencies {
    minecraft("com.mojang:minecraft:${project.property("minecraft_version")}")

    implementation("net.fabricmc:fabric-loader:${project.property("loader_version")}")
    implementation("net.fabricmc:fabric-language-kotlin:${project.property("kotlin_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${project.property("fabric_version")}")
    include(implementation("net.kyori:adventure-platform-fabric:${project.property("adventure_version")}")!!)

    testImplementation("net.fabricmc:fabric-loader-junit:${project.property("loader_version")}")
}

tasks.test {
    useJUnitPlatform()
}

tasks.processResources {
    val properties = mapOf(
        "version" to project.version,
        "minecraft_version" to project.property("minecraft_version"),
        "loader_version" to project.property("loader_version"),
        "kotlin_loader_version" to project.property("kotlin_loader_version")
    )

    inputs.properties(properties)
    filteringCharset = "UTF-8"

    filesMatching("fabric.mod.json") {
        expand(properties)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(targetJavaVersion)
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions.jvmTarget.set(JvmTarget.fromTarget(targetJavaVersion.toString()))
}

tasks.jar {
    from("LICENSE.txt") {
        rename { "${it}_${project.base.archivesName.get()}" }
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = project.property("archives_base_name") as String
            from(components["java"])
        }
    }

    repositories {
    }
}

val supportedMinecraftVersions = listOf("26.4", "26.4.1")

publishMods {
    file.set(tasks.jar.flatMap { it.archiveFile })
    changelog.set(providers.gradleProperty("changelog"))
    type.set(STABLE)
    modLoaders.add("fabric")
    dryRun.set(!providers.gradleProperty("modrinth_token").isPresent || !providers.gradleProperty("curseforge_token").isPresent)

    modrinth {
        projectId.set("DA7j60om")
        accessToken.set(providers.gradleProperty("modrinth_token"))
        displayName.set("Dragons Revamped ${project.version.toString().substringBefore("+")}")
        projectDescription.set(providers.fileContents(layout.projectDirectory.file("README.md")).asText)
        minecraftVersions.addAll(supportedMinecraftVersions)
        requires("fabric-api")
        requires("fabric-language-kotlin")
    }

    curseforge {
        projectId.set("1483908")
        accessToken.set(providers.gradleProperty("curseforge_token"))
        displayName.set(file.map { it.asFile.name })
        minecraftVersions.addAll(supportedMinecraftVersions)
        client.set(true)
        server.set(true)
        requires("fabric-api", "fabric-language-kotlin")
    }
}
