package com.jagchpari.agent

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import org.json.JSONObject

object ChatExecutionEngine {

    fun execute(
        context: Context,
        rootUri: Uri,
        plan: JSONObject,
        onStatus: (String) -> Unit
    ) {
        try {
            val operation = plan.optString("operation", "edit")

            if (operation != "edit") {
                onStatus("دا ډول عملیات لا نه دي فعال شوي: $operation")
                return
            }

            if (plan.optBoolean("mergeVideos") ||
                plan.optBoolean("removeTechnicalDefects") ||
                plan.optBoolean("removeIrrelevantScenes") ||
                plan.optString("backgroundEffect", "none") != "none"
            ) {
                onStatus("په دې لارښوونه کې ځینې عملیات لا نه دي فعال شوي. ویډیو نه ده بدله شوې.")
                return
            }

            val root = DocumentFile.fromTreeUri(context, rootUri)
                ?: throw Exception("اصلي فولډر ته لاسرسی نشته.")

            val sourceName = plan.optString("sourceFolderName").trim()
            val destinationName = plan.optString("destinationFolderName").trim()

            if (sourceName.isBlank() || destinationName.isBlank()) {
                throw Exception("د سرچینې او منزل فولډر نومونه اړین دي.")
            }

            val sourceFolder = FolderResolver.findFolder(root, sourceName)
                ?: throw Exception("د سرچینې فولډر پیدا نه شو: $sourceName")

            val destinationFolder = FolderResolver.findFolder(root, destinationName)
                ?: throw Exception("د منزل فولډر پیدا نه شو: $destinationName")

            val videos = plan.optJSONArray("videoNames")
                ?: throw Exception("د ویډیو نومونه نه دي ټاکل شوي.")

            if (videos.length() == 0) {
                throw Exception("لږ تر لږه یوه ویډیو وټاکه.")
            }

            val videoFiles = (0 until videos.length()).map { index ->
                val name = videos.optString(index).trim()
                if (name.isBlank()) {
                    throw Exception("د ویډیو نوم تش دی.")
                }
                FolderResolver.findVideo(sourceFolder, name)
                    ?: throw Exception("دا ویډیو پیدا نه شوه: $name")
            }

            val filterIds = mutableListOf<String>()

            if (plan.optBoolean("applyFilter")) {
                val ids = plan.optJSONArray("filterIds")
                if (ids != null) {
                    for (i in 0 until ids.length()) {
                        filterIds.add(ids.optString(i).trim())
                    }
                }

                if (filterIds.isEmpty()) {
                    val id = plan.optString("filterId").trim()
                    if (id.isNotBlank()) filterIds.add(id)
                }

                if (filterIds.isEmpty()) {
                    throw Exception("د فلټر نوم نه دی ټاکل شوی.")
                }
            }

            fun exportNext(index: Int) {
                if (index >= videoFiles.size) {
                    onStatus("بریالی شو! ټولې ${videoFiles.size} ویډیوګانې جلا جلا ایډیټ او خوندي شوې.")
                    return
                }

                val video = videoFiles[index]
                onStatus("د ${index + 1}/${videoFiles.size} ویډیو ایډیټ پیلېږي: ${video.name}")

                VideoExportEngine.export(
                    context,
                    video.uri,
                    destinationFolder,
                    filterIds
                ) { message ->
                    onStatus(message)

                    if (message.startsWith("ایډیټ بشپړ شو!")) {
                        exportNext(index + 1)
                    }
                }
            }

            exportNext(0)

        } catch (error: Exception) {
            onStatus("د ویډیو د اجرا ستونزه: ${error.message}")
        }
    }
}
