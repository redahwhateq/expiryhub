package com.expiryhub.app.data.photo

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

class PhotoStorage @Inject constructor(@ApplicationContext private val context: Context) {
    suspend fun copyToPrivateStorage(uri: Uri, itemId: String): String = withContext(Dispatchers.IO) {
        val directory = File(context.filesDir, "item_photos").apply { mkdirs() }
        val destination = File(directory, "$itemId.img")
        context.contentResolver.openInputStream(uri)?.use { input -> destination.outputStream().use(input::copyTo) }
            ?: error("Cannot read selected photo")
        destination.absolutePath
    }

    suspend fun delete(path: String?) = withContext(Dispatchers.IO) {
        path?.let(::File)?.takeIf { it.parentFile?.name == "item_photos" }?.delete()
    }
    suspend fun deleteAll() = withContext(Dispatchers.IO) {
        File(context.filesDir, "item_photos").deleteRecursively()
    }
}
