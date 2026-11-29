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

package com.thenoobtheorist.hamon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.thenoobtheorist.hamon.model.RunStatusFilter
import com.thenoobtheorist.hamon.model.TrackedWorkflowRun
import com.thenoobtheorist.hamon.ui.components.HamonErrorBanner
import com.thenoobtheorist.hamon.ui.components.HamonRippleIndicator
import com.thenoobtheorist.hamon.ui.components.StatusPill
import com.thenoobtheorist.hamon.ui.components.formatDurationIso
import com.thenoobtheorist.hamon.ui.theme.HamonColors
import com.thenoobtheorist.hamon.ui.theme.HamonMonoStyles
import com.thenoobtheorist.hamon.viewmodel.HamonUiState

@Composable
fun PulseDashboardScreen(
    uiState: HamonUiState,
    onRefresh: () -> Unit,
    onSelectStatusFilter: (RunStatusFilter) -> Unit,
    onSelectRepoFilter: (String?) -> Unit,
    onSelectRun: (TrackedWorkflowRun) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        // Header Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = HamonColors.ElectricGold,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Pulse Dashboard",
                        style = MaterialTheme.typography.headlineSmall,
                        color = HamonColors.TextPrimary,
                    )
                    val rateText = uiState.rateLimitRemaining?.let { "Quota: $it/hr" } ?: "Polling ${uiState.pollingIntervalSeconds}s"
                    Text(
                        text = rateText,
                        style = HamonMonoStyles.shaAndDuration,
                        color = HamonColors.TextSecondary,
                    )
                }
            }

            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh runs",
                    tint = HamonColors.ElectricGold,
                )
            }
        }

        if (uiState.isRefreshing) {
            LinearProgressIndicator(
                color = HamonColors.ElectricGold,
                trackColor = HamonColors.ObsidianElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
            )
            Spacer(Modifier.height(6.dp))
        }

        uiState.error?.let { err ->
            HamonErrorBanner(error = err, onDismiss = onDismissError)
            Spacer(Modifier.height(10.dp))
        }

        // Status filter chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            RunStatusFilter.entries.forEach { filter ->
                val selected = uiState.statusFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onSelectStatusFilter(filter) },
                    label = { Text(filter.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HamonColors.CrimsonPrimary.copy(alpha = 0.25f),
                        selectedLabelColor = HamonColors.TextPrimary,
                        containerColor = HamonColors.ObsidianSurface,
                        labelColor = HamonColors.TextSecondary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = HamonColors.ObsidianBorder,
                        selectedBorderColor = HamonColors.CrimsonPrimary,
                    ),
                )
            }
        }

        // Repo filter chips if tracking >1 repo
        if (uiState.trackedRepos.size > 1) {
            Spacer(Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(
                    selected = uiState.selectedRepoFilter == null,
                    onClick = { onSelectRepoFilter(null) },
                    label = { Text("All Repos", style = HamonMonoStyles.shaAndDuration) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = HamonColors.ElectricGoldDim,
                        selectedLabelColor = HamonColors.ElectricGold,
                        containerColor = HamonColors.ObsidianSurface,
                        labelColor = HamonColors.TextSecondary,
                    ),
                )
                uiState.trackedRepos.forEach { slug ->
                    FilterChip(
                        selected = uiState.selectedRepoFilter == slug,
                        onClick = { onSelectRepoFilter(slug) },
                        label = { Text(slug, style = HamonMonoStyles.shaAndDuration) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HamonColors.ElectricGoldDim,
                            selectedLabelColor = HamonColors.ElectricGold,
                            containerColor = HamonColors.ObsidianSurface,
                            labelColor = HamonColors.TextSecondary,
                        ),
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = HamonColors.CrimsonPrimary)
            }
        } else if (uiState.filteredRuns.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No workflow runs match the current filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HamonColors.TextSecondary,
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    items = uiState.filteredRuns,
                    key = { "${it.repoSlug}:${it.run.id}" },
                ) { item ->
                    WorkflowRunCard(
                        item = item,
                        onClick = { onSelectRun(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkflowRunCard(
    item: TrackedWorkflowRun,
    onClick: () -> Unit,
) {
    val run = item.run
    val borderColor = if (run.isActive) {
        HamonColors.ElectricGold.copy(alpha = 0.65f)
    } else {
        HamonColors.ObsidianBorder
    }

    Surface(
        color = HamonColors.ObsidianSurface,
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    HamonRippleIndicator(isActive = run.isActive)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = run.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = HamonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${item.repoSlug}  #${run.runNumber}",
                            style = HamonMonoStyles.shaAndDuration,
                            color = HamonColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(status = run.status, conclusion = run.conclusion)
            }

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "${run.headBranch ?: "detached"} @ ${run.shortSha}",
                    style = HamonMonoStyles.shaAndDuration,
                    color = HamonColors.ElectricGold,
                )
                Text(
                    text = formatDurationIso(run.runStartedAt ?: run.createdAt, run.updatedAt),
                    style = HamonMonoStyles.shaAndDuration,
                    color = HamonColors.TextSecondary,
                )
            }
        }
    }
}
