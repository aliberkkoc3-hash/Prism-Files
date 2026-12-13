package com.prismfiles.app.backend

import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

data class RootFileItem(
    val file: File,
    val isDir: Boolean,
    val isFromRoot: Boolean = false
)

object RootManager {
    var isRootEnabled: Boolean = false

    fun checkAndRequestRoot(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val exitCode = process.waitFor()
            isRootEnabled = (exitCode == 0)
            isRootEnabled
        } catch (e: Exception) {
            isRootEnabled = false
            false
        }
    }

    fun listFilesWithRoot(dir: File): List<RootFileItem>? {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "ls -1 -p \"${dir.absolutePath}\""))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val items = mutableListOf<RootFileItem>()
            var line: String?

            while (reader.readLine().also { line = it } != null) {
                val cleanName = line!!.trim()
                if (cleanName.isEmpty()) continue
                val isDirectory = cleanName.endsWith("/")
                val finalName = if (isDirectory) cleanName.dropLast(1) else cleanName
                items.add(
                    RootFileItem(
                        file = File(dir, finalName),
                        isDir = isDirectory,
                        isFromRoot = true
                    )
                )
            }
            val exitCode = process.waitFor()
            if (exitCode == 0) {
                items.sortedWith(compareBy({ !it.isDir }, { it.file.name.lowercase() }))
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
