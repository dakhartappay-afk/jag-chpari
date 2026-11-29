package com.jagchpari.agent

import android.app.Activity
import android.app.AlertDialog
import android.text.InputType
import android.widget.EditText
import android.widget.Toast

fun Activity.showApiKeyDialog() {
    val input = EditText(this).apply {
        hint = "Gemini API Key"
        inputType = InputType.TYPE_CLASS_TEXT or
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        setSingleLine(true)
    }

    AlertDialog.Builder(this)
        .setTitle("د Gemini کیلي")
        .setMessage("خپله API کیلي دلته واچوه:")
        .setView(input)
        .setPositiveButton("خوندي کول") { _, _ ->
            val key = input.text.toString().trim()
            if (key.isBlank()) {
                Toast.makeText(this, "کیلي تشه ده", Toast.LENGTH_SHORT).show()
            } else {
                try {
                    ApiKeyStore.save(this, key)
                    Toast.makeText(this, "کیلي په خوندي ډول ثبت شوه", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "د خوندي کولو ستونزه: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
        .setNegativeButton("لغوه", null)
        .show()
}
