package com.jagchpari.agent

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.documentfile.provider.DocumentFile

class MainActivity : Activity() {

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private val folderRequest = 1001
    private var folderUri: Uri? = null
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
        showWelcome()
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

        val button = makeButton("CONTINUE") { showHome() }
        root.addView(button, LinearLayout.LayoutParams(
            dp(220), dp(56)
        ).apply {
            gravity = Gravity.CENTER
            bottomMargin = dp(20)
        })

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
            val folder = folderUri?.let { DocumentFile.fromTreeUri(this, it) }
            if (video == null || folder == null) {
                status.text = "لومړی فولډر او ویډیو انتخاب کړه."
            } else {
                val userCommand = instruction.text.toString().trim()

                if (userCommand.isBlank()) {
                    status.text = "لومړی خپله لارښوونه ولیکه."
                } else {
                    status.text = "Gemini ستا لارښوونه تحلیلوي..."
                    AIAnalysisEngine.analyze(this, userCommand) { result ->
                        runOnUiThread {
                            try {
                                if (result.startsWith("د AI تحلیل ستونزه:")) {
                                    throw Exception(result)
                                }

                                val clean = result
                                    .removePrefix("```json")
                                    .removePrefix("```")
                                    .removeSuffix("```")
                                    .trim()

                                val json = org.json.JSONObject(clean)
                                val filterId = json.optString("filterId", "")
                                if (VideoFilterEngine.filters.none { it.id == filterId }) {
                                    throw Exception("Gemini ناسم فلټر ټاکلی.")
                                }

                                val filterName =
                                    VideoFilterEngine.getFilter(filterId).name
                                status.text = "Gemini پلان: $filterName. ایډیټ پیلېږي..."

                                VideoExportEngine.export(
                                    this, video.uri, folder, filterId
                                ) { message ->
                                    runOnUiThread { status.text = message }
                                }
                            } catch (e: Exception) {
                                status.text = "د AI پایلې ستونزه: ${e.message}"
                            }
                        }
                    }
                }
            }
        })

        videoList = ListView(this).apply {
            dividerHeight = dp(1)
        }
        root.addView(videoList, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        videoList.setOnItemClickListener { _, _, position, _ ->
            selectedVideo = videoFiles[position]
            selectedText.text = "انتخاب شوې ویډیو: ${selectedVideo?.name}"
        }

        folderUri?.let { scanVideos() }
        setContentView(root)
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

            scanVideos()
        }
    }

    private fun scanVideos() {
        val uri = folderUri
        if (uri == null) {
            status.text = "لومړی د ویډیو فولډر انتخاب کړه."
            return
        }

        val folder = DocumentFile.fromTreeUri(this, uri)
        if (folder == null || !folder.canRead()) {
            status.text = "فولډر ته لاسرسی نشته. بیا یې انتخاب کړه."
            return
        }

        val found = mutableListOf<DocumentFile>()

        fun search(directory: DocumentFile) {
            directory.listFiles().forEach { file ->
                if (file.isDirectory) {
                    search(file)
                } else {
                    val name = file.name?.lowercase() ?: ""
                    val isVideo = file.type?.startsWith("video/") == true ||
                        name.endsWith(".mp4") ||
                        name.endsWith(".mkv") ||
                        name.endsWith(".mov") ||
                        name.endsWith(".3gp") ||
                        name.endsWith(".webm")

                    if (isVideo && file.canRead()) found.add(file)
                }
            }
        }

        try {
            search(folder)
            videoFiles = found
            selectedVideo = null
            selectedText.text = "یوه ویډیو انتخاب کړه."
            status.text = "پیدا شوې ویډیوګانې: ${found.size}"

            videoList.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                found.mapIndexed { index, file ->
                    "${index + 1}. ${file.name ?: "Video"}"
                }
            )
        } catch (e: Exception) {
            status.text = "د فولډر لوستلو ستونزه: ${e.message}"
        }
    }
}
