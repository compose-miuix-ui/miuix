// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.util.Base64

/**
 * Uploads a pre-packaged Maven Central bundle ZIP to the Central Publisher API.
 *
 * Token inputs are marked `@Internal` to keep secrets out of build cache fingerprints.
 */
abstract class CentralPublisherUploadTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val bundleFile: RegularFileProperty

    @get:Input
    abstract val bundleFileName: Property<String>

    @get:Internal
    abstract val centralTokenId: Property<String>

    @get:Internal
    abstract val centralTokenSecret: Property<String>

    @TaskAction
    @Suppress("NewApi")
    fun publish() {
        val zipPath = bundleFile.get().asFile.toPath()
        if (!Files.isRegularFile(zipPath)) {
            throw GradleException("Maven Central bundle ZIP does not exist: $zipPath")
        }

        val tokenId = centralTokenId.orNull
        val tokenSecret = centralTokenSecret.orNull
        if (tokenId.isNullOrBlank() || tokenSecret.isNullOrBlank()) {
            throw GradleException("Central publisher token is not configured")
        }

        val zipSize = Files.size(zipPath)
        val bundleName = bundleFileName.get()
        logger.lifecycle("Uploading archive to Maven Central: $zipPath (size=$zipSize bytes)")

        val auth = Base64.getEncoder().encodeToString("$tokenId:$tokenSecret".toByteArray(Charsets.UTF_8))
        val url = URI("https://central.sonatype.com/api/v1/publisher/upload?publishingType=AUTOMATIC").toURL()
        val connection = url.openConnection() as HttpURLConnection
        val boundary = "------------------------" + System.currentTimeMillis().toString(16)
        val headerBytes = buildString {
            append("--").append(boundary).append("\r\n")
            append("Content-Disposition: form-data; name=\"bundle\"; filename=\"").append(bundleName).append("\"\r\n")
            append("Content-Type: application/zip\r\n\r\n")
        }.toByteArray(Charsets.UTF_8)
        val footerBytes = "\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8)
        val contentLength = headerBytes.size.toLong() + zipSize + footerBytes.size.toLong()

        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.setFixedLengthStreamingMode(contentLength)
        connection.setRequestProperty("Authorization", "Bearer $auth")
        connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        connection.setRequestProperty("Accept", "text/plain")
        try {
            zipPath.toFile().inputStream().use { input ->
                connection.outputStream.use { output ->
                    output.write(headerBytes)
                    input.copyTo(output)
                    output.write(footerBytes)
                    output.flush()
                }
            }
        } catch (e: IOException) {
            val responseCodeDuringError = runCatching { connection.responseCode }.getOrElse { -1 }
            val errorBody = runCatching {
                (connection.errorStream ?: connection.inputStream)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            val message = buildString {
                append("Central publisher API upload failed during streaming: ").append(e.message)
                append(" (HTTP ").append(responseCodeDuringError).append(")")
                if (!errorBody.isNullOrBlank()) {
                    append(": ").append(errorBody)
                }
            }
            throw GradleException(message, e)
        }
        val responseCode = connection.responseCode
        if (responseCode !in 200..299) {
            val errorStream = connection.errorStream ?: connection.inputStream
            val message = errorStream.bufferedReader().use { it.readText() }
            throw GradleException("Central publisher API request failed: $responseCode $message")
        }
        val deploymentId = runCatching {
            connection.inputStream?.bufferedReader()?.use { it.readText().trim() }
        }.getOrNull()
        if (!deploymentId.isNullOrBlank()) {
            logger.lifecycle("Uploaded Maven Central bundle successfully (deploymentId=$deploymentId)")
        }
    }
}
