package com.jagchpari.agent

import androidx.documentfile.provider.DocumentFile
import java.util.ArrayDeque

enum class FileCategory {
    DIRECTORY, VIDEO, IMAGE, AUDIO, DOCUMENT, OTHER
}

data class FolderMatch(
    val folder: DocumentFile,
    val relativePath: String
)

data class FolderSearchReport(
    val matches: List<FolderMatch>,
    val inaccessiblePaths: List<String>,
    val directoriesVisited: Int,
    val depthLimitReached: Boolean
)

data class FileItem(
    val file: DocumentFile,
    val name: String,
    val relativePath: String,
    val category: FileCategory,
    val mimeType: String?,
    val sizeBytes: Long
)

data class FolderContentsReport(
    val folderName: String,
    val folders: List<FileItem>,
    val videos: List<FileItem>,
    val images: List<FileItem>,
    val audio: List<FileItem>,
    val documents: List<FileItem>,
    val other: List<FileItem>,
    val inaccessiblePaths: List<String>
)

object FolderResolver {

    private data class DirectoryNode(
        val directory: DocumentFile,
        val path: String,
        val depth: Int
    )

    private val videoExtensions = setOf(
        "mp4", "mkv", "mov", "3gp", "webm", "m4v",
        "avi", "mpeg", "mpg", "ts", "mts", "m2ts",
        "flv", "wmv", "ogv", "3g2"
    )

    private val imageExtensions = setOf(
        "jpg", "jpeg", "png", "gif", "webp", "bmp",
        "heic", "heif", "tif", "tiff", "svg", "raw", "dng"
    )

    private val audioExtensions = setOf(
        "mp3", "m4a", "aac", "wav", "ogg", "opus",
        "flac", "amr", "wma", "mid", "midi"
    )

    private val documentExtensions = setOf(
        "pdf", "doc", "docx", "xls", "xlsx", "ppt",
        "pptx", "txt", "rtf", "csv", "md", "json",
        "xml", "zip", "rar", "7z"
    )

    /**
     * Searches for every exact folder-name match inside the authorized tree.
     * Returns all matches so duplicate names are never silently confused.
     */
    fun searchFolders(
        root: DocumentFile,
        folderName: String,
        maxDepth: Int = 64
    ): FolderSearchReport {
        val wanted = folderName.trim()

        if (wanted.isBlank() || maxDepth < 0) {
            return FolderSearchReport(emptyList(), emptyList(), 0, false)
        }

        val matches = mutableListOf<FolderMatch>()
        val inaccessible = mutableListOf<String>()
        val visited = mutableSetOf<String>()
        val pending = ArrayDeque<DirectoryNode>()

        var directoriesVisited = 0
        var depthLimitReached = false

        try {
            if (!root.exists() || !root.canRead()) {
                return FolderSearchReport(
                    emptyList(),
                    listOf(root.name ?: "اصلي فولډر"),
                    0,
                    false
                )
            }

            val rootName = root.name ?: "Root"
            val rootPath = rootName

            if (rootName.equals(wanted, ignoreCase = true)) {
                matches.add(FolderMatch(root, rootPath))
            }

            pending.addLast(DirectoryNode(root, rootPath, 0))
            visited.add(root.uri.toString())

            while (pending.isNotEmpty()) {
                val node = pending.removeLast()
                directoriesVisited++

                val children = try {
                    node.directory.listFiles()
                } catch (_: Exception) {
                    inaccessible.add(node.path)
                    continue
                }

                for (child in children) {
                    try {
                        if (!child.isDirectory) continue

                        val name = child.name ?: "Unnamed folder"
                        val childPath = "${node.path}/$name"

                        if (name.equals(wanted, ignoreCase = true)) {
                            matches.add(FolderMatch(child, childPath))
                        }

                        val childUri = child.uri.toString()
                        if (!visited.add(childUri)) continue

                        if (node.depth >= maxDepth) {
                            depthLimitReached = true
                            continue
                        }

                        if (!child.canRead()) {
                            inaccessible.add(childPath)
                            continue
                        }

                        pending.addLast(
                            DirectoryNode(child, childPath, node.depth + 1)
                        )
                    } catch (_: Exception) {
                        inaccessible.add(node.path)
                    }
                }
            }
        } catch (_: Exception) {
            inaccessible.add(root.name ?: "اصلي فولډر")
        }

        return FolderSearchReport(
            matches = matches.distinctBy { it.folder.uri.toString() },
            inaccessiblePaths = inaccessible.distinct(),
            directoriesVisited = directoriesVisited,
            depthLimitReached = depthLimitReached
        )
    }

    /**
     * Backward-compatible helper.
     * Returns a folder only when exactly one matching folder exists.
     * Returns null for missing or ambiguous matches.
     */
    fun findFolder(
        root: DocumentFile,
        folderName: String
    ): DocumentFile? {
        return searchFolders(root, folderName).matches.singleOrNull()?.folder
    }

    /**
     * Lists only the direct contents of the supplied folder.
     * It never enters child folders.
     */
    fun listDirectContents(
        folder: DocumentFile
    ): FolderContentsReport {
        val folders = mutableListOf<FileItem>()
        val videos = mutableListOf<FileItem>()
        val images = mutableListOf<FileItem>()
        val audio = mutableListOf<FileItem>()
        val documents = mutableListOf<FileItem>()
        val other = mutableListOf<FileItem>()
        val inaccessible = mutableListOf<String>()

        val folderName = folder.name ?: "Unnamed folder"

        try {
            if (!folder.exists() || !folder.canRead()) {
                return FolderContentsReport(
                    folderName,
                    folders,
                    videos,
                    images,
                    audio,
                    documents,
                    other,
                    listOf(folderName)
                )
            }

            val children = try {
                folder.listFiles()
            } catch (_: Exception) {
                inaccessible.add(folderName)
                emptyArray()
            }

            for (child in children) {
                try {
                    val name = child.name ?: "Unnamed file"
                    val path = "$folderName/$name"

                    if (!child.canRead()) {
                        inaccessible.add(path)
                        continue
                    }

                    val category = if (child.isDirectory) {
                        FileCategory.DIRECTORY
                    } else {
                        classify(child)
                    }

                    val item = FileItem(
                        file = child,
                        name = name,
                        relativePath = path,
                        category = category,
                        mimeType = child.type,
                        sizeBytes = if (child.isFile) child.length() else 0L
                    )

                    when (category) {
                        FileCategory.DIRECTORY -> folders.add(item)
                        FileCategory.VIDEO -> videos.add(item)
                        FileCategory.IMAGE -> images.add(item)
                        FileCategory.AUDIO -> audio.add(item)
                        FileCategory.DOCUMENT -> documents.add(item)
                        FileCategory.OTHER -> other.add(item)
                    }
                } catch (_: Exception) {
                    inaccessible.add(folderName)
                }
            }
        } catch (_: Exception) {
            inaccessible.add(folderName)
        }

        val sorter: (FileItem) -> String = { it.name.lowercase() }

        return FolderContentsReport(
            folderName = folderName,
            folders = folders.sortedBy(sorter),
            videos = videos.sortedBy(sorter),
            images = images.sortedBy(sorter),
            audio = audio.sortedBy(sorter),
            documents = documents.sortedBy(sorter),
            other = other.sortedBy(sorter),
            inaccessiblePaths = inaccessible.distinct()
        )
    }

    /**
     * Finds an exact video filename among direct children only.
     * Returns null if no unique match exists.
     */
    fun findVideo(
        folder: DocumentFile,
        videoName: String
    ): DocumentFile? {
        val wanted = videoName.trim()
        if (wanted.isBlank() || !folder.exists() || !folder.canRead()) {
            return null
        }

        return try {
            folder.listFiles()
                .filter { file ->
                    file.isFile &&
                    file.canRead() &&
                    classify(file) == FileCategory.VIDEO &&
                    file.name?.equals(wanted, ignoreCase = true) == true
                }
                .singleOrNull()
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Finds exact filename matches.
     * Recursive searching is disabled unless explicitly requested.
     */
    fun findFilesByName(
        folder: DocumentFile,
        fileName: String,
        recursive: Boolean = false,
        maxDepth: Int = 64
    ): List<FileItem> {
        val wanted = fileName.trim()
        if (wanted.isBlank() || !folder.exists() || !folder.canRead()) {
            return emptyList()
        }

        val results = mutableListOf<FileItem>()
        val pending = ArrayDeque<DirectoryNode>()
        val visited = mutableSetOf<String>()

        val rootName = folder.name ?: "Root"
        pending.addLast(DirectoryNode(folder, rootName, 0))
        visited.add(folder.uri.toString())

        while (pending.isNotEmpty()) {
            val node = pending.removeLast()

            val children = try {
                node.directory.listFiles()
            } catch (_: Exception) {
                continue
            }

            for (child in children) {
                try {
                    val name = child.name ?: continue
                    val path = "${node.path}/$name"

                    if (child.isDirectory) {
                        if (recursive && node.depth < maxDepth &&
                            child.canRead() &&
                            visited.add(child.uri.toString())
                        ) {
                            pending.addLast(
                                DirectoryNode(child, path, node.depth + 1)
                            )
                        }
                    } else if (
                        child.canRead() &&
                        name.equals(wanted, ignoreCase = true)
                    ) {
                        results.add(
                            FileItem(
                                file = child,
                                name = name,
                                relativePath = path,
                                category = classify(child),
                                mimeType = child.type,
                                sizeBytes = child.length()
                            )
                        )
                    }
                } catch (_: Exception) {
                    // Continue searching other entries.
                }
            }
        }

        return results.distinctBy { it.file.uri.toString() }
    }

    private fun classify(file: DocumentFile): FileCategory {
        val mime = file.type?.lowercase()?.substringBefore(';')?.trim().orEmpty()
        val extension = file.name
            ?.substringAfterLast('.', "")
            ?.lowercase()
            .orEmpty()

        return when {
            mime.startsWith("video/") || extension in videoExtensions ->
                FileCategory.VIDEO

            mime.startsWith("image/") || extension in imageExtensions ->
                FileCategory.IMAGE

            mime.startsWith("audio/") || extension in audioExtensions ->
                FileCategory.AUDIO

            mime == "application/pdf" ||
            mime.startsWith("text/") ||
            extension in documentExtensions ->
                FileCategory.DOCUMENT

            else -> FileCategory.OTHER
        }
    }
}
