package com.jagchpari.agent

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showWelcome()
    }

    private fun showWelcome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(16, 16, 16, 16)
        }

        val image = ImageView(this).apply {
            setImageResource(R.drawable.welcome_art)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        root.addView(image, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val button = Button(this).apply {
            text = "CONTINUE"
            textSize = 18f
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                Color.rgb(20, 170, 90)
            ))
            setOnClickListener { showHome() }
        }

        root.addView(button, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 60
        ))

        setContentView(root)
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(10, 20, 15))
        }

        val title = TextView(this).apply {
            text = "جګ څپری"
            textSize = 34f
            setTextColor(Color.rgb(80, 220, 130))
            gravity = Gravity.CENTER
        }

        root.addView(title)

        listOf(
            "🎬 د ویډیو ایډیټ",
            "📷 د عکسونو ایډیټ",
            "✨ د AI پرامپټ جوړول"
        ).forEach {
            val item = TextView(this).apply {
                text = it
                textSize = 21f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(12, 28, 12, 28)
            }
            root.addView(item)
        }

        setContentView(root)
    }
}
