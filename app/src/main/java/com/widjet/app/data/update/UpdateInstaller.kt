package com.widjet.app.data.update

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import com.widjet.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

/** Télécharge l'APK d'une release et le fait installer par Android, sans quitter Widjet. */
object UpdateInstaller {

    private const val APK_FILE = "widjet-update.apk"
    private const val BUFFER_SIZE = 64 * 1024

    sealed interface InstallEvent {
        data object None : InstallEvent
        data object NeedsPermission : InstallEvent
        data class Failed(val message: String) : InstallEvent
        data class Success(val versionName: String?) : InstallEvent
    }

    private val _events = MutableStateFlow<InstallEvent>(InstallEvent.None)
    val events: StateFlow<InstallEvent> = _events.asStateFlow()

    private var pendingVersionName: String? = null

    fun reset() {
        _events.value = InstallEvent.None
    }

    internal fun notifySuccess(versionName: String? = pendingVersionName) {
        _events.value = InstallEvent.Success(versionName)
    }

    internal fun notifyFailed(message: String) {
        _events.value = InstallEvent.Failed(message)
    }

    suspend fun download(
        context: Context,
        info: UpdateInfo,
        onProgress: (Int?) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val target = File(dir, APK_FILE)
            val temp = File(dir, "download.tmp")
            if (temp.exists()) temp.delete()
            if (target.exists()) target.delete()

            onProgress(0)
            val connection = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/octet-stream")
                setRequestProperty("User-Agent", "Widjet-Android/${BuildConfig.VERSION_NAME}")
            }
            try {
                val code = connection.responseCode
                if (code !in 200..299) error("Téléchargement impossible (code $code).")
                val total = connection.contentLengthLong.takeIf { it > 0 } ?: info.apkSize

                connection.inputStream.use { input ->
                    temp.outputStream().use { output ->
                        val buffer = ByteArray(BUFFER_SIZE)
                        var done = 0L
                        var lastPercent = -1
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            done += read
                            if (total > 0) {
                                val percent = ((done * 100) / total).toInt().coerceIn(0, 100)
                                if (percent != lastPercent) {
                                    lastPercent = percent
                                    onProgress(percent)
                                }
                            }
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }

            if (temp.length() <= 0L) error("Le fichier téléchargé est vide.")
            if (info.apkSize > 0 && temp.length() != info.apkSize) error("Le téléchargement est incomplet.")

            verifyApk(context, temp)

            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
            onProgress(100)
            target
        }
    }

    private fun verifyApk(context: Context, file: File) {
        val packageManager = context.packageManager
        val archive = packageManager.getPackageArchiveInfo(file.absolutePath, signingFlags())
            ?: error("Le fichier téléchargé n'est pas une application valide.")
        if (archive.packageName != context.packageName) {
            error("Le fichier téléchargé ne correspond pas à Kadrel.")
        }

        val remoteVersion = if (Build.VERSION.SDK_INT >= 28) archive.longVersionCode else @Suppress("DEPRECATION") archive.versionCode.toLong()
        val currentInfo = currentPackageInfo(packageManager)
        val currentVersion = if (Build.VERSION.SDK_INT >= 28) currentInfo.longVersionCode else @Suppress("DEPRECATION") currentInfo.versionCode.toLong()
        if (remoteVersion <= currentVersion) {
            error("Cette version est déjà installée.")
        }

        val archiveDigests = signingDigests(archive)
        val currentDigests = signingDigests(currentInfo)
        if (currentDigests.isEmpty() || archiveDigests != currentDigests) {
            error("Cette mise à jour n'est pas signée par le même développeur.")
        }
    }

    private fun currentPackageInfo(packageManager: PackageManager): PackageInfo =
        if (Build.VERSION.SDK_INT >= 28) {
            packageManager.getPackageInfo(
                BuildConfig.APPLICATION_ID,
                PackageManager.GET_SIGNING_CERTIFICATES,
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(BuildConfig.APPLICATION_ID, PackageManager.GET_SIGNATURES)
        }

    private fun signingFlags(): Int =
        if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES

    private fun signingDigests(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        }
        return signatures?.map { signature ->
            MessageDigest.getInstance("SHA-256")
                .digest(signature.toByteArray())
                .joinToString("") { "%02x".format(it) }
        }?.toSet().orEmpty()
    }

    /** Ouvre une session d'installation Android. Le résultat arrive dans [UpdateInstallReceiver]. */
    suspend fun install(context: Context, file: File, versionName: String) = withContext(Dispatchers.IO) {
        pendingVersionName = versionName
        try {
            val installer = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setSize(file.length())
            }
            val sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                session.openWrite("base.apk", 0, file.length()).use { output ->
                    file.inputStream().use { input -> input.copyTo(output) }
                    session.fsync(output)
                }
                val statusIntent = Intent(context, UpdateInstallReceiver::class.java)
                    .setAction(UpdateInstallReceiver.ACTION_INSTALL_STATUS)
                    .putExtra(UpdateInstallReceiver.EXTRA_VERSION, versionName)
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                val pendingIntent = PendingIntent.getBroadcast(context, sessionId, statusIntent, flags)
                session.commit(pendingIntent.intentSender)
            }
            _events.value = InstallEvent.None
        } catch (e: SecurityException) {
            _events.value = InstallEvent.NeedsPermission
        } catch (e: Exception) {
            _events.value = InstallEvent.Failed(e.message ?: "L'installation a échoué.")
        }
    }
}
