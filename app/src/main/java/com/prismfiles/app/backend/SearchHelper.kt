package com.prismfiles.app.backend

import com.prismfiles.app.states.SortOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object SearchHelper {
    fun filterFiles(
        dir: File,
        query: String,
        sortOption: SortOption = SortOption.NAME_ASC
    ): List<RootFileItem>? {
        val rawList = dir.listFiles()
        val items: List<RootFileItem> = when {
            rawList != null -> rawList.map { RootFileItem(file = it, isDir = it.isDirectory, isFromRoot = false) }
            RootManager.isRootEnabled -> RootManager.listFilesWithRoot(dir) ?: return null
            ShizukuManager.isShizukuEnabled -> ShizukuManager.listFilesWithShizuku(dir) ?: return null
            else -> return null
        }

        val filtered = if (query.isBlank()) {
            items
        } else {
            items.filter { it.file.name.contains(query.trim(), ignoreCase = true) }
        }

        val comparator: Comparator<RootFileItem> = when (sortOption) {
            SortOption.NAME_ASC -> compareBy({ !it.isDir }, { it.file.name.lowercase() })
            SortOption.NAME_DESC -> compareBy<RootFileItem> { !it.isDir }.thenByDescending { it.file.name.lowercase() }
            SortOption.SIZE_DESC -> compareBy<RootFileItem> { !it.isDir }.thenByDescending { it.file.length() }
            SortOption.DATE_DESC -> compareBy<RootFileItem> { !it.isDir }.thenByDescending { it.file.lastModified() }
        }

        return filtered.sortedWith(comparator)
    }

    suspend fun searchGlobal(rootDir: File, query: String): List<File> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val results = mutableListOf<File>()
        val cleanQuery = query.trim()

        fun scan(dir: File) {
            if (results.size >= 100) return
            val children = dir.listFiles() ?: return
            for (file in children) {
                if (file.name.equals("Android", ignoreCase = true) || file.name.startsWith(".")) continue
                if (file.name.contains(cleanQuery, ignoreCase = true)) {
                    results.add(file)
                }
                if (file.isDirectory) scan(file)
            }
        }
        scan(rootDir)
        results.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
    }
}
