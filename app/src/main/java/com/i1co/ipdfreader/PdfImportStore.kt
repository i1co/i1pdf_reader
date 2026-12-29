package com.i1co.ipdfreader

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.security.MessageDigest

/**
 * Copies a PDF received from another app into IPDF reader's private storage.
 *
 * External apps commonly grant a temporary read permission for their content:// URI.
 * A private copy means that the recent-file list can reopen the document after the
 * source app revokes that temporary grant or IPDF reader is restarted.
 */
object PdfImportStore {
    fun copyIntoAppStorage(context: Context, sourceUri: Uri): Uri {
        val folder = File(context.filesDir, "pdf_imports")
        if (!folder.exists() && !folder.mkdirs()) {
            throw IOException("Không tạo được thư mục lưu PDF")
        }

        val key = sha256(sourceUri.toString()).take(24)
        val target = File(folder, "$key.pdf")
        val temp = File(folder, "$key.part")

        try {
            val input = context.contentResolver.openInputStream(sourceUri)
                ?: throw IOException("Ứng dụng nguồn không cấp quyền đọc tệp PDF")

            input.use { source ->
                temp.outputStream().use { destination ->
                    source.copyTo(destination)
                }
            }

            if (!temp.exists() || temp.length() == 0L) {
                throw IOException("Tệp PDF nhận được bị rỗng hoặc không đọc được")
            }

            if (target.exists() && !target.delete()) {
                throw IOException("Không thể cập nhật bản PDF đã nhập")
            }
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }

            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                target
            )
        } catch (error: Exception) {
            temp.delete()
            throw error
        }
    }

    private fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
