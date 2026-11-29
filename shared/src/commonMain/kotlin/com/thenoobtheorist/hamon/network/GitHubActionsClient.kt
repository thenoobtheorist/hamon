/*
 * Hamon - GitHub Actions CI/CD workflow monitor and artifact downloader
 * Copyright (C) 2026 thenoobtheorist
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.thenoobtheorist.hamon.network

import com.thenoobtheorist.hamon.error.HamonError
import com.thenoobtheorist.hamon.model.ArtifactsResponse
import com.thenoobtheorist.hamon.model.DownloadProgress
import com.thenoobtheorist.hamon.model.GitHubUser
import com.thenoobtheorist.hamon.model.JobsResponse
import com.thenoobtheorist.hamon.model.WorkflowArtifact
import com.thenoobtheorist.hamon.model.WorkflowJob
import com.thenoobtheorist.hamon.model.WorkflowRun
import com.thenoobtheorist.hamon.model.WorkflowRunsResponse
import com.thenoobtheorist.hamon.platform.PlatformFileSaver
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.serialization.SerializationException

class GitHubActionsClient(
    private val httpClient: HttpClient = createGitHubHttpClient(),
    private val tokenProvider: () -> String,
) {
    private val _rateLimitRemaining = MutableStateFlow<Int?>(null)
    val rateLimitRemaining: StateFlow<Int?> = _rateLimitRemaining.asStateFlow()

    suspend fun testConnection(tokenOverride: String? = null): Result<GitHubUser> {
        val token = (tokenOverride ?: tokenProvider()).trim()
        if (token.isEmpty()) {
            return Result.failure(HamonError.InvalidToken("Enter a GitHub Personal Access Token first."))
        }
        return executeCatching(repoSlug = null) {
            val response = httpClient.get("$BASE_URL/user") {
                bearerAuth(token)
            }
            inspectHeaders(response)
            if (!response.status.isSuccess()) {
                throw mapHttpError(response, repoSlug = null)
            }
            response.body<GitHubUser>()
        }
    }

    suspend fun fetchWorkflowRuns(
        owner: String,
        repo: String,
        perPage: Int = 20,
    ): Result<List<WorkflowRun>> {
        val repoSlug = "$owner/$repo"
        return executeCatching(repoSlug) {
            val response = httpClient.get("$BASE_URL/repos/$owner/$repo/actions/runs") {
                applyAuthIfPresent()
                parameter("per_page", perPage)
            }
            inspectHeaders(response)
            if (!response.status.isSuccess()) {
                throw mapHttpError(response, repoSlug)
            }
            response.body<WorkflowRunsResponse>().workflowRuns
        }
    }

    suspend fun fetchRunJobs(
        owner: String,
        repo: String,
        runId: Long,
    ): Result<List<WorkflowJob>> {
        val repoSlug = "$owner/$repo"
        return executeCatching(repoSlug) {
            val response = httpClient.get("$BASE_URL/repos/$owner/$repo/actions/runs/$runId/jobs") {
                applyAuthIfPresent()
                parameter("per_page", 50)
            }
            inspectHeaders(response)
            if (!response.status.isSuccess()) {
                throw mapHttpError(response, repoSlug)
            }
            response.body<JobsResponse>().jobs
        }
    }

    suspend fun fetchRunArtifacts(
        owner: String,
        repo: String,
        runId: Long,
    ): Result<List<WorkflowArtifact>> {
        val repoSlug = "$owner/$repo"
        return executeCatching(repoSlug) {
            val response = httpClient.get("$BASE_URL/repos/$owner/$repo/actions/runs/$runId/artifacts") {
                applyAuthIfPresent()
                parameter("per_page", 50)
            }
            inspectHeaders(response)
            if (!response.status.isSuccess()) {
                throw mapHttpError(response, repoSlug)
            }
            response.body<ArtifactsResponse>().artifacts
        }
    }

    suspend fun rerunWorkflow(
        owner: String,
        repo: String,
        runId: Long,
    ): Result<Unit> {
        val repoSlug = "$owner/$repo"
        return executeCatching(repoSlug) {
            val response = httpClient.post("$BASE_URL/repos/$owner/$repo/actions/runs/$runId/rerun") {
                requireAuth()
            }
            inspectHeaders(response)
            if (!response.status.isSuccess()) {
                throw mapHttpError(response, repoSlug, action = "re-run")
            }
        }
    }

    suspend fun cancelWorkflow(
        owner: String,
        repo: String,
        runId: Long,
    ): Result<Unit> {
        val repoSlug = "$owner/$repo"
        return executeCatching(repoSlug) {
            val response = httpClient.post("$BASE_URL/repos/$owner/$repo/actions/runs/$runId/cancel") {
                requireAuth()
            }
            inspectHeaders(response)
            if (!response.status.isSuccess()) {
                throw mapHttpError(response, repoSlug, action = "cancel")
            }
        }
    }

    fun downloadArtifact(
        owner: String,
        repo: String,
        artifact: WorkflowArtifact,
    ): Flow<DownloadProgress> = channelFlow {
        if (artifact.expired) {
            send(DownloadProgress.Failed(HamonError.ArtifactExpired(artifact.name)))
            return@channelFlow
        }

        val token = tokenProvider().trim()
        if (token.isEmpty()) {
            send(
                DownloadProgress.Failed(
                    HamonError.InvalidToken("A GitHub PAT with repo/actions scope is required to download artifacts."),
                ),
            )
            return@channelFlow
        }

        val url = "$BASE_URL/repos/$owner/$repo/actions/artifacts/${artifact.id}/zip"
        val fileName = "${artifact.name.replace(Regex("[^A-Za-z0-9._-]"), "_")}-${artifact.id}.zip"

        send(DownloadProgress.Downloading(bytesDownloaded = 0L, totalBytes = artifact.sizeInBytes))

        try {
            val saveResult = httpClient.prepareGet(url) {
                bearerAuth(token)
            }.execute { response ->
                inspectHeaders(response)
                if (!response.status.isSuccess()) {
                    throw when (response.status) {
                        HttpStatusCode.Gone -> HamonError.ArtifactExpired(artifact.name)
                        else -> mapHttpError(response, "$owner/$repo")
                    }
                }

                val totalBytes = response.contentLength() ?: artifact.sizeInBytes
                val channel: ByteReadChannel = response.body()

                PlatformFileSaver.saveToDownloads(fileName) { writeChunk ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var downloaded = 0L
                    var lastEmitted = 0L
                    while (!channel.isClosedForRead) {
                        val read = channel.readAvailable(buffer, 0, buffer.size)
                        if (read <= 0) break
                        writeChunk(buffer, read)
                        downloaded += read
                        if (downloaded - lastEmitted >= 64 * 1024 || downloaded == totalBytes) {
                            lastEmitted = downloaded
                            send(DownloadProgress.Downloading(downloaded, totalBytes))
                        }
                    }
                }
            }

            saveResult.fold(
                onSuccess = { path -> send(DownloadProgress.Completed(path)) },
                onFailure = { err ->
                    val hamonError = err as? HamonError ?: HamonError.ArtifactDownloadFailed(
                        artifactName = artifact.name,
                        message = err.message ?: "Unable to write artifact to Downloads.",
                        cause = err,
                    )
                    send(DownloadProgress.Failed(hamonError))
                },
            )
        } catch (e: HamonError) {
            send(DownloadProgress.Failed(e))
        } catch (e: Exception) {
            send(
                DownloadProgress.Failed(
                    HamonError.ArtifactDownloadFailed(
                        artifactName = artifact.name,
                        message = e.message ?: "Artifact download interrupted.",
                        cause = e,
                    ),
                ),
            )
        }
    }

    private fun HttpRequestBuilder.applyAuthIfPresent() {
        val token = tokenProvider().trim()
        if (token.isNotEmpty()) {
            bearerAuth(token)
        }
    }

    private fun HttpRequestBuilder.requireAuth() {
        val token = tokenProvider().trim()
        if (token.isEmpty()) {
            throw HamonError.InvalidToken("Configure a GitHub PAT in Settings before triggering workflow actions.")
        }
        bearerAuth(token)
    }

    private fun HttpRequestBuilder.bearerAuth(token: String) {
        header(HttpHeaders.Authorization, "Bearer $token")
    }

    private fun inspectHeaders(response: HttpResponse) {
        response.headers["X-RateLimit-Remaining"]?.toIntOrNull()?.let { remaining ->
            _rateLimitRemaining.value = remaining
        }
    }

    private fun mapHttpError(
        response: HttpResponse,
        repoSlug: String?,
        action: String? = null,
    ): HamonError {
        val remaining = response.headers["X-RateLimit-Remaining"]?.toIntOrNull()
        val resetEpoch = response.headers["X-RateLimit-Reset"]?.toLongOrNull()

        return when (response.status) {
            HttpStatusCode.Unauthorized -> HamonError.InvalidToken()
            HttpStatusCode.Forbidden, HttpStatusCode.TooManyRequests -> {
                if (remaining == 0 || response.status == HttpStatusCode.TooManyRequests) {
                    HamonError.RateLimitExceeded(resetEpochSeconds = resetEpoch)
                } else if (action != null) {
                    HamonError.WorkflowActionRejected(
                        action = action,
                        message = "PAT lacks write/actions permission to $action this workflow.",
                    )
                } else {
                    HamonError.InvalidToken("Access forbidden. Verify PAT scopes (repo, workflow).")
                }
            }
            HttpStatusCode.NotFound -> HamonError.RepositoryNotFound(
                repoSlug = repoSlug ?: "unknown",
            )
            HttpStatusCode.Gone -> HamonError.ArtifactExpired(artifactName = "artifact")
            HttpStatusCode.UnprocessableEntity, HttpStatusCode.Conflict -> {
                HamonError.WorkflowActionRejected(
                    action = action ?: "dispatch",
                    message = "Workflow cannot be ${action ?: "updated"} in its current state.",
                )
            }
            else -> HamonError.UnexpectedResponse(
                httpStatus = response.status.value,
                message = "GitHub API returned HTTP ${response.status.value} (${response.status.description}).",
            )
        }
    }

    private suspend inline fun <T> executeCatching(
        repoSlug: String?,
        crossinline block: suspend () -> T,
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (e: HamonError) {
            Result.failure(e)
        } catch (e: SerializationException) {
            Result.failure(
                HamonError.UnexpectedResponse(
                    message = "Failed to parse GitHub API payload: ${e.message}",
                    cause = e,
                ),
            )
        } catch (e: Exception) {
            Result.failure(
                HamonError.NetworkFailure(
                    message = e.message ?: "Unable to reach api.github.com.",
                    cause = e,
                ),
            )
        }
    }

    companion object {
        private const val BASE_URL = "https://api.github.com"
        private const val DEFAULT_BUFFER_SIZE = 16 * 1024
    }
}
