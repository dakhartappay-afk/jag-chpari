package com.jagchpari.agent

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

object AIAnalysisEngine {
    private const val MODEL = "gemini-3.5-flash-lite"

    fun analyze(
        context: Context,
        instruction: String,
        onResult: (String) -> Unit
    ) {
        thread {
            var connection: HttpURLConnection? = null

            try {
                val key = ApiKeyStore.get(context)
                    ?: throw Exception("لومړی د Gemini API کیلي ثبت کړه.")

                val prompt = """
                    You are a professional video editing planner.
                    Understand this user's Pashto instruction:
                    "$instruction"

                    Choose exactly one filterId from:
                    natural, cinematic, golden, dark, vintage, vivid, soft,
                    cool, warm, dramatic, matte, portrait, sunset, teal,
                    bright, noir, pastel, forest, night, travel.

                    Return only valid JSON with these fields:
                    filterId, platform, aspectRatio, addTitle,
                    addSubtitles, improveAudio, removeUnwantedParts,
                    explanation.
                    Use platform values: TikTok, YouTube, Facebook, Instagram, Other.
                    Use aspectRatio values: 9:16, 16:9, 4:5, 1:1.
                    Boolean fields must be true or false.
                    Keep explanation short and simple.
                """.trimIndent()

                val body = JSONObject()
                    .put(
                        "contents",
                        org.json.JSONArray().put(
                            JSONObject().put(
                                "parts",
                                org.json.JSONArray().put(
                                    JSONObject().put("text", prompt)
                                )
                            )
                        )
                    )
                    .put(
                        "generationConfig",
                        JSONObject().put("temperature", 0.2)
                    )

                connection = URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"
                ).openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 30000
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("x-goog-api-key", key)

                connection.outputStream.use {
                    it.write(body.toString().toByteArray(Charsets.UTF_8))
                }

                val code = connection.responseCode
                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use { it.readText() }

                if (code !in 200..299) {
                    throw Exception("Gemini API خطا ($code): $response")
                }

                val text = JSONObject(response)
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                onResult(text.trim())

            } catch (error: Exception) {
                onResult("د AI تحلیل ستونزه: ${error.message}")
            } finally {
                connection?.disconnect()
            }
        }
    }
}
