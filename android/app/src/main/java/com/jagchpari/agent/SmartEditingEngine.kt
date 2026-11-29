package com.jagchpari.agent

data class SmartEditPlan(
    val filterId: String,
    val platform: String,
    val aspectRatio: String,
    val addTitle: Boolean,
    val addSubtitles: Boolean,
    val improveAudio: Boolean,
    val removeUnwantedParts: Boolean,
    val instructions: List<String>
)

object SmartEditingEngine {

    private fun has(command: String, vararg words: String): Boolean {
        return words.any { command.contains(it) }
    }

    fun createPlan(userCommand: String): SmartEditPlan {
        val command = userCommand.lowercase().trim()

        val filter = when {
            has(command, "golden", "طلایي", "طلایی", "gold", "زرین") -> "golden"
            has(command, "dark", "تیاره", "توره بڼه", "moody") -> "dark"
            has(command, "vintage", "زوړ", "retro", "قدیمي") -> "vintage"
            has(command, "bright", "روښانه", "ځلانده", "light") -> "bright"
            has(command, "noir", "تور او سپین", "black and white") -> "noir"
            has(command, "warm", "ګرم", "تود رنګ") -> "warm"
            has(command, "natural", "طبیعي", "اصلي رنګ") -> "natural"
            has(command, "dramatic", "ډراماتیک", "قوي رنګ") -> "dramatic"
            has(command, "soft", "نرم", "ملایم") -> "soft"
            has(command, "cool", "یخ رنګ", "blue") -> "cool"
            has(command, "sunset", "لمر لوېدنه", "غروب") -> "sunset"
            has(command, "teal", "فیروزه") -> "teal"
            has(command, "portrait", "پورټریټ") -> "portrait"
            has(command, "matte", "مېټ") -> "matte"
            has(command, "pastel", "پاسټل") -> "pastel"
            has(command, "forest", "ځنګل", "شنه رنګ") -> "forest"
            has(command, "night", "شپه", "د شپې") -> "night"
            has(command, "travel", "سفر", "مسافرت") -> "travel"
            has(command, "vivid", "ژوندي رنګونه", "رنګین") -> "vivid"
            else -> "cinematic"
        }

        val platform = when {
            has(command, "tiktok", "ټیک ټاک", "ټک ټاک") -> "TikTok"
            has(command, "youtube", "یوټیوب") -> "YouTube"
            has(command, "facebook", "فیسبوک") -> "Facebook"
            has(command, "instagram", "انسټاګرام") -> "Instagram"
            else -> "General"
        }

        val ratio = when (platform) {
            "TikTok", "Instagram" -> "9:16"
            "YouTube" -> "16:9"
            "Facebook" -> "4:5"
            else -> "9:16"
        }

        val title = has(command, "title", "سرلیک", "عنوان", "ټایټل")
        val subtitles = has(command, "subtitle", "سبټایټل", "ژباړه", "لیکلي متن")
        val audio = has(command, "audio", "sound", "غږ", "شور", "موسیقي")
        val trim = has(command, "trim", "cut", "پرې", "اضافي", "لنډه کړه", "کټ")

        val instructions = mutableListOf<String>()
        instructions.add("Apply filter: $filter")
        instructions.add("Target platform: $platform")
        instructions.add("Aspect ratio: $ratio")

        if (title) instructions.add("Prepare a suitable video title")
        if (subtitles) instructions.add("Prepare subtitles")
        if (audio) instructions.add("Prepare audio improvement")
        if (trim) instructions.add("Identify unwanted sections")

        return SmartEditPlan(
            filterId = filter,
            platform = platform,
            aspectRatio = ratio,
            addTitle = title,
            addSubtitles = subtitles,
            improveAudio = audio,
            removeUnwantedParts = trim,
            instructions = instructions
        )
    }
}
