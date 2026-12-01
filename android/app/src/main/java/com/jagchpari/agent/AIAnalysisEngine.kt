package com.jagchpari.agent

import android.content.Context
import org.json.JSONObject
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

object AIAnalysisEngine {
    private const val MODEL = "gemini-3.5-flash-lite"

    fun analyze(
        context: Context,
        instruction: String,
        history: JSONArray = JSONArray(),
        onResult: (String) -> Unit
    ) {
        thread {
            var connection: HttpURLConnection? = null

            try {
                val key = ApiKeyStore.get(context)
                    ?: throw Exception("لومړی د Gemini API کیلي تنظیم کړه.")

                val prompt = """
You are Jag Chpari, a Pashto video editing command interpreter.

Understand the user's Pashto instruction.

CONVERSATION HISTORY RULES:
- Read the supplied conversation history from oldest to newest.
- Use relevant earlier user messages when understanding the latest request.
- Reuse exact folder and destination names already supplied by the user.
- Never ask again for information that is clearly present in the history.
- Treat the latest user instruction as the current request.
- Do not invent names or claim an operation has been completed.

Never invent folder names or video names.
CRITICAL NAME PRESERVATION RULES:
- Copy sourceFolderName and destinationFolderName exactly as the user typed them, preserving EVERY word and space.
- NEVER shorten a multi-word folder name to its first word.
- NEVER translate, transliterate, autocorrect, or change Pashto folder names.
- Copy every video filename exactly, including all digits, underscores, spaces, and file extension.
- If the exact complete folder name or filename is uncertain, set needsClarification=true and ask the user. Never guess.
Never assume a filter is wanted unless explicitly requested.
If no filter is requested, applyFilter must be false and filterId empty.
If folder names or video selection are unclear, ask one short question in Pashto.
If a scene's meaning is uncertain, do not decide to delete it.
Preserve original videos.
Do not claim that editing has already happened.

Conversation history (JSON, oldest to newest):
$history

Latest user instruction:
$instruction

Return only valid JSON with exactly these fields:
{
  "operation": "edit, merge, extract_audio, or add_audio",
  "sourceFolderName": "",
  "destinationFolderName": "",
  "videoNames": [],
  "audioName": "",
  "audioMode": "replace, mix, or empty",
  "removeTechnicalDefects": false,
  "removeIrrelevantScenes": false,
  "mergeVideos": false,
  "applyFilter": false,
  "filterId": "",
  "filterIds": [],
  "filterCount": 0,
  "backgroundEffect": "none",
  "keepPersonSharp": false,
  "needsClarification": false,
  "clarificationQuestion": "",
  "explanation": ""
}

Allowed filter IDs:
natural, cinematic, golden, dark, vintage, vivid, soft,
cool, warm, dramatic, matte, portrait, sunset, teal,
bright, noir, pastel, forest, night, travel.

For filter requests:
- Put every requested filter ID in filterIds.
- filterCount must equal the number of selected filters.
- If the user asks for one, two, or five filters, select exactly that many suitable filters.
- For a general request like "beautiful filter", choose suitable filters.
- For grayscale video, use the noir filter.
- If no filter is requested, keep applyFilter false, filterIds empty, and filterCount 0.
- For background blur, set backgroundEffect to "blur".
- For a grayscale background, set backgroundEffect to "grayscale".
- If the person must remain clear and sharp, set keepPersonSharp true.
- Do not claim background separation is possible unless the app can actually perform person segmentation.
- Keep backgroundEffect "none" unless a background effect is explicitly requested.

For extracting audio, set operation to extract_audio.
For adding an audio file to a video, set operation to add_audio.
For add_audio, audioName must identify the requested audio file.
If the user does not say whether to replace the original sound or mix with it, ask in Pashto and set needsClarification true.
Use audioMode replace when replacing the original sound, and mix when combining both sounds.
For extract_audio, preserve the original video and request saving both files to the destination folder.
Set mergeVideos true only when the user explicitly asks to combine videos.
Set removeTechnicalDefects true only when requested.
Set removeIrrelevantScenes true only when requested.
Keep explanation and clarificationQuestion in simple Pashto.
""".trimIndent()

                val body = JSONObject()
                    .put(
                        "contents",
                        JSONArray().put(
                            JSONObject().put(
                                "parts",
                                JSONArray().put(
                                    JSONObject().put("text", prompt)
                                )
                            )
                        )
                    )
                    .put(
                        "generationConfig",
                        JSONObject()
                            .put("temperature", 0.1)
                            .put("responseMimeType", "application/json")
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
                    .trim()

                val parsed = JSONObject(text)
                val requestedIds = parsed.optJSONArray("filterIds") ?: JSONArray()

                if (parsed.optBoolean("applyFilter")) {
                    val ids = if (requestedIds.length() > 0) {
                        requestedIds
                    } else {
                        JSONArray().put(parsed.optString("filterId"))
                    }

                    if (ids.length() == 0) {
                        throw Exception("فلټر نه دی ټاکل شوی.")
                    }

                    val selectedIds = (0 until ids.length()).map {
                        ids.optString(it).trim()
                    }

                    val invalid = selectedIds.firstOrNull { id ->
                        VideoFilterEngine.filters.none { it.id == id }
                    }

                    if (invalid != null) {
                        throw Exception("ناسم فلټر ټاکل شوی: $invalid")
                    }

                    if (parsed.optInt("filterCount", ids.length()) != ids.length()) {
                        throw Exception("د فلټرونو شمېر له لېست سره برابر نه دی.")
                    }

                    parsed.put("filterIds", JSONArray(selectedIds))
                    parsed.put("filterId", selectedIds.first())
                    parsed.put("filterCount", selectedIds.size)
                } else {
                    parsed.put("filterIds", JSONArray())
                    parsed.put("filterId", "")
                    parsed.put("filterCount", 0)
                }

                onResult(parsed.toString())

            } catch (error: Exception) {
                onResult("د AI تحلیل ستونزه: ${error.message}")
            } finally {
                connection?.disconnect()
            }
        }
    }
}
