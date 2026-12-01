package com.fahad.wijha.data.document

import android.net.Uri

interface DocumentStore {
    suspend fun readText(uri: Uri): String?

    suspend fun writeText(uri: Uri, text: String): Boolean
}
