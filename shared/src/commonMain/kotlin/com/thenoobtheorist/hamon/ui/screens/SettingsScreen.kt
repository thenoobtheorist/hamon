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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.thenoobtheorist.hamon.ui.theme.HamonColors
import com.thenoobtheorist.hamon.ui.theme.HamonMonoStyles
import com.thenoobtheorist.hamon.viewmodel.ConnectionTestState
import com.thenoobtheorist.hamon.viewmodel.HamonUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: HamonUiState,
    onSavePat: (String) -> Unit,
    onTestPat: (String) -> Unit,
    onAddRepo: (String) -> Boolean,
    onRemoveRepo: (String) -> Unit,
    onPollingIntervalChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var patInput by remember(uiState.pat) { mutableStateOf(uiState.pat) }
    var showPat by remember { mutableStateOf(false) }
    var repoInput by remember { mutableStateOf("") }
    var repoError by remember { mutableStateOf<String?>(null) }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = "Ripple Config",
            style = MaterialTheme.typography.headlineSmall,
            color = HamonColors.TextPrimary,
        )

        // GitHub PAT Section
        Surface(
            color = HamonColors.ObsidianSurface,
            border = BorderStroke(1.dp, HamonColors.ObsidianBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "GitHub Personal Access Token",
                    style = MaterialTheme.typography.titleMedium,
                    color = HamonColors.TextPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Required for artifact downloads, workflow re-runs, and private repos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = HamonColors.TextSecondary,
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = patInput,
                    onValueChange = { patInput = it },
                    label = { Text("ghp_... or github_pat_...") },
                    singleLine = true,
                    visualTransformation = if (showPat) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPat = !showPat }) {
                            Icon(
                                imageVector = if (showPat) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle PAT visibility",
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSavePat(patInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = HamonColors.CrimsonPrimary),
                    ) {
                        Text("Save Token")
                    }
                    OutlinedButton(
                        onClick = { onTestPat(patInput) },
                        enabled = uiState.connectionTestState !is ConnectionTestState.Testing,
                        border = BorderStroke(1.dp, HamonColors.ElectricGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = HamonColors.ElectricGold),
                    ) {
                        Text(
                            if (uiState.connectionTestState is ConnectionTestState.Testing) {
                                "Testing..."
                            } else {
                                "Test Connection"
                            },
                        )
                    }
                }

                when (val state = uiState.connectionTestState) {
                    is ConnectionTestState.Success -> {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Connected as @${state.user.login}",
                            style = HamonMonoStyles.shaAndDuration,
                            color = HamonColors.EmeraldSuccess,
                        )
                    }
                    is ConnectionTestState.Failure -> {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "[${state.error.code}] ${state.error.message}",
                            style = HamonMonoStyles.shaAndDuration,
                            color = HamonColors.FailureRed,
                        )
                    }
                    else -> Unit
                }
            }
        }

        // Polling Interval Section
        Surface(
            color = HamonColors.ObsidianSurface,
            border = BorderStroke(1.dp, HamonColors.ObsidianBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Polling Interval",
                        style = MaterialTheme.typography.titleMedium,
                        color = HamonColors.TextPrimary,
                    )
                    Text(
                        text = formatIntervalLabel(uiState.pollingIntervalSeconds),
                        style = HamonMonoStyles.shaAndDuration,
                        color = HamonColors.ElectricGold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Slider(
                    value = uiState.pollingIntervalSeconds.toFloat(),
                    onValueChange = { onPollingIntervalChange(it.roundToInt()) },
                    valueRange = 15f..300f,
                    steps = 18,
                    colors = SliderDefaults.colors(
                        thumbColor = HamonColors.ElectricGold,
                        activeTrackColor = HamonColors.CrimsonPrimary,
                        inactiveTrackColor = HamonColors.ObsidianElevated,
                    ),
                )
            }
        }

        // Watchlist Manager
        Surface(
            color = HamonColors.ObsidianSurface,
            border = BorderStroke(1.dp, HamonColors.ObsidianBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Tracked Repositories",
                    style = MaterialTheme.typography.titleMedium,
                    color = HamonColors.TextPrimary,
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = {
                            repoInput = it
                            repoError = null
                        },
                        label = { Text("owner/repo") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            if (onAddRepo(repoInput)) {
                                repoInput = ""
                                repoError = null
                            } else {
                                repoError = "Use owner/repo format"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HamonColors.CrimsonPrimary),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add repo", modifier = Modifier.size(18.dp))
                    }
                }

                repoError?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(text = it, style = HamonMonoStyles.shaAndDuration, color = HamonColors.FailureRed)
                }

                Spacer(Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    uiState.trackedRepos.forEach { slug ->
                        InputChip(
                            selected = false,
                            onClick = {},
                            label = { Text(slug, style = HamonMonoStyles.shaAndDuration) },
                            trailingIcon = if (uiState.trackedRepos.size > 1) {
                                {
                                    IconButton(
                                        onClick = { onRemoveRepo(slug) },
                                        modifier = Modifier.size(18.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove $slug",
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            } else {
                                null
                            },
                            colors = InputChipDefaults.inputChipColors(
                                containerColor = HamonColors.ObsidianElevated,
                                labelColor = HamonColors.TextPrimary,
                            ),
                        )
                    }
                }
            }
        }
    }
}

private fun formatIntervalLabel(seconds: Int): String {
    return if (seconds < 60) {
        "${seconds}s"
    } else {
        val mins = seconds / 60
        val rem = seconds % 60
        if (rem == 0) "${mins}m" else "${mins}m ${rem}s"
    }
}
