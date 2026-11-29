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

object VideoExportEngine {

    @OptIn(UnstableApi::class)
    fun export(
        context: Context,
        sourceUri: Uri,
        outputFolder: DocumentFile,
        filterId: String,
        onStatus: (String) -> Unit
    ) {
        val tempFile = File(context.cacheDir, "jagchpari_export_${System.currentTimeMillis()}.mp4")
        val editedItem = EditedMediaItem.Builder(MediaItem.fromUri(sourceUri))
            .setEffects(Effects(listOf(), VideoFilterEngine.createEffects(filterId)))
            .build()

        val transformer = Transformer.Builder(context)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: ExportResult
                ) {
                    try {
                        val output = outputFolder.createFile(
                            "video/mp4",
                            "JagChpari_${System.currentTimeMillis()}.mp4"
                        ) ?: throw IllegalStateException("Could not create output file")

                        val inputStream = tempFile.inputStream()
                        val outputStream = context.contentResolver.openOutputStream(output.uri)
                            ?: throw IllegalStateException("Could not open output file")

                        inputStream.use { input ->
                            outputStream.use { out -> input.copyTo(out) }
                        }
                        tempFile.delete()
                        onStatus("ایډیټ بشپړ شو؛ نوې ویډیو په ټاکل شوي فولډر کې خوندي شوه.")
                    } catch (error: Exception) {
                        tempFile.delete()
                        onStatus("د ویډیو خوندي کولو ستونزه: ${error.message}")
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
