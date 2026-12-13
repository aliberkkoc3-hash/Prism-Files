package com.prismfiles.app.backend

import java.io.File

object FileActions {
    fun createFolder(parentDir: File, folderName: String): Boolean {
        if (folderName.isBlank()) return false
        val newFolder = File(parentDir, folderName.trim())
        return if (!newFolder.exists()) newFolder.mkdirs() else false
    }

    fun renameFile(file: File, newName: String): Boolean {
        if (newName.isBlank()) return false
        val target = File(file.parentFile, newName.trim())
        return if (!target.exists()) file.renameTo(target) else false
    }

    fun deleteFile(file: File): Boolean {
        return if (file.isDirectory) {
            file.deleteRecursively()
        } else {
            file.delete()
        }
    }
}
