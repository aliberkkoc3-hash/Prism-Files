package com.prismfiles.app.backend

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess
import java.io.File

object ClipboardManager {
    var clipboardFile by mutableStateOf<File?>(null)
    var isCutOperation by mutableStateOf(false)

    fun copy(file: File) {
        clipboardFile = file
        isCutOperation = false
    }

    fun cut(file: File) {
        clipboardFile = file
        isCutOperation = true
    }

    fun clear() {
        clipboardFile = null
        isCutOperation = false
    }

    fun paste(targetDir: File): Boolean {
        val source = clipboardFile ?: return false
        if (!source.exists() && !ShizukuManager.isShizukuEnabled && !RootManager.isRootEnabled) return false

        val dest = File(targetDir, source.name)
        if (source.absolutePath == dest.absolutePath) return false

        // 1. Önce standart Java/Kotlin yöntemiyle dene
        val standardSuccess = try {
            if (isCutOperation) {
                if (source.renameTo(dest)) {
                    true
                } else {
                    source.copyRecursively(dest, overwrite = true) && source.deleteRecursively()
                }
            } else {
                source.copyRecursively(dest, overwrite = true)
            }
        } catch (e: Exception) {
            false
        }

        if (standardSuccess) {
            if (isCutOperation) clear()
            return true
        }

        // 2. Normal yöntem yetki engeline takıldıysa Shizuku veya Root ile dene
        val opCmd = if (isCutOperation) "mv" else "cp -r"
        val shellCmd = "$opCmd \"${source.absolutePath}\" \"${dest.absolutePath}\""

        val shellSuccess = when {
            ShizukuManager.isShizukuEnabled -> runShizukuCmd(shellCmd)
            RootManager.isRootEnabled -> runRootCmd(shellCmd)
            else -> false
        }

        if (shellSuccess && isCutOperation) clear()
        return shellSuccess
    }

    private fun runShizukuCmd(cmd: String): Boolean {
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java
            )
            method.isAccessible = true
            val process = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as ShizukuRemoteProcess
            process.waitFor() == 0
        } catch (e: Exception) { false }
    }

    private fun runRootCmd(cmd: String): Boolean {
        return try {
            Runtime.getRuntime().exec(arrayOf("su", "-c", cmd)).waitFor() == 0
        } catch (e: Exception) { false }
    }
}
