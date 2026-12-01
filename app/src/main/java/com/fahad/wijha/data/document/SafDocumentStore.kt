package com.fahad.wijha.data.document

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.nio.charset.StandardCharsets
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val WRITE_MODE_TRUNCATE = "wt"

/** Reads and writes the locations file through the Storage Access Framework. */
@Singleton
class SafDocumentStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : DocumentStore {

    override suspend fun readText(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.readBytes().toString(StandardCharsets.UTF_8)
            }
        }.getOrNull()
    }

    override suspend fun writeText(uri: Uri, text: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(uri, WRITE_MODE_TRUNCATE)?.use { stream ->
                stream.write(text.toByteArray(StandardCharsets.UTF_8))
                true
            }
        }.getOrNull() == true
    }
}
