package com.prismfiles.app.backend

import android.content.Context
import java.io.File

object MiniRootManager {
    fun getMiniRootDir(context: Context): File {
        val miniRoot = File(context.filesDir, "PrismMiniRoot")
        if (!miniRoot.exists()) {
            miniRoot.mkdirs()
            File(miniRoot, "Kasa").mkdirs()
            File(miniRoot, "Notlar").mkdirs()
            File(miniRoot, "Temp Geçici").mkdirs()

            val readme = File(miniRoot, "prism_info.txt")
            readme.writeText(
                "> PRISM_FILES MINI-ROOT SYSTEM\n" +
                "> Bu alan uygulamaya özel izole edilmiş kök dizindir.\n" +
                "> Buradaki dosyalar dışarıdan (Galeri vb.) görünmez."
            )
        }
        return miniRoot
    }
}
