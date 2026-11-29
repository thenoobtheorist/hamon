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

package com.thenoobtheorist.hamon.desktop

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thenoobtheorist.hamon.model.RunStatusFilter
import com.thenoobtheorist.hamon.ui.HamonApp
import com.thenoobtheorist.hamon.ui.HamonTab
import com.thenoobtheorist.hamon.viewmodel.HamonViewModel
import java.io.File

fun main() {
    val isMac = System.getProperty("os.name").orEmpty().lowercase().contains("mac")
    if (isMac) {
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameDarkAqua")
    }

    application {
        val windowState = rememberWindowState(width = 1080.dp, height = 740.dp)
        val windowIcon = remember { loadAppWindowIcon() }
        var requestedTab by remember { mutableStateOf<HamonTab?>(null) }

        Window(
            onCloseRequest = ::exitApplication,
            title = "Hamon — GitHub Actions Monitor",
            state = windowState,
            icon = windowIcon,
        ) {
            val viewModel: HamonViewModel = viewModel { HamonViewModel() }

            MenuBar {
                Menu("File", mnemonic = 'F') {
                    Item(
                        "Refresh Now",
                        shortcut = KeyShortcut(Key.R, meta = isMac, ctrl = !isMac),
                        onClick = { viewModel.refreshNow() },
                    )
                    Item(
                        "Settings / Ripple Config",
                        shortcut = KeyShortcut(Key.Comma, meta = isMac, ctrl = !isMac),
                        onClick = { requestedTab = HamonTab.SETTINGS },
                    )
                    Separator()
                    Item(
                        "Quit Hamon",
                        shortcut = KeyShortcut(Key.Q, meta = isMac, ctrl = !isMac),
                        onClick = ::exitApplication,
                    )
                }
                Menu("View", mnemonic = 'V') {
                    Item(
                        "Pulse Dashboard",
                        shortcut = KeyShortcut(Key.One, meta = isMac, ctrl = !isMac),
                        onClick = { requestedTab = HamonTab.PULSE },
                    )
                    Separator()
                    RunStatusFilter.entries.forEach { filter ->
                        Item(
                            "Filter: ${filter.label}",
                            onClick = { viewModel.setStatusFilter(filter) },
                        )
                    }
                }
            }

            HamonApp(
                useDesktopRail = true,
                externalTab = requestedTab,
                onExternalTabHandled = { requestedTab = null },
                viewModel = viewModel,
            )
        }
    }
}

private fun loadAppWindowIcon(): BitmapPainter? {
    val stream = Thread.currentThread().contextClassLoader.getResourceAsStream("icon.png")
        ?: File("icon.png").takeIf { it.exists() }?.inputStream()
        ?: return null
    return stream.use { BitmapPainter(loadImageBitmap(it)) }
}
