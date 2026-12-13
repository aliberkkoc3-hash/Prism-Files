package com.prismfiles.app.backend

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class ZipItemInfo(
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long
)

object ZipManager {

    fun listZipContents(zipFile: File): List<ZipItemInfo> {
        return try {
            val list = mutableListOf<ZipItemInfo>()
            ZipFile(zipFile).use { zf ->
                val entries = zf.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    list.add(
                        ZipItemInfo(
                            name = entry.name.trimEnd('/'),
                            isDirectory = entry.isDirectory,
                            sizeBytes = entry.size.coerceAtLeast(0L)
                        )
                    )
                }
            }
            list.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun compressToZip(sourceFile: File): Boolean {
        return try {
            val zipFile = File(sourceFile.parentFile, "${sourceFile.nameWithoutExtension}.zip")
            if (zipFile.exists()) return false

            ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zos ->
                zipRecursive(sourceFile, sourceFile.name, zos)
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun zipRecursive(fileToZip: File, fileName: String, zos: ZipOutputStream) {
        if (fileToZip.isDirectory) {
            val folderName = if (fileName.endsWith("/")) fileName else "$fileName/"
            zos.putNextEntry(ZipEntry(folderName))
            zos.closeEntry()
            fileToZip.listFiles()?.forEach { childFile ->
                zipRecursive(childFile, "$folderName${childFile.name}", zos)
            }
        } else {
            FileInputStream(fileToZip).use { fis ->
                BufferedInputStream(fis).use { bis ->
                    zos.putNextEntry(ZipEntry(fileName))
                    bis.copyTo(zos, 4096)
                    zos.closeEntry()
                }
            }
        }
    }

    fun extractZip(zipFile: File): Boolean {
        return try {
            val targetDir = File(zipFile.parentFile, zipFile.nameWithoutExtension)
            if (!targetDir.exists()) targetDir.mkdirs()

            ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
                var entry: ZipEntry?
                while (zis.nextEntry.also { entry = it } != null) {
                    val currentEntry = entry!!
                    val newFile = File(targetDir, currentEntry.name)
                    if (!newFile.canonicalPath.startsWith(targetDir.canonicalPath)) continue

                    if (currentEntry.isDirectory) {
                        newFile.mkdirs()
                    } else {
                        newFile.parentFile?.mkdirs()
                        BufferedOutputStream(FileOutputStream(newFile)).use { bos ->
                            zis.copyTo(bos, 4096)
                        }
                    }
                    zis.closeEntry()
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
