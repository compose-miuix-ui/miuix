// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import java.io.FileInputStream
import java.util.Properties

plugins {
    `maven-publish`
    signing
}

group = BuildConfig.LIBRARY_ID
version = resolveMiuixVersion()

val publicationExt = extensions.create<MiuixPublicationExtension>("miuixPublication")

val javadocJar = tasks.register<Jar>("javadocJar") {
    description = "javadocJar"
    archiveClassifier.set("javadoc")
}

val projectUrl = "https://github.com/compose-miuix-ui/miuix"
val githubPackagesUrl = "https://maven.pkg.github.com/compose-miuix-ui/miuix"
val sonatypePackageUrl = layout.buildDirectory.dir("publishing/mavenCentral")
val localPackageUrl = layout.buildDirectory.dir("repository/local")

val localPropertiesFile: File = project.rootProject.file("local.properties")
val localProperties = Properties()
if (localPropertiesFile.exists()) {
    FileInputStream(localPropertiesFile).use { localProperties.load(it) }
}

publishing {
    repositories {
        maven {
            name = "local"
            url = uri(localPackageUrl)
        }
        maven {
            name = "sonatype"
            url = uri(sonatypePackageUrl)
        }
        maven {
            name = "github"
            url = uri(githubPackagesUrl)
            credentials {
                username = System.getenv("GITHUB_ACTOR") ?: localProperties.getProperty("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN") ?: localProperties.getProperty("GITHUB_TOKEN")
            }
        }
    }
    publications.withType<MavenPublication> {
        artifact(javadocJar)
        pom {
            name.set(project.name)
            description.set(publicationExt.description)
            url.set(projectUrl)
            licenses {
                license {
                    name.set("The Apache Software License, Version 2.0")
                    url.set("$projectUrl/blob/main/LICENSE")
                }
            }
            issueManagement {
                system.set("Github")
                url.set("$projectUrl/issues")
            }
            scm {
                connection.set("$projectUrl.git")
                url.set(projectUrl)
            }
            developers {
                developer {
                    id.set("compose-miuix-ui")
                    name.set("compose-miuix-ui")
                    url.set("https://github.com/compose-miuix-ui")
                }
            }
        }
    }
}

val cleanSonatypeRepository = tasks.register<Delete>("cleanSonatypeRepository") {
    description = "Clean staged Maven Central artifacts before re-staging"
    delete(sonatypePackageUrl)
}

tasks.withType<PublishToMavenRepository>().configureEach {
    if (name.endsWith("ToSonatypeRepository")) {
        dependsOn(cleanSonatypeRepository)
    }
}

configurations.consumable("mavenCentralStaging") {
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named("maven-central-staging"))
    }
    outgoing.artifact(sonatypePackageUrl) {
        builtBy(tasks.named("publishAllPublicationsToSonatypeRepository"))
    }
}

val signingKey = System.getenv("GPG_SIGNING_KEY") ?: localProperties.getProperty("GPG_SIGNING_KEY")
val signingPassword = System.getenv("GPG_PASSPHRASE") ?: localProperties.getProperty("GPG_PASSPHRASE")
if (!signingKey.isNullOrBlank()) {
    signing {
        useInMemoryPgpKeys(signingKey, signingPassword)
        sign(publishing.publications)
    }
    tasks.withType<PublishToMavenRepository>().configureEach {
        dependsOn(tasks.withType<Sign>())
    }
}
