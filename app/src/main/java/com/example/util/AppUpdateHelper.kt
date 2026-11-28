package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.DefaultCatalog
import com.example.data.model.StoreSettings
import com.example.data.model.compareSemanticVersions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val isUpdateAvailable: Boolean,
    val latestVersionName: String,
    val latestVersionCode: Long,
    val releaseNotes: String,
    val downloadUrl: String,
    val isForceUpdate: Boolean,
    val source: String
)

object AppUpdateHelper {
    private const val PLACEHOLDER_REPO = "bazar-korun/app"

    fun extractGitHubOwnerRepo(downloadUrl: String): String? {
        val trimmed = downloadUrl.trim()
        if (!trimmed.startsWith("https://github.com/", ignoreCase = true) &&
            !trimmed.startsWith("http://github.com/", ignoreCase = true)
        ) {
            return null
        }
        val path = trimmed
            .substringAfter("github.com/")
            .trim('/')
        val segments = path.split('/').filter { it.isNotBlank() }
        if (segments.size < 2) return null
        val ownerRepo = "${segments[0]}/${segments[1]}"
        if (ownerRepo.equals(PLACEHOLDER_REPO, ignoreCase = true)) return null
        return ownerRepo
    }

    fun resolveFromStoreSettings(
        storeSettings: StoreSettings,
        currentVersionCode: Long,
        currentVersionName: String
    ): AppUpdateInfo {
        val url = storeSettings.appDownloadUrl.ifBlank { DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL }
        val available = storeSettings.hasAppUpdate(currentVersionCode, currentVersionName)
        return AppUpdateInfo(
            isUpdateAvailable = available,
            latestVersionName = storeSettings.latestVersionName.ifBlank { currentVersionName },
            latestVersionCode = storeSettings.latestVersionCode.coerceAtLeast(currentVersionCode),
            releaseNotes = storeSettings.updateReleaseNotes,
            downloadUrl = url,
            isForceUpdate = storeSettings.forceUpdate,
            source = "store"
        )
    }

    suspend fun checkGitHubReleaseUpdate(
        downloadUrl: String,
        currentVersionCode: Long,
        currentVersionName: String
    ): AppUpdateInfo? = withContext(Dispatchers.IO) {
        val ownerRepo = extractGitHubOwnerRepo(downloadUrl) ?: return@withContext null
        runCatching {
            val apiUrl = URL("https://api.github.com/repos/$ownerRepo/releases/latest")
            val conn = (apiUrl.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "BazarKorun-Android")
            }
            try {
                if (conn.responseCode !in 200..299) return@withContext null
                val bodyText = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(bodyText)
                val tag = json.optString("tag_name", "").trim()
                val releaseName = json.optString("name", tag).trim()
                val notes = json.optString("body", "").trim().take(500)
                val cleanTag = tag.removePrefix("v").removePrefix("V")
                    .ifBlank { releaseName.removePrefix("v").removePrefix("V") }

                var apkUrl = downloadUrl.ifBlank { DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL }
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        val browserUrl = asset.optString("browser_download_url", "")
                        if (name.endsWith(".apk", ignoreCase = true) && browserUrl.startsWith("https://")) {
                            apkUrl = browserUrl
                            break
                        }
                    }
                }

                val isNewerByTag = cleanTag.isNotBlank() &&
                    compareSemanticVersions(cleanTag, currentVersionName) > 0
                if (!isNewerByTag) return@withContext null

                AppUpdateInfo(
                    isUpdateAvailable = true,
                    latestVersionName = cleanTag,
                    latestVersionCode = currentVersionCode + 1,
                    releaseNotes = notes,
                    downloadUrl = apkUrl,
                    isForceUpdate = false,
                    source = "github"
                )
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    fun mergeUpdateInfo(
        storeInfo: AppUpdateInfo,
        githubInfo: AppUpdateInfo?
    ): AppUpdateInfo {
        if (githubInfo != null && githubInfo.isUpdateAvailable) {
            return if (!storeInfo.isUpdateAvailable) {
                githubInfo
            } else {
                storeInfo.copy(
                    releaseNotes = storeInfo.releaseNotes.ifBlank { githubInfo.releaseNotes },
                    downloadUrl = storeInfo.downloadUrl.ifBlank { githubInfo.downloadUrl }
                )
            }
        }
        return storeInfo
    }

    fun openUpdateDownload(context: Context, url: String): Boolean {
        val target = url.trim().ifBlank { DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL }
        if (!target.startsWith("https://") && !target.startsWith("http://")) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
