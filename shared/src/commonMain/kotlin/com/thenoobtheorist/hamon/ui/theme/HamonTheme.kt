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

package com.thenoobtheorist.hamon.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object HamonColors {
    val ObsidianVoid = Color(0xFF0A0A0D)
    val ObsidianSurface = Color(0xFF121218)
    val ObsidianElevated = Color(0xFF1A1A24)
    val ObsidianBorder = Color(0xFF282836)

    val CrimsonPrimary = Color(0xFFDC143C)
    val CrimsonDim = Color(0xFF8C0D26)
    val ElectricGold = Color(0xFFFFB800)
    val ElectricGoldDim = Color(0xFF4D3800)

    val EmeraldSuccess = Color(0xFF00E676)
    val FailureRed = Color(0xFFFF3B5C)
    val CancelledGray = Color(0xFF8E8E9E)

    val TextPrimary = Color(0xFFF4F4F8)
    val TextSecondary = Color(0xFFA2A2B5)
    val TextMuted = Color(0xFF6B6B7E)
}

private val HamonDarkColorScheme = darkColorScheme(
    primary = HamonColors.CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = HamonColors.CrimsonDim,
    onPrimaryContainer = Color.White,
    secondary = HamonColors.ElectricGold,
    onSecondary = HamonColors.ObsidianVoid,
    secondaryContainer = HamonColors.ElectricGoldDim,
    onSecondaryContainer = HamonColors.ElectricGold,
    background = HamonColors.ObsidianVoid,
    onBackground = HamonColors.TextPrimary,
    surface = HamonColors.ObsidianSurface,
    onSurface = HamonColors.TextPrimary,
    surfaceVariant = HamonColors.ObsidianElevated,
    onSurfaceVariant = HamonColors.TextSecondary,
    outline = HamonColors.ObsidianBorder,
    error = HamonColors.FailureRed,
    onError = Color.White,
)

object HamonMonoStyles {
    val codeBadge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.5.sp,
    )
    val shaAndDuration = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.2.sp,
    )
}

private val HamonTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
    ),
)

@Composable
fun HamonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HamonDarkColorScheme,
        typography = HamonTypography,
        content = content,
    )
}
