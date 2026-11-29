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

package com.thenoobtheorist.hamon.model

import com.thenoobtheorist.hamon.error.HamonError
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WorkflowRunsResponse(
    @SerialName("total_count") val totalCount: Int = 0,
    @SerialName("workflow_runs") val workflowRuns: List<WorkflowRun> = emptyList(),
)

@Serializable
data class WorkflowRun(
    val id: Long,
    val name: String = "Workflow",
    @SerialName("run_number") val runNumber: Int = 0,
    @SerialName("head_branch") val headBranch: String? = null,
    @SerialName("head_sha") val headSha: String = "",
    val status: String = "queued",
    val conclusion: String? = null,
    val event: String = "push",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("run_started_at") val runStartedAt: String? = null,
    @SerialName("html_url") val htmlUrl: String = "",
    val actor: GitHubActor? = null,
) {
    val shortSha: String
        get() = if (headSha.length >= 7) headSha.take(7) else headSha

    val isActive: Boolean
        get() = status == "in_progress" || status == "queued" || status == "waiting"
}

@Serializable
data class GitHubActor(
    val login: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null,
)

@Serializable
data class JobsResponse(
    @SerialName("total_count") val totalCount: Int = 0,
    val jobs: List<WorkflowJob> = emptyList(),
)

@Serializable
data class WorkflowJob(
    val id: Long,
    val name: String = "Job",
    val status: String = "queued",
    val conclusion: String? = null,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("runner_name") val runnerName: String? = null,
    val steps: List<JobStep> = emptyList(),
)

@Serializable
data class JobStep(
    val name: String = "",
    val status: String = "queued",
    val conclusion: String? = null,
    val number: Int = 0,
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
)

@Serializable
data class ArtifactsResponse(
    @SerialName("total_count") val totalCount: Int = 0,
    val artifacts: List<WorkflowArtifact> = emptyList(),
)

@Serializable
data class WorkflowArtifact(
    val id: Long,
    val name: String = "artifact",
    @SerialName("size_in_bytes") val sizeInBytes: Long = 0L,
    val expired: Boolean = false,
    @SerialName("archive_download_url") val archiveDownloadUrl: String = "",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("expires_at") val expiresAt: String? = null,
)

@Serializable
data class GitHubUser(
    val login: String,
    val name: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
)

data class TrackedWorkflowRun(
    val repoSlug: String,
    val run: WorkflowRun,
) {
    val owner: String get() = repoSlug.substringBefore("/")
    val repo: String get() = repoSlug.substringAfter("/")
}

sealed interface DownloadProgress {
    data object Idle : DownloadProgress
    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytes: Long,
    ) : DownloadProgress {
        val fraction: Float
            get() = if (totalBytes > 0L) {
                (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
    }

    data class Completed(val savedPath: String) : DownloadProgress
    data class Failed(val error: HamonError) : DownloadProgress
}

enum class RunStatusFilter(val label: String, val apiValue: String?) {
    ALL("All", null),
    IN_PROGRESS("In Progress", "in_progress"),
    COMPLETED("Completed", "completed"),
    FAILURE("Failure", "failure"),
}
