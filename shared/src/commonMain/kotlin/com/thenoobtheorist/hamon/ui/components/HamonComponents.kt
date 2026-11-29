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

package com.thenoobtheorist.hamon.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.thenoobtheorist.hamon.error.HamonError
import com.thenoobtheorist.hamon.ui.theme.HamonColors
import com.thenoobtheorist.hamon.ui.theme.HamonMonoStyles

@Composable
fun HamonRippleIndicator(
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!isActive) {
        Icon(
            imageVector = Icons.Default.Bolt,
            contentDescription = null,
            tint = HamonColors.TextMuted,
            modifier = modifier.size(18.dp),
        )
        return
    }

    val transition = rememberInfiniteTransition(label = "hamon_ripple")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(28.dp),
    ) {
        Canvas(modifier = Modifier.size(28.dp)) {
            val maxRadius = size.minDimension / 2f
            drawCircle(
                color = HamonColors.CrimsonPrimary.copy(alpha = (1f - pulse) * 0.7f),
                radius = maxRadius * (0.4f + 0.6f * pulse),
                style = Stroke(width = 2.dp.toPx()),
            )
            val pulse2 = (pulse + 0.5f) % 1f
            drawCircle(
                color = HamonColors.ElectricGold.copy(alpha = (1f - pulse2) * 0.5f),
                radius = maxRadius * (0.4f + 0.6f * pulse2),
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }
        Icon(
            imageVector = Icons.Default.Bolt,
            contentDescription = "Running",
            tint = HamonColors.ElectricGold,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
fun StatusPill(
    status: String,
    conclusion: String?,
    modifier: Modifier = Modifier,
) {
    val (label, color) = when {
        status == "in_progress" -> "RUNNING" to HamonColors.ElectricGold
        status == "queued" || status == "waiting" -> "QUEUED" to HamonColors.ElectricGold
        conclusion == "success" -> "SUCCESS" to HamonColors.EmeraldSuccess
        conclusion == "failure" || conclusion == "timed_out" -> "FAILED" to HamonColors.FailureRed
        conclusion == "cancelled" -> "CANCELLED" to HamonColors.CancelledGray
        conclusion == "skipped" -> "SKIPPED" to HamonColors.TextMuted
        else -> (conclusion ?: status).uppercase() to HamonColors.TextSecondary
    }

    val icon = when {
        status == "in_progress" -> Icons.Default.Bolt
        status == "queued" || status == "waiting" -> Icons.Default.HourglassTop
        conclusion == "success" -> Icons.Default.CheckCircle
        conclusion == "failure" || conclusion == "timed_out" -> Icons.Default.Error
        else -> Icons.Default.Cancel
    }

    Surface(
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = HamonMonoStyles.codeBadge,
                color = color,
            )
        }
    }
}

@Composable
fun HamonErrorBanner(
    error: HamonError,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = HamonColors.CrimsonDim.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, HamonColors.CrimsonPrimary),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .background(HamonColors.CrimsonPrimary, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = error.code,
                        style = HamonMonoStyles.codeBadge,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = error.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HamonColors.TextPrimary,
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss error",
                    tint = HamonColors.TextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

fun formatDurationIso(startedAt: String?, endedAt: String?): String {
    if (startedAt.isNullOrBlank() || endedAt.isNullOrBlank()) return "--:--"
    val startSec = parseIsoEpochSeconds(startedAt) ?: return "--:--"
    val endSec = parseIsoEpochSeconds(endedAt) ?: return "--:--"
    val diff = (endSec - startSec).coerceAtLeast(0L)
    val hrs = diff / 3600
    val mins = (diff % 3600) / 60
    val secs = diff % 60
    return if (hrs > 0) {
        "${hrs}h ${mins.toString().padStart(2, '0')}m"
    } else {
        "${mins}m ${secs.toString().padStart(2, '0')}s"
    }
}

fun formatByteSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> "${((gb * 10).toInt() / 10.0)} GB"
        mb >= 1.0 -> "${((mb * 10).toInt() / 10.0)} MB"
        kb >= 1.0 -> "${((kb * 10).toInt() / 10.0)} KB"
        else -> "$bytes B"
    }
}

private fun parseIsoEpochSeconds(iso: String): Long? {
    // Parses YYYY-MM-DDTHH:MM:SSZ without java.time dependency in commonMain
    val regex = Regex("""^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2}):(\d{2})""")
    val match = regex.find(iso) ?: return null
    val (y, m, d, h, min, s) = match.destructured.let {
        listOf(
            it.component1().toLong(),
            it.component2().toLong(),
            it.component3().toLong(),
            it.component4().toLong(),
            it.component5().toLong(),
            it.component6().toLong(),
        )
    }
    val days = daysSinceEpoch(y, m, d)
    return days * 86400L + h * 3600L + min * 60L + s
}

private fun daysSinceEpoch(year: Long, month: Long, day: Long): Long {
    var y = year
    var m = month
    if (m <= 2) {
        y -= 1
        m += 12
    }
    val era = if (y >= 0) y / 400 else (y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (m - 3) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
}
