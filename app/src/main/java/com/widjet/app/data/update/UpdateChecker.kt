package com.widjet.app.data.update

import com.widjet.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Lit la dernière release GitHub de Widjet et compare sa version avec celle de l'application. */
object UpdateChecker {

    private const val LATEST_URL = "https://api.github.com/repos/montecotsacha-hash/Widjet/releases/latest"

    suspend fun fetchLatest(): Result<UpdateInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(LATEST_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 12_000
                readTimeout = 15_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Kadrel-Android/${BuildConfig.VERSION_NAME}")
            }
            try {
                val code = connection.responseCode
                if (code !in 200..299) error("GitHub a répondu avec le code $code.")
                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                parse(body)
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun parse(json: String): UpdateInfo {
        val root = JSONObject(json)
        val tag = root.optString("tag_name").trim()
        val version = tag.removePrefix("v").substringBefore("-")
        if (version.isBlank()) error("Version introuvable dans la release.")

        val assets = root.optJSONArray("assets")
        var apkUrl = ""
        var apkSize = 0L
        if (assets != null) {
            for (index in 0 until assets.length()) {
                val asset = assets.optJSONObject(index) ?: continue
                val name = asset.optString("name")
                if (!name.endsWith(".apk", ignoreCase = true)) continue
                apkUrl = asset.optString("browser_download_url")
                apkSize = asset.optLong("size")
                if (name.startsWith("Kadrel", ignoreCase = true)) break
            }
        }
        if (apkUrl.isBlank()) error("Aucun APK n'est joint à la dernière release.")

        return UpdateInfo(
            versionName = version,
            tagName = tag,
            notes = root.optString("body"),
            apkUrl = apkUrl,
            apkSize = apkSize,
            releaseUrl = root.optString("html_url"),
        )
    }

    /** Vrai si [remote] est une version plus récente que [current] (comparaison numérique simple). */
    fun isNewer(remote: String, current: String): Boolean {
        fun parts(version: String): List<Int> =
            version.trim().removePrefix("v").substringBefore("-").split(".")
                .map { it.toIntOrNull() ?: 0 }

        val a = parts(remote)
        val b = parts(current)
        for (index in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(index) { 0 }
            val y = b.getOrElse(index) { 0 }
            if (x != y) return x > y
        }
        return false
    }
}
