package com.jagchpari.agent

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.documentfile.provider.DocumentFile

class MainActivity : Activity() {

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private val folderRequest = 1001
    private var folderUri: Uri? = null
    private var pendingChatPlan: org.json.JSONObject? = null
    private var chatMessages: LinearLayout? = null
    private val chatHistory = mutableListOf<org.json.JSONObject>()
    private var selectedVideo: DocumentFile? = null
    private var videoFiles = listOf<DocumentFile>()
    private var selectedFilterId = "cinematic"

    private lateinit var status: TextView
    private lateinit var selectedText: TextView
    private lateinit var videoList: ListView
    private lateinit var instruction: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val saved = getSharedPreferences("JagChpari", MODE_PRIVATE)
            .getString("folder_uri", null)
        folderUri = saved?.let { Uri.parse(it) }
        loadChatHistory()
        showWelcome()
    }

    private fun loadChatHistory() {
        val raw = getSharedPreferences("JagChpari", MODE_PRIVATE)
            .getString("chat_history", null) ?: return

        try {
            val array = org.json.JSONArray(raw)
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val role = item.optString("role")
                val text = item.optString("text")
                if ((role == "user" || role == "assistant") && text.isNotBlank()) {
                    chatHistory.add(item)
                }
            }
            while (chatHistory.size > 30) {
                chatHistory.removeAt(0)
            }
        } catch (_: Exception) {
            chatHistory.clear()
        }
    }

    private fun recordChat(role: String, message: String) {
        if ((role != "user" && role != "assistant") || message.isBlank()) return

        chatHistory.add(
            org.json.JSONObject()
                .put("role", role)
                .put("text", message.take(4000))
        )

        while (chatHistory.size > 30) {
            chatHistory.removeAt(0)
        }

        val array = org.json.JSONArray()
        chatHistory.forEach { array.put(it) }

        getSharedPreferences("JagChpari", MODE_PRIVATE)
            .edit()
            .putString("chat_history", array.toString())
            .apply()
    }

    private fun getChatHistory(): org.json.JSONArray {
        val array = org.json.JSONArray()
        chatHistory.forEach { array.put(it) }
        return array
    }

    private fun makeButton(textValue: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = textValue
            textSize = 17f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.rgb(20, 150, 80))
                cornerRadius = dp(12).toFloat()
            }
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setOnClickListener { action() }
        }
    }

    private fun showWelcome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val image = ImageView(this).apply {
            setImageResource(R.drawable.welcome_art)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        root.addView(image, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val button = makeButton("CONTINUE") { showChat() }
        root.addView(button, LinearLayout.LayoutParams(
            dp(220), dp(56)
        ).apply {
            gravity = Gravity.CENTER
            bottomMargin = dp(20)
        })

        setContentView(root)
    }


    private fun showChat() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setBackgroundColor(Color.rgb(10, 20, 15))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(16))
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.welcome_art)
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
            }
            clipToOutline = true
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(42), dp(42)))

        val title = TextView(this).apply {
            text = "  جګ څپری"
            textSize = 24f
            setTextColor(Color.rgb(80, 220, 130))
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(title)
        root.addView(header)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }

        val messages = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        chatMessages = messages

        fun addMessage(message: String, user: Boolean) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = if (user) Gravity.END else Gravity.START
                setPadding(0, dp(5), 0, dp(5))
            }

            val avatar = ImageView(this).apply {
                setImageResource(R.drawable.welcome_art)
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                }
                clipToOutline = true
            }

            val bubble = TextView(this).apply {
                text = message
                textSize = 16f
                setTextColor(Color.WHITE)
                setPadding(dp(13), dp(11), dp(13), dp(11))
                background = GradientDrawable().apply {
                    setColor(
                        if (user) Color.rgb(25, 105, 65)
                        else Color.rgb(38, 48, 42)
                    )
                    cornerRadius = dp(16).toFloat()
                }
            }

            val avatarParams = LinearLayout.LayoutParams(dp(34), dp(34)).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }

            val bubbleParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }

            if (user) {
                line.addView(bubble, bubbleParams)
                line.addView(avatar, avatarParams)
            } else {
                line.addView(avatar, avatarParams)
                line.addView(bubble, bubbleParams)
            }

            messages.addView(line)
        }

        addMessage(
            "سلام! زه جګ څپری یم. په پښتو کې راته ولیکه چې څه کار درته وکړم.",
            false
        )

        scroll.addView(messages)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, dp(4))
        }

        val input = EditText(this).apply {
            hint = "خپله لارښوونه دلته ولیکه..."
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            minLines = 1
            maxLines = 4
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.rgb(38, 48, 42))
        }

        composer.addView(input, LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ))

        val send = makeButton("➤") {
            val message = input.text.toString().trim()
            if (message.isNotEmpty()) {
                addMessage(message, true)
                recordChat("user", message)
                input.text.clear()

                if (ApiKeyStore.get(this) == null) {
                    recordChat("assistant", "لومړی د Gemini API کیلي تنظیم کړه.")
                    addMessage("لومړی د Gemini API کیلي تنظیم کړه.", false)
                    showApiKeyDialog()
                } else {
                    addMessage("ستا لارښوونه څېړم...", false)

                    AIAnalysisEngine.analyze(this, message, getChatHistory()) { result ->
                        runOnUiThread {
                            try {
                                if (result.startsWith("د AI تحلیل ستونزه:")) {
                                    recordChat("assistant", result)
                                    addMessage(result, false)
                                } else {
                                    val json = org.json.JSONObject(result)
                                    if (json.optBoolean("needsClarification")) {
                                        val question = json.optString("clarificationQuestion")
                                        recordChat("assistant", question.ifBlank { "مهرباني وکړه خپله لارښوونه لږ روښانه کړه." })
                                        addMessage(
                                            question.ifBlank { "مهرباني وکړه خپله لارښوونه لږ روښانه کړه." },
                                            false
                                        )
                                    } else {
                                        recordChat("assistant", json.optString("explanation").ifBlank { "امر تحلیل شو او د اجرا لپاره چمتو دی." })
                                        pendingChatPlan = json
                                        addMessage("ستا امر تحلیل شو. اوس د اجرا لپاره چمتووالی نیسم.", false)

                                        if (folderUri == null) {
                                            addMessage("مهرباني وکړه د موبایل هغه اصلي فولډر وټاکه چې ویډیوګانې پکې دي.", false)
                                            chooseFolder()
                                        } else {
                                            executePendingChatPlan()
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                                addMessage("د Gemini ځواب په لوستلو کې ستونزه: ${e.message}", false)
                            }
                            scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
                        }
                    }
                }
                scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
            }
        }

        composer.addView(send, LinearLayout.LayoutParams(dp(58), dp(52)).apply {
            setMargins(dp(8), 0, 0, 0)
        })

        root.addView(composer)
        setContentView(root)
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
            setBackgroundColor(Color.rgb(10, 20, 15))
        }

        val title = TextView(this).apply {
            text = "جګ څپری"
            textSize = 34f
            setTextColor(Color.rgb(80, 220, 130))
            gravity = Gravity.CENTER
        }
        root.addView(title)
        root.addView(makeButton("🔑 د Gemini کیلي تنظیم") {
            showApiKeyDialog()
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(55)
        ).apply { setMargins(0, dp(15), 0, dp(10)) })

        root.addView(makeButton("🎬 د ویډیو اتومات ایډیټ") {
            showVideoEditor()
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(65)
        ).apply { setMargins(0, dp(25), 0, dp(12)) })

        listOf(
            "📷 د عکسونو ایډیټ",
            "✨ د AI پرامپټ جوړول"
        ).forEach {
            val item = TextView(this).apply {
                text = it
                textSize = 20f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(22), dp(12), dp(22))
            }
            root.addView(item)
        }

        setContentView(root)
    }

    private fun showVideoEditor() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(Color.rgb(10, 20, 15))
        }

        val heading = TextView(this).apply {
            text = "🎬 د ویډیو هوښیار ایډیټر"
            textSize = 25f
            setTextColor(Color.rgb(80, 220, 130))
            gravity = Gravity.CENTER
        }
        root.addView(heading)

        instruction = EditText(this).apply {
            hint = "په پښتو کې ولیکه چې ویډیو څنګه ایډیټ کړم..."
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            minLines = 3
            gravity = Gravity.TOP
            setBackgroundColor(Color.rgb(35, 45, 40))
        }
        root.addView(instruction, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(110)
        ).apply { setMargins(0, dp(16), 0, dp(12)) })

        root.addView(makeButton("🤖 لارښوونه Gemini ته ولېږه") {
            val command = instruction.text.toString().trim()
            if (command.isBlank()) {
                status.text = "لومړی خپله لارښوونه ولیکه."
            } else {
                status.text = "Gemini ستا لارښوونه تحلیلوي..."
                AIAnalysisEngine.analyze(this, command) { result ->
                    runOnUiThread {
                        try {
                            if (result.startsWith("د AI تحلیل ستونزه:")) {
                                throw Exception(result)
                            }
                            val clean = result.removePrefix("```json")
                                .removePrefix("```").removeSuffix("```").trim()
                            val json = org.json.JSONObject(clean)
                            val filterId = json.optString("filterId", "")
                            if (VideoFilterEngine.filters.none { it.id == filterId }) {
                                throw Exception("Gemini ناسم فلټر ټاکلی.")
                            }
                            selectedFilterId = filterId
                            status.text = "Gemini لارښوونه ومنله. فلټر: ${VideoFilterEngine.getFilter(filterId).name}"
                        } catch (e: Exception) {
                            status.text = "د Gemini ځواب ستونزه: ${e.message}"
                        }
                    }
                }
            }
        })

        root.addView(makeButton("📁 د ویډیو فولډر انتخاب کړه") {
            chooseFolder()
        })

        status = TextView(this).apply {
            text = "لومړی خپل فولډر انتخاب کړه."
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, dp(12), 0, dp(8))
        }
        root.addView(status)

        root.addView(makeButton("🔍 په فولډر کې ویډیوګانې پیدا کړه") {
            scanVideos()
        })

        selectedText = TextView(this).apply {
            text = "تر اوسه ویډیو نه ده انتخاب شوې."
            textSize = 14f
            setTextColor(Color.rgb(100, 220, 140))
            setPadding(0, dp(12), 0, dp(8))
        }
        root.addView(selectedText)

        val filterSpinner = Spinner(this)
        filterSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            VideoFilterEngine.filters.map { it.name }
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        filterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedFilterId = VideoFilterEngine.filters[position].id
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        root.addView(filterSpinner)

        root.addView(makeButton("✨ ټاکل شوی فلټر په ویډیو ولګوه") {
            val video = selectedVideo
            val folder = folderUri?.let {
                DocumentFile.fromTreeUri(this, it)
            }

            if (video == null || !video.exists() || !video.canRead()) {
                status.text = "لومړی یوه ویډیو انتخاب کړه."
            } else if (folder == null || !folder.exists() || !folder.canWrite()) {
                status.text = "فولډر ته د خوندي کولو اجازه نشته. بیا فولډر انتخاب کړه."
            } else {
                status.text = "فلټر په ویډیو لګېږي..."
                VideoExportEngine.export(
                    this,
                    video.uri,
                    folder,
                    selectedFilterId
                ) { message ->
                    runOnUiThread {
                        status.text = message
                    }
                }
            }
        })

        videoList = ListView(this).apply {
            dividerHeight = dp(1)
            choiceMode = ListView.CHOICE_MODE_SINGLE
            isClickable = true
            isFocusable = true
            descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
        }
        root.addView(videoList, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        videoList.setOnItemClickListener { _, view, position, _ ->
            if (position in videoFiles.indices) {
                selectedVideo = videoFiles[position]
                videoList.setItemChecked(position, true)
                view?.setBackgroundColor(Color.rgb(35, 90, 55))
                selectedText.text = "انتخاب شوې ویډیو: ${selectedVideo?.name}"
                status.text = "ویډیو په بریالیتوب انتخاب شوه."
            }
        }

        folderUri?.let { scanVideos() }
        setContentView(root)
    }

    private fun executePendingChatPlan() {
        val plan = pendingChatPlan ?: return
        val uri = folderUri
        if (uri == null) {
            addChatStatus("لومړی اصلي فولډر وټاکه.")
            return
        }
        pendingChatPlan = null
        addChatStatus("ستا امر اجرا کېږي...")
        ChatExecutionEngine.execute(this, uri, plan) { message ->
            runOnUiThread {
                addChatStatus(message)
            }
        }
    }

    private fun addChatStatus(message: String) {
        runOnUiThread {
            val messages = chatMessages ?: return@runOnUiThread

            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.START
                setPadding(0, dp(5), 0, dp(5))
            }

            val avatar = ImageView(this).apply {
                setImageResource(R.drawable.welcome_art)
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                }
                clipToOutline = true
            }

            val bubble = TextView(this).apply {
                text = message
                textSize = 16f
                setTextColor(Color.WHITE)
                setPadding(dp(13), dp(11), dp(13), dp(11))
                background = GradientDrawable().apply {
                    setColor(Color.rgb(38, 48, 42))
                    cornerRadius = dp(16).toFloat()
                }
            }

            line.addView(avatar, LinearLayout.LayoutParams(dp(34), dp(34)).apply {
                setMargins(dp(4), 0, dp(4), 0)
            })
            line.addView(bubble, LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply {
                setMargins(dp(4), 0, dp(4), 0)
            })

            messages.addView(line)
            val scroll = messages.parent as? ScrollView
            scroll?.post { scroll.fullScroll(View.FOCUS_DOWN) }
        }
    }

    private fun chooseFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        intent.addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
            Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
            Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        )
        startActivityForResult(intent, folderRequest)
    }

    @Deprecated("Using document tree picker for Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == folderRequest && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            folderUri = uri

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            getSharedPreferences("JagChpari", MODE_PRIVATE)
                .edit().putString("folder_uri", uri.toString()).apply()

            if (pendingChatPlan != null) {
                executePendingChatPlan()
            } else if (::status.isInitialized && ::selectedText.isInitialized && ::videoList.isInitialized) {
                scanVideos()
            }
        }
    }

    private fun scanVideos() {
        val uri = folderUri
        if (uri == null) {
            status.text = "لومړی د ویډیو فولډر انتخاب کړه."
            return
        }

        val folder = DocumentFile.fromTreeUri(this, uri)
        if (folder == null || !folder.exists() || !folder.canRead()) {
            status.text = "فولډر ته لاسرسی نشته. بیا یې انتخاب کړه."
            return
        }

        status.text = "د فولډر ویډیوګانې لټول کېږي..."
        val found = mutableListOf<DocumentFile>()
        var readErrors = 0

        fun search(directory: DocumentFile, depth: Int = 0) {
            if (depth > 12) return

            val children = try {
                directory.listFiles()
            } catch (_: Exception) {
                readErrors++
                return
            }

            for (file in children) {
                try {
                    if (file.isDirectory) {
                        search(file, depth + 1)
                    } else {
                        val name = file.name?.lowercase() ?: ""
                        val mime = file.type?.lowercase() ?: ""
                        val isVideo = mime.startsWith("video/") ||
                            name.endsWith(".mp4") ||
                            name.endsWith(".mkv") ||
                            name.endsWith(".mov") ||
                            name.endsWith(".3gp") ||
                            name.endsWith(".webm") ||
                            name.endsWith(".m4v")

                        if (isVideo && file.canRead()) found.add(file)
                    }
                } catch (_: Exception) {
                    readErrors++
                }
            }
        }

        search(folder)
        videoFiles = found
        selectedVideo = null
        selectedText.text = "یوه ویډیو انتخاب کړه."

        videoList.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            found.mapIndexed { index, file ->
                "${index + 1}. ${file.name ?: "Video"}"
            }
        )

        status.text = when {
            found.isNotEmpty() ->
                "پیدا شوې ویډیوګانې: ${found.size}"
            readErrors > 0 ->
                "ویډیو پیدا نه شوه؛ د ځینو فولډرونو لوستل ممکن نه وو."
            else ->
                "په ټاکل شوي فولډر کې ویډیو ونه موندل شوه. د ویډیو لرونکی فولډر وټاکه."
        }
    }

}
