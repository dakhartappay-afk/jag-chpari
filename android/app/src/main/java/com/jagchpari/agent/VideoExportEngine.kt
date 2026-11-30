package com.jagchpari.agent

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File
import kotlin.concurrent.thread

object VideoExportEngine {

    @OptIn(UnstableApi::class)
    fun export(
        context: Context,
        sourceUri: Uri,
        outputFolder: DocumentFile,
        filterId: String,
        onStatus: (String) -> Unit
    ) {
        export(
            context,
            sourceUri,
            outputFolder,
            if (filterId.isBlank()) emptyList() else listOf(filterId),
            onStatus
        )
    }

    @OptIn(UnstableApi::class)
    fun export(
        context: Context,
        sourceUri: Uri,
        outputFolder: DocumentFile,
        filterIds: List<String>,
        onStatus: (String) -> Unit
    ) {
        val tempFile = File(context.cacheDir, "jagchpari_export_${System.currentTimeMillis()}.mp4")
        val editedItem = EditedMediaItem.Builder(MediaItem.fromUri(sourceUri))
            .setEffects(Effects(listOf(), VideoFilterEngine.createEffects(filterIds)))
            .build()

        val transformer = Transformer.Builder(context)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: ExportResult
                ) {
                    thread {
                        var output: DocumentFile? = null
                        try {
                            if (!outputFolder.exists() || !outputFolder.canWrite()) {
                                throw IllegalStateException("فولډر ته د لیکلو اجازه نشته.")
                            }

                            output = outputFolder.createFile(
                                "video/mp4",
                                "JagChpari_${System.currentTimeMillis()}.mp4"
                            ) ?: throw IllegalStateException("د ویډیو فایل جوړ نه شو.")

                            val outputStream = context.contentResolver.openOutputStream(output.uri)
                                ?: throw IllegalStateException("د ویډیو فایل پرانیستل ممکن نه شول.")

                            tempFile.inputStream().use { input ->
                                outputStream.use { out -> input.copyTo(out) }
                            }

                            tempFile.delete()
                            if (!output.exists() || output.length() <= 0L) {
                                throw IllegalStateException("خوندي شوې ویډیو تشه یا ورکه ده.")
                            }
                            val savedName = output.name ?: "نوې ویډیو"
                            val folderName = outputFolder.name ?: "ټاکل شوی فولډر"
                            onStatus(
                                "ایډیټ بشپړ شو!\nفایل: $savedName\nویډیو دې دې فولډر ته ولېږله: $folderName"
                            )
                        } catch (error: Exception) {
                            output?.delete()
                            tempFile.delete()
                            onStatus("د ویډیو خوندي کولو ستونزه: ${error.message}")
                        }
                    }
                }

                override fun onError(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    tempFile.delete()
                    onStatus("د ویډیو ایډیټ ناکام شو: ${exportException.message}")
                }
            })
            .build()

        onStatus("ویډیو ایډیټ کېږي؛ مهرباني وکړه انتظار وباسه...")
        try {
            transformer.start(editedItem, tempFile.absolutePath)
        } catch (error: Exception) {
            tempFile.delete()
            onStatus("ایډیټ نه شو پیل کېدای: ${error.message}")
        }
    }
}
