// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import java.util.Properties

val mavenCentralBundle = configurations.dependencyScope("mavenCentralBundle")

val mavenCentralBundleFiles = configurations.resolvable("mavenCentralBundleFiles") {
    extendsFrom(mavenCentralBundle.get())
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named("maven-central-staging"))
    }
}

val releaseVersion = resolveMiuixVersion()
val localPropertiesProvider = providers.fileContents(layout.projectDirectory.file("local.properties")).asText.map { text ->
    Properties().apply { load(text.reader()) }
}

fun centralCredential(key: String): Provider<String> = providers.environmentVariable(key).orElse(
    localPropertiesProvider.map { props -> props.getProperty(key) ?: "" },
).map { it.trim() }

val packageMavenCentralBundle = tasks.register<Zip>("packageMavenCentralBundle") {
    group = "publishing"
    description = "Package all staged Maven Central module publications into a single bundle ZIP"
    from(mavenCentralBundleFiles)
    duplicatesStrategy = DuplicatesStrategy.FAIL
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    destinationDirectory.set(layout.buildDirectory.dir("publishing"))
    archiveFileName.set("${project.name}-$releaseVersion.zip")
}

tasks.register<CentralPublisherUploadTask>("publishToMavenCentralUsingCentralApi") {
    group = "publishing"
    description = "Upload the aggregated Maven Central bundle via the Central Publisher API"
    outputs.upToDateWhen { false }
    bundleFile.set(packageMavenCentralBundle.flatMap { it.archiveFile })
    bundleFileName.set(packageMavenCentralBundle.flatMap { it.archiveFileName })
    centralTokenId.set(centralCredential("CENTRAL_TOKEN_ID"))
    centralTokenSecret.set(centralCredential("CENTRAL_TOKEN_SECRET"))
}
