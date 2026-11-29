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

package com.thenoobtheorist.hamon.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thenoobtheorist.hamon.error.HamonError
import com.thenoobtheorist.hamon.model.DownloadProgress
import com.thenoobtheorist.hamon.model.GitHubUser
import com.thenoobtheorist.hamon.model.RunStatusFilter
import com.thenoobtheorist.hamon.model.TrackedWorkflowRun
import com.thenoobtheorist.hamon.model.WorkflowArtifact
import com.thenoobtheorist.hamon.model.WorkflowJob
import com.thenoobtheorist.hamon.network.GitHubActionsClient
import com.thenoobtheorist.hamon.platform.PlatformFileSaver
import com.thenoobtheorist.hamon.storage.HamonSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface ConnectionTestState {
    data object Idle : ConnectionTestState
    data object Testing : ConnectionTestState
    data class Success(val user: GitHubUser) : ConnectionTestState
    data class Failure(val error: HamonError) : ConnectionTestState
}

data class HamonUiState(
    val runs: List<TrackedWorkflowRun> = emptyList(),
    val statusFilter: RunStatusFilter = RunStatusFilter.ALL,
    val selectedRepoFilter: String? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: HamonError? = null,
    val rateLimitRemaining: Int? = null,
    val selectedRun: TrackedWorkflowRun? = null,
    val runJobs: List<WorkflowJob> = emptyList(),
    val runArtifacts: List<WorkflowArtifact> = emptyList(),
    val isLoadingDetails: Boolean = false,
    val isPerformingAction: Boolean = false,
    val actionBannerMessage: String? = null,
    val downloadStates: Map<Long, DownloadProgress> = emptyMap(),
    val pat: String = "",
    val trackedRepos: List<String> = HamonSettings.DEFAULT_REPOS,
    val pollingIntervalSeconds: Int = HamonSettings.DEFAULT_POLL_SECONDS,
    val connectionTestState: ConnectionTestState = ConnectionTestState.Idle,
) {
    val filteredRuns: List<TrackedWorkflowRun>
        get() = runs.filter { item ->
            val repoMatches = selectedRepoFilter == null || item.repoSlug.equals(selectedRepoFilter, ignoreCase = true)
            val statusMatches = when (statusFilter) {
                RunStatusFilter.ALL -> true
                RunStatusFilter.IN_PROGRESS -> item.run.isActive
                RunStatusFilter.COMPLETED -> item.run.status == "completed"
                RunStatusFilter.FAILURE -> item.run.conclusion == "failure" || item.run.conclusion == "timed_out"
            }
            repoMatches && statusMatches
        }
}

class HamonViewModel(
    private val settings: HamonSettings = HamonSettings(),
    private val client: GitHubActionsClient = GitHubActionsClient(tokenProvider = { settings.githubPat }),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HamonUiState(
            pat = settings.githubPat,
            trackedRepos = settings.trackedRepos,
            pollingIntervalSeconds = settings.pollingIntervalSeconds,
        ),
    )
    val uiState: StateFlow<HamonUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null
    private val activeDownloadJobs = mutableMapOf<Long, Job>()

    init {
        viewModelScope.launch {
            client.rateLimitRemaining.collect { remaining ->
                _uiState.update { it.copy(rateLimitRemaining = remaining) }
            }
        }
        restartPolling()
    }

    fun restartPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive) {
                refreshRunsInternal(showInitialLoader = _uiState.value.runs.isEmpty())
                val intervalMs = _uiState.value.pollingIntervalSeconds * 1000L
                delay(intervalMs)
            }
        }
    }

    fun refreshNow() {
        viewModelScope.launch {
            refreshRunsInternal(showInitialLoader = false)
            _uiState.value.selectedRun?.let { loadRunDetails(it) }
        }
    }

    private suspend fun refreshRunsInternal(showInitialLoader: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = showInitialLoader,
                isRefreshing = !showInitialLoader,
            )
        }

        val repos = _uiState.value.trackedRepos
        var firstError: HamonError? = null

        val allRuns = coroutineScope {
            repos.map { slug ->
                async {
                    val owner = slug.substringBefore("/")
                    val repo = slug.substringAfter("/")
                    client.fetchWorkflowRuns(owner, repo, perPage = 20).fold(
                        onSuccess = { list -> list.map { TrackedWorkflowRun(slug, it) } },
                        onFailure = { err ->
                            if (firstError == null) {
                                firstError = err as? HamonError ?: HamonError.NetworkFailure(cause = err)
                            }
                            emptyList()
                        },
                    )
                }
            }.awaitAll().flatten()
        }.sortedByDescending { it.run.createdAt }

        _uiState.update { state ->
            val updatedSelected = state.selectedRun?.let { sel ->
                allRuns.find { it.run.id == sel.run.id && it.repoSlug == sel.repoSlug } ?: sel
            }
            state.copy(
                runs = allRuns,
                isLoading = false,
                isRefreshing = false,
                error = firstError,
                selectedRun = updatedSelected,
            )
        }
    }

    fun setStatusFilter(filter: RunStatusFilter) {
        _uiState.update { it.copy(statusFilter = filter) }
    }

    fun setRepoFilter(repoSlug: String?) {
        _uiState.update { it.copy(selectedRepoFilter = repoSlug) }
    }

    fun selectRun(item: TrackedWorkflowRun) {
        _uiState.update {
            it.copy(
                selectedRun = item,
                runJobs = emptyList(),
                runArtifacts = emptyList(),
                actionBannerMessage = null,
            )
        }
        viewModelScope.launch {
            loadRunDetails(item)
        }
    }

    fun clearSelectedRun() {
        _uiState.update {
            it.copy(
                selectedRun = null,
                runJobs = emptyList(),
                runArtifacts = emptyList(),
                actionBannerMessage = null,
            )
        }
    }

    private suspend fun loadRunDetails(item: TrackedWorkflowRun) {
        _uiState.update { it.copy(isLoadingDetails = true) }
        coroutineScope {
            val jobsDeferred = async { client.fetchRunJobs(item.owner, item.repo, item.run.id) }
            val artifactsDeferred = async { client.fetchRunArtifacts(item.owner, item.repo, item.run.id) }

            val jobsResult = jobsDeferred.await()
            val artifactsResult = artifactsDeferred.await()

            val detailError = (jobsResult.exceptionOrNull() ?: artifactsResult.exceptionOrNull()) as? HamonError

            _uiState.update {
                it.copy(
                    runJobs = jobsResult.getOrDefault(emptyList()),
                    runArtifacts = artifactsResult.getOrDefault(emptyList()),
                    isLoadingDetails = false,
                    error = detailError ?: it.error,
                )
            }
        }
    }

    fun rerunSelected() {
        val selected = _uiState.value.selectedRun ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isPerformingAction = true, actionBannerMessage = null) }
            client.rerunWorkflow(selected.owner, selected.repo, selected.run.id).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isPerformingAction = false,
                            actionBannerMessage = "Re-run queued for #${selected.run.runNumber}",
                        )
                    }
                    refreshNow()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isPerformingAction = false,
                            error = err as? HamonError ?: HamonError.WorkflowActionRejected("re-run", cause = err),
                        )
                    }
                },
            )
        }
    }

    fun cancelSelected() {
        val selected = _uiState.value.selectedRun ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isPerformingAction = true, actionBannerMessage = null) }
            client.cancelWorkflow(selected.owner, selected.repo, selected.run.id).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isPerformingAction = false,
                            actionBannerMessage = "Cancellation requested for #${selected.run.runNumber}",
                        )
                    }
                    refreshNow()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isPerformingAction = false,
                            error = err as? HamonError ?: HamonError.WorkflowActionRejected("cancel", cause = err),
                        )
                    }
                },
            )
        }
    }

    fun downloadArtifact(artifact: WorkflowArtifact) {
        val selected = _uiState.value.selectedRun ?: return
        activeDownloadJobs[artifact.id]?.cancel()
        activeDownloadJobs[artifact.id] = viewModelScope.launch {
            client.downloadArtifact(selected.owner, selected.repo, artifact).collect { progress ->
                _uiState.update { state ->
                    state.copy(downloadStates = state.downloadStates + (artifact.id to progress))
                }
            }
        }
    }

    fun openRunInBrowser(url: String) {
        PlatformFileSaver.openUrlInBrowser(url)
    }

    fun savePat(newPat: String) {
        settings.githubPat = newPat
        _uiState.update {
            it.copy(
                pat = settings.githubPat,
                connectionTestState = ConnectionTestState.Idle,
            )
        }
        refreshNow()
    }

    fun testPatConnection(candidatePat: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(connectionTestState = ConnectionTestState.Testing) }
            client.testConnection(candidatePat).fold(
                onSuccess = { user ->
                    settings.githubPat = candidatePat
                    _uiState.update {
                        it.copy(
                            pat = settings.githubPat,
                            connectionTestState = ConnectionTestState.Success(user),
                        )
                    }
                    refreshNow()
                },
                onFailure = { err ->
                    val hamonError = err as? HamonError ?: HamonError.NetworkFailure(cause = err)
                    _uiState.update {
                        it.copy(connectionTestState = ConnectionTestState.Failure(hamonError))
                    }
                },
            )
        }
    }

    fun addRepo(repoSlug: String): Boolean {
        val trimmed = repoSlug.trim()
        if (!trimmed.matches(HamonSettings.REPO_REGEX)) return false
        val updated = (_uiState.value.trackedRepos + trimmed).distinct()
        settings.trackedRepos = updated
        _uiState.update { it.copy(trackedRepos = settings.trackedRepos) }
        refreshNow()
        return true
    }

    fun removeRepo(repoSlug: String) {
        val updated = _uiState.value.trackedRepos.filterNot { it.equals(repoSlug, ignoreCase = true) }
        if (updated.isEmpty()) return
        settings.trackedRepos = updated
        _uiState.update { state ->
            state.copy(
                trackedRepos = settings.trackedRepos,
                selectedRepoFilter = if (state.selectedRepoFilter == repoSlug) null else state.selectedRepoFilter,
            )
        }
        refreshNow()
    }

    fun setPollingInterval(seconds: Int) {
        settings.pollingIntervalSeconds = seconds
        _uiState.update { it.copy(pollingIntervalSeconds = settings.pollingIntervalSeconds) }
        restartPolling()
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
        activeDownloadJobs.values.forEach { it.cancel() }
    }
}
