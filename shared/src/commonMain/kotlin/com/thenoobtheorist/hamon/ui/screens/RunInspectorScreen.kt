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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.thenoobtheorist.hamon.model.DownloadProgress
import com.thenoobtheorist.hamon.model.JobStep
import com.thenoobtheorist.hamon.model.TrackedWorkflowRun
import com.thenoobtheorist.hamon.model.WorkflowArtifact
import com.thenoobtheorist.hamon.model.WorkflowJob
import com.thenoobtheorist.hamon.ui.components.HamonErrorBanner
import com.thenoobtheorist.hamon.ui.components.StatusPill
import com.thenoobtheorist.hamon.ui.components.formatByteSize
import com.thenoobtheorist.hamon.ui.components.formatDurationIso
import com.thenoobtheorist.hamon.ui.theme.HamonColors
import com.thenoobtheorist.hamon.ui.theme.HamonMonoStyles
import com.thenoobtheorist.hamon.viewmodel.HamonUiState

@Composable
fun RunInspectorScreen(
    item: TrackedWorkflowRun,
    uiState: HamonUiState,
    onBack: () -> Unit,
    onRerun: () -> Unit,
    onCancel: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
    onDownloadArtifact: (WorkflowArtifact) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val run = item.run

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = HamonColors.TextPrimary,
                    )
                }
                Column {
                    Text(
                        text = run.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = HamonColors.TextPrimary,
                    )
                    Text(
                        text = "${item.repoSlug}  #${run.runNumber}  •  ${run.shortSha}",
                        style = HamonMonoStyles.shaAndDuration,
                        color = HamonColors.ElectricGold,
                    )
                }
            }
            StatusPill(status = run.status, conclusion = run.conclusion)
        }

        uiState.error?.let { err ->
            HamonErrorBanner(error = err, onDismiss = onDismissError)
            Spacer(Modifier.height(8.dp))
        }

        uiState.actionBannerMessage?.let { msg ->
            Surface(
                color = HamonColors.ElectricGoldDim.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, HamonColors.ElectricGold),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HamonColors.ElectricGold,
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        // Action bar
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Button(
                onClick = onRerun,
                enabled = !uiState.isPerformingAction,
                colors = ButtonDefaults.buttonColors(containerColor = HamonColors.CrimsonPrimary),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Re-run")
            }

            if (run.isActive) {
                OutlinedButton(
                    onClick = onCancel,
                    enabled = !uiState.isPerformingAction,
                    border = BorderStroke(1.dp, HamonColors.FailureRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HamonColors.FailureRed),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cancel")
                }
            }

            OutlinedButton(
                onClick = { onOpenInBrowser(run.htmlUrl) },
                border = BorderStroke(1.dp, HamonColors.ObsidianBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HamonColors.TextPrimary),
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open in Browser", modifier = Modifier.size(16.dp))
            }
        }

        Spacer(Modifier.height(12.dp))

        if (uiState.isLoadingDetails) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = HamonColors.ElectricGold)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Text(
                        text = "Artifacts (${uiState.runArtifacts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = HamonColors.TextPrimary,
                    )
                }

                if (uiState.runArtifacts.isEmpty()) {
                    item {
                        Text(
                            text = "No artifacts published for this run.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = HamonColors.TextSecondary,
                        )
                    }
                } else {
                    items(uiState.runArtifacts, key = { "art_${it.id}" }) { artifact ->
                        ArtifactCard(
                            artifact = artifact,
                            progress = uiState.downloadStates[artifact.id] ?: DownloadProgress.Idle,
                            onDownload = { onDownloadArtifact(artifact) },
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Jobs & Steps (${uiState.runJobs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = HamonColors.TextPrimary,
                    )
                }

                items(uiState.runJobs, key = { "job_${it.id}" }) { job ->
                    JobCard(job = job)
                }
            }
        }
    }
}

@Composable
private fun ArtifactCard(
    artifact: WorkflowArtifact,
    progress: DownloadProgress,
    onDownload: () -> Unit,
) {
    Surface(
        color = HamonColors.ObsidianSurface,
        border = BorderStroke(1.dp, HamonColors.ObsidianBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = artifact.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = HamonColors.TextPrimary,
                    )
                    Text(
                        text = formatByteSize(artifact.sizeInBytes) + if (artifact.expired) " • EXPIRED" else "",
                        style = HamonMonoStyles.shaAndDuration,
                        color = if (artifact.expired) HamonColors.FailureRed else HamonColors.TextSecondary,
                    )
                }

                Button(
                    onClick = onDownload,
                    enabled = !artifact.expired && progress !is DownloadProgress.Downloading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HamonColors.ElectricGold,
                        contentColor = HamonColors.ObsidianVoid,
                    ),
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (artifact.expired) "Expired" else "Download")
                }
            }

            when (progress) {
                is DownloadProgress.Downloading -> {
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress.fraction },
                        color = HamonColors.ElectricGold,
                        trackColor = HamonColors.ObsidianElevated,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${formatByteSize(progress.bytesDownloaded)} / ${formatByteSize(progress.totalBytes)}",
                        style = HamonMonoStyles.shaAndDuration,
                        color = HamonColors.ElectricGold,
                    )
                }
                is DownloadProgress.Completed -> {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Saved to ${progress.savedPath}",
                        style = HamonMonoStyles.shaAndDuration,
                        color = HamonColors.EmeraldSuccess,
                    )
                }
                is DownloadProgress.Failed -> {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "[${progress.error.code}] ${progress.error.message}",
                        style = HamonMonoStyles.shaAndDuration,
                        color = HamonColors.FailureRed,
                    )
                }
                DownloadProgress.Idle -> Unit
            }
        }
    }
}

@Composable
private fun JobCard(job: WorkflowJob) {
    Surface(
        color = HamonColors.ObsidianSurface,
        border = BorderStroke(1.dp, HamonColors.ObsidianBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = HamonColors.TextPrimary,
                    )
                    Text(
                        text = "${job.runnerName ?: "github-hosted"} • ${formatDurationIso(job.startedAt, job.completedAt)}",
                        style = HamonMonoStyles.shaAndDuration,
                        color = HamonColors.TextSecondary,
                    )
                }
                StatusPill(status = job.status, conclusion = job.conclusion)
            }

            if (job.steps.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    job.steps.forEach { step ->
                        StepRow(step)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepRow(step: JobStep) {
    val (icon, tint) = when {
        step.status == "in_progress" -> Icons.Default.HourglassTop to HamonColors.ElectricGold
        step.conclusion == "success" -> Icons.Default.CheckCircle to HamonColors.EmeraldSuccess
        step.conclusion == "failure" -> Icons.Default.Error to HamonColors.FailureRed
        else -> Icons.Default.CheckCircle to HamonColors.TextMuted
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${step.number}. ${step.name}",
                style = MaterialTheme.typography.bodyMedium,
                color = HamonColors.TextPrimary,
            )
        }
        Text(
            text = formatDurationIso(step.startedAt, step.completedAt),
            style = HamonMonoStyles.shaAndDuration,
            color = HamonColors.TextMuted,
        )
    }
}
