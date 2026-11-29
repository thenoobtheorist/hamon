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

package com.thenoobtheorist.hamon.storage

import com.russhwolf.settings.Settings
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class HamonSettings(
    private val settings: Settings = Settings(),
) {
    private val json = Json { ignoreUnknownKeys = true }

    var githubPat: String
        get() = settings.getString(KEY_PAT, "")
        set(value) {
            settings.putString(KEY_PAT, value.trim())
        }

    var trackedRepos: List<String>
        get() {
            val raw = settings.getStringOrNull(KEY_REPOS) ?: return DEFAULT_REPOS
            return runCatching {
                json.decodeFromString<List<String>>(raw).filter { it.contains("/") }
            }.getOrDefault(DEFAULT_REPOS).ifEmpty { DEFAULT_REPOS }
        }
        set(value) {
            val normalized = value.map { it.trim() }
                .filter { it.matches(REPO_REGEX) }
                .distinct()
            settings.putString(KEY_REPOS, json.encodeToString(normalized))
        }

    var pollingIntervalSeconds: Int
        get() = settings.getInt(KEY_POLL_INTERVAL, DEFAULT_POLL_SECONDS).coerceIn(15, 300)
        set(value) {
            settings.putInt(KEY_POLL_INTERVAL, value.coerceIn(15, 300))
        }

    companion object {
        private const val KEY_PAT = "hamon_github_pat"
        private const val KEY_REPOS = "hamon_tracked_repos"
        private const val KEY_POLL_INTERVAL = "hamon_poll_interval_seconds"

        const val DEFAULT_POLL_SECONDS = 30
        val DEFAULT_REPOS = listOf("thenoobtheorist/TuxHop")
        val REPO_REGEX = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
    }
}
