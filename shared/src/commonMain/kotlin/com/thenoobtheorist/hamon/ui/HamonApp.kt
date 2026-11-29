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

package com.thenoobtheorist.hamon.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thenoobtheorist.hamon.ui.screens.PulseDashboardScreen
import com.thenoobtheorist.hamon.ui.screens.RunInspectorScreen
import com.thenoobtheorist.hamon.ui.screens.SettingsScreen
import com.thenoobtheorist.hamon.ui.theme.HamonColors
import com.thenoobtheorist.hamon.ui.theme.HamonTheme
import com.thenoobtheorist.hamon.viewmodel.HamonViewModel

enum class HamonTab(val label: String) {
    PULSE("Pulse"),
    SETTINGS("Ripple Config"),
}

@Composable
fun HamonApp(
    useDesktopRail: Boolean = false,
    externalTab: HamonTab? = null,
    onExternalTabHandled: () -> Unit = {},
    viewModel: HamonViewModel = viewModel { HamonViewModel() },
) {
    val uiState by viewModel.uiState.collectAsState()
    var activeTab by remember { mutableStateOf(HamonTab.PULSE) }

    if (externalTab != null && externalTab != activeTab) {
        activeTab = externalTab
        viewModel.clearSelectedRun()
        onExternalTabHandled()
    }

    HamonTheme {
        Scaffold(
            containerColor = HamonColors.ObsidianVoid,
            bottomBar = {
                if (!useDesktopRail && uiState.selectedRun == null) {
                    NavigationBar(containerColor = HamonColors.ObsidianSurface) {
                        NavigationBarItem(
                            selected = activeTab == HamonTab.PULSE,
                            onClick = { activeTab = HamonTab.PULSE },
                            icon = { Icon(Icons.Default.Bolt, contentDescription = null) },
                            label = { Text(HamonTab.PULSE.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = HamonColors.ElectricGold,
                                selectedTextColor = HamonColors.ElectricGold,
                                indicatorColor = HamonColors.CrimsonPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = HamonColors.TextSecondary,
                                unselectedTextColor = HamonColors.TextSecondary,
                            ),
                        )
                        NavigationBarItem(
                            selected = activeTab == HamonTab.SETTINGS,
                            onClick = { activeTab = HamonTab.SETTINGS },
                            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                            label = { Text(HamonTab.SETTINGS.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = HamonColors.ElectricGold,
                                selectedTextColor = HamonColors.ElectricGold,
                                indicatorColor = HamonColors.CrimsonPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = HamonColors.TextSecondary,
                                unselectedTextColor = HamonColors.TextSecondary,
                            ),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useDesktopRail) {
                    NavigationRail(containerColor = HamonColors.ObsidianSurface) {
                        NavigationRailItem(
                            selected = activeTab == HamonTab.PULSE && uiState.selectedRun == null,
                            onClick = {
                                viewModel.clearSelectedRun()
                                activeTab = HamonTab.PULSE
                            },
                            icon = { Icon(Icons.Default.Bolt, contentDescription = null) },
                            label = { Text("Pulse") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = HamonColors.ElectricGold,
                                selectedTextColor = HamonColors.ElectricGold,
                                indicatorColor = HamonColors.CrimsonPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = HamonColors.TextSecondary,
                                unselectedTextColor = HamonColors.TextSecondary,
                            ),
                        )
                        NavigationRailItem(
                            selected = activeTab == HamonTab.SETTINGS,
                            onClick = {
                                viewModel.clearSelectedRun()
                                activeTab = HamonTab.SETTINGS
                            },
                            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                            label = { Text("Config") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = HamonColors.ElectricGold,
                                selectedTextColor = HamonColors.ElectricGold,
                                indicatorColor = HamonColors.CrimsonPrimary.copy(alpha = 0.25f),
                                unselectedIconColor = HamonColors.TextSecondary,
                                unselectedTextColor = HamonColors.TextSecondary,
                            ),
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    val selectedRun = uiState.selectedRun
                    when {
                        selectedRun != null -> {
                            RunInspectorScreen(
                                item = selectedRun,
                                uiState = uiState,
                                onBack = viewModel::clearSelectedRun,
                                onRerun = viewModel::rerunSelected,
                                onCancel = viewModel::cancelSelected,
                                onOpenInBrowser = viewModel::openRunInBrowser,
                                onDownloadArtifact = viewModel::downloadArtifact,
                                onDismissError = viewModel::dismissError,
                            )
                        }
                        activeTab == HamonTab.PULSE -> {
                            PulseDashboardScreen(
                                uiState = uiState,
                                onRefresh = viewModel::refreshNow,
                                onSelectStatusFilter = viewModel::setStatusFilter,
                                onSelectRepoFilter = viewModel::setRepoFilter,
                                onSelectRun = viewModel::selectRun,
                                onDismissError = viewModel::dismissError,
                            )
                        }
                        activeTab == HamonTab.SETTINGS -> {
                            SettingsScreen(
                                uiState = uiState,
                                onSavePat = viewModel::savePat,
                                onTestPat = viewModel::testPatConnection,
                                onAddRepo = viewModel::addRepo,
                                onRemoveRepo = viewModel::removeRepo,
                                onPollingIntervalChange = viewModel::setPollingInterval,
                            )
                        }
                    }
                }
            }
        }
    }
}
