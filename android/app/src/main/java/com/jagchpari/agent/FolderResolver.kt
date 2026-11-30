package com.jagchpari.agent

import androidx.documentfile.provider.DocumentFile

object FolderResolver {

    fun findFolder(
        root: DocumentFile,
        folderName: String
    ): DocumentFile? {
        if (!root.exists() || !root.canRead()) return null

        val wanted = folderName.trim()
        if (wanted.isBlank()) return null

        fun search(directory: DocumentFile, depth: Int): DocumentFile? {
            if (depth > 12) return null

            val children = try {
                directory.listFiles()
            } catch (_: Exception) {
                return null
            }

            for (child in children) {
                if (!child.isDirectory) continue

                if (child.name?.equals(wanted, ignoreCase = true) == true) {
                    return child
                }

                val result = search(child, depth + 1)
                if (result != null) return result
            }

            return null
        }

        if (root.name?.equals(wanted, ignoreCase = true) == true) {
            return root
        }

        return search(root, 0)
    }

    fun findVideo(
        folder: DocumentFile,
        videoName: String
    ): DocumentFile? {
        if (!folder.exists() || !folder.canRead()) return null

        val wanted = videoName.trim()
        if (wanted.isBlank()) return null

        return try {
            folder.listFiles().firstOrNull { file ->
                file.isFile &&
                file.canRead() &&
                file.name?.equals(wanted, ignoreCase = true) == true
            }
        } catch (_: Exception) {
            null
        }
    }
}
