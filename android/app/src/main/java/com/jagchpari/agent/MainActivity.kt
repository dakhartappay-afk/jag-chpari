package com.jagchpari.agent

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showWelcome()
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

        val button = Button(this).apply {
            text = "CONTINUE"
            textSize = 18f
            isAllCaps = false
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(Color.rgb(20, 170, 90))
                cornerRadius = dp(14).toFloat()
            }
            setPadding(dp(20), 0, dp(20), 0)
            setOnClickListener { showHome() }
        }

        val buttonParams = LinearLayout.LayoutParams(
            dp(220), dp(56)
        ).apply {
            gravity = Gravity.CENTER
            bottomMargin = dp(20)
        }

        root.addView(button, buttonParams)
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
