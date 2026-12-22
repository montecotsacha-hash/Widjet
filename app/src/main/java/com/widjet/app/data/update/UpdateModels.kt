package com.widjet.app.data.update

data class UpdateInfo(
    val versionName: String,
    val tagName: String,
    val notes: String,
    val apkUrl: String,
    val apkSize: Long,
    val releaseUrl: String,
) {
    /** Résumé court des notes de version, lisible dans une boîte de dialogue. */
    fun cleanNotes(maxLines: Int = 5, maxChars: Int = 420): String {
        val text = notes.lineSequence()
            .map { it.trim() }
            .filter {
                it.isNotEmpty() &&
                    !it.startsWith("![") &&
                    !it.startsWith("#") &&
                    !it.startsWith(">") &&
                    !it.startsWith("---")
            }
            .map { line ->
                line.replace("**", "")
                    .removePrefix("- ")
                    .removePrefix("* ")
                    .replace(Regex("\\[([^]]+)]\\([^)]+\\)"), "$1")
            }
            .take(maxLines)
            .joinToString("\n")
        return if (text.length > maxChars) text.take(maxChars).trimEnd() + "…" else text
    }
}

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Error(val message: String) : UpdateUiState
    data class Available(val info: UpdateInfo) : UpdateUiState
    data class Downloading(val info: UpdateInfo, val progress: Int?) : UpdateUiState
    data class Installing(val info: UpdateInfo) : UpdateUiState
    data class NeedsPermission(val info: UpdateInfo) : UpdateUiState
    data class Failed(val info: UpdateInfo?, val message: String) : UpdateUiState
    data class Installed(val versionName: String) : UpdateUiState
}
