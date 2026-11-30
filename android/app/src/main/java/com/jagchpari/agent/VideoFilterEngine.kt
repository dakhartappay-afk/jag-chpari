package com.jagchpari.agent

import androidx.media3.common.Effect
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment

data class VideoFilter(
    val id: String,
    val name: String,
    val brightness: Float,
    val contrast: Float,
    val saturation: Float
)

object VideoFilterEngine {
    val filters = listOf(
        VideoFilter("natural", "Natural", 0f, 1f, 1f),
        VideoFilter("cinematic", "Cinematic", -0.02f, 1.18f, 0.90f),
        VideoFilter("golden", "Golden", 0.06f, 1.10f, 1.15f),
        VideoFilter("dark", "Dark Mood", -0.10f, 1.25f, 0.85f),
        VideoFilter("vintage", "Vintage", 0.04f, 0.90f, 0.75f),
        VideoFilter("vivid", "Vivid", 0.03f, 1.15f, 1.35f),
        VideoFilter("soft", "Soft", 0.05f, 0.92f, 0.85f),
        VideoFilter("cool", "Cool Blue", -0.01f, 1.08f, 0.95f),
        VideoFilter("warm", "Warm Glow", 0.07f, 1.05f, 1.12f),
        VideoFilter("dramatic", "Dramatic", -0.04f, 1.35f, 1.05f),
        VideoFilter("matte", "Matte Film", 0.03f, 0.88f, 0.82f),
        VideoFilter("portrait", "Portrait", 0.06f, 1.04f, 0.92f),
        VideoFilter("sunset", "Sunset", 0.04f, 1.12f, 1.20f),
        VideoFilter("teal", "Teal Style", -0.02f, 1.16f, 0.95f),
        VideoFilter("bright", "Bright", 0.12f, 1.05f, 1.05f),
        VideoFilter("noir", "Noir", -0.08f, 1.40f, 0f),
        VideoFilter("pastel", "Pastel", 0.08f, 0.88f, 0.78f),
        VideoFilter("forest", "Forest", 0.02f, 1.12f, 1.08f),
        VideoFilter("night", "Night Cinema", -0.06f, 1.20f, 0.80f),
        VideoFilter("travel", "Travel Pop", 0.05f, 1.14f, 1.22f)
    )

    fun getFilter(id: String): VideoFilter =
        filters.firstOrNull { it.id == id } ?: filters.first()

    @OptIn(UnstableApi::class)
    fun createEffects(id: String): List<Effect> {
        if (id.isBlank()) return emptyList()
        return createEffects(listOf(id))
    }

    @OptIn(UnstableApi::class)
    fun createEffects(ids: List<String>): List<Effect> {
        if (ids.isEmpty()) return emptyList()

        val selectedFilters = ids.map { id ->
            filters.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) }
                ?: throw IllegalArgumentException("ناسم فلټر پېژندل شوی: $id")
        }

        return selectedFilters.flatMap { filter ->
            val saturationChange = ((filter.saturation - 1f) * 100f)
                .coerceIn(-100f, 100f)
            val contrastValue = (filter.contrast - 1f).coerceIn(-1f, 1f)

            listOf(
                Brightness(filter.brightness),
                Contrast(contrastValue),
                HslAdjustment.Builder()
                    .adjustSaturation(saturationChange)
                    .build()
            )
        }
    }
}
