package com.prismfiles.app.backend

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

object ShizukuManager {
    var isShizukuEnabled: Boolean = false
    var lastError: String = ""

    fun checkAndRequestPermission(onResult: (Boolean) -> Unit) {
        try {
            if (!Shizuku.pingBinder()) {
                isShizukuEnabled = false
                onResult(false)
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                isShizukuEnabled = true
                onResult(true)
            } else {
                val listener = object : Shizuku.OnRequestPermissionResultListener {
                    override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                        Shizuku.removeRequestPermissionResultListener(this)
                        val granted = (grantResult == PackageManager.PERMISSION_GRANTED)
                        isShizukuEnabled = granted
                        onResult(granted)
                    }
                }
                Shizuku.addRequestPermissionResultListener(listener)
                Shizuku.requestPermission(1001)
            }
        } catch (e: Exception) {
            isShizukuEnabled = false
            onResult(false)
        }
    }

    fun listFilesWithShizuku(dir: File): List<RootFileItem>? {
        return try {
            val path = dir.absolutePath
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true

            val cmd = "ls -1 -F \"$path\""
            val process = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as ShizukuRemoteProcess

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val errReader = BufferedReader(InputStreamReader(process.errorStream))
            val items = mutableListOf<RootFileItem>()
            var line: String?

            while (reader.readLine().also { line = it } != null) {
                val raw = line!!.trim()
                if (raw.isEmpty()) continue
                val isDir = raw.endsWith("/")
                val cleanName = raw.trimEnd('/', '*', '@', '|')
                if (cleanName.isNotEmpty()) {
                    items.add(RootFileItem(file = File(dir, cleanName), isDir = isDir, isFromRoot = true))
                }
            }

            val exitCode = process.waitFor()
            if (exitCode == 0) {
                lastError = ""
                items.sortedWith(compareBy({ !it.isDir }, { it.file.name.lowercase() }))
            } else {
                lastError = errReader.readText().ifBlank { "Exit code: $exitCode" }
                null
            }
        } catch (e: Exception) {
            lastError = e.message ?: "Bilinmeyen hata"
            null
        }
    }
}
