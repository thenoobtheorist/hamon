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

package com.thenoobtheorist.hamon.error

sealed class HamonError(
    val code: String,
    override val message: String,
    override val cause: Throwable? = null,
) : Exception("[$code] $message", cause) {

    class InvalidToken(
        message: String = "GitHub PAT is missing, invalid, or lacks workflow permissions.",
        cause: Throwable? = null,
    ) : HamonError("HM-1001", message, cause)

    class RateLimitExceeded(
        val resetEpochSeconds: Long? = null,
        message: String = "GitHub API rate limit exceeded. Wait for the quota window to reset.",
        cause: Throwable? = null,
    ) : HamonError("HM-1002", message, cause)

    class RepositoryNotFound(
        val repoSlug: String,
        message: String = "Repository '$repoSlug' was not found or is inaccessible.",
        cause: Throwable? = null,
    ) : HamonError("HM-1003", message, cause)

    class NetworkFailure(
        message: String = "Network request failed. Check your internet connection.",
        cause: Throwable? = null,
    ) : HamonError("HM-1004", message, cause)

    class UnexpectedResponse(
        val httpStatus: Int? = null,
        message: String = "Unexpected response from GitHub API.",
        cause: Throwable? = null,
    ) : HamonError("HM-1005", message, cause)

    class ArtifactExpired(
        val artifactName: String,
        message: String = "Artifact '$artifactName' has expired and is no longer available.",
        cause: Throwable? = null,
    ) : HamonError("HM-2001", message, cause)

    class ArtifactDownloadFailed(
        val artifactName: String,
        message: String = "Failed to download or save '$artifactName'.",
        cause: Throwable? = null,
    ) : HamonError("HM-2002", message, cause)

    class WorkflowActionRejected(
        val action: String,
        message: String = "GitHub rejected workflow $action request.",
        cause: Throwable? = null,
    ) : HamonError("HM-3001", message, cause)
}
