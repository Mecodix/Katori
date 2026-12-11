package com.katori.ifct.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Zero-dependency Storage Access Framework (SAF) auto-backup service.
 * Writes and restores `katori_backup.json` directly inside any user-selected folder
 * with persistent URI permission — works completely offline with zero OAuth setup.
 */
object LocalFolderBackupService {
    private const val BACKUP_FILENAME = "niva_backup.json"
    private const val LEGACY_BACKUP_FILENAME = "katori_backup.json"

    fun extractFolderDisplayName(treeUri: Uri): String {
        val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull().orEmpty()
        val afterColon = docId.substringAfter(':', docId).trim('/')
        if (afterColon.isBlank()) return "Selected Folder"
        return afterColon.substringAfterLast('/').ifBlank { "Selected Folder" }
    }

    private fun findBackupDocUri(context: Context, treeUri: Uri): Uri? {
        val treeDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return null
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME
        )
        return runCatching {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                var legacyId: String? = null
                while (cursor.moveToNext()) {
                    val id = cursor.getString(0) ?: continue
                    val name = cursor.getString(1) ?: continue
                    if (name.equals(BACKUP_FILENAME, ignoreCase = true)) {
                        return@use DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
                    }
                    if (name.equals(LEGACY_BACKUP_FILENAME, ignoreCase = true)) {
                        legacyId = id
                    }
                }
                legacyId?.let { DocumentsContract.buildDocumentUriUsingTree(treeUri, it) }
            }
        }.getOrNull()
    }

    suspend fun writeBackup(context: Context, treeUri: Uri, backupJson: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val targetUri = findBackupDocUri(context, treeUri) ?: run {
                val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
                val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
                DocumentsContract.createDocument(resolver, parentDocUri, "application/json", BACKUP_FILENAME)
            } ?: return@runCatching false

            resolver.openOutputStream(targetUri, "wt")?.use { out ->
                out.write(backupJson.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: return@runCatching false
            true
        }.getOrDefault(false)
    }

    suspend fun readBackup(context: Context, treeUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val targetUri = findBackupDocUri(context, treeUri) ?: return@runCatching null
            context.contentResolver.openInputStream(targetUri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull()
    }
}
