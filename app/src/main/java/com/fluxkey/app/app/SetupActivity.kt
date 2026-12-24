package com.fluxkey.app.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.fluxkey.app.R

class SetupActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }

        root.addView(
            TextView(this).apply {
                text = getString(R.string.setup_title)
                textSize = 26f
            },
            matchWidthWrapHeight()
        )

        root.addView(
            TextView(this).apply {
                text = getString(R.string.setup_intro)
                textSize = 16f
                setPadding(0, dp(12), 0, dp(18))
            },
            matchWidthWrapHeight()
        )

        addStep(root, R.string.setup_step_one)
        addStep(root, R.string.setup_step_two)
        addStep(root, R.string.setup_step_three)

        root.addView(
            actionButton(R.string.enable_keyboard) { openInputMethodSettings() },
            matchWidthWrapHeight()
        )
        root.addView(
            actionButton(R.string.choose_keyboard) { showKeyboardPicker() },
            matchWidthWrapHeight()
        )
        root.addView(
            actionButton(R.string.open_test_pad) {
                startActivity(Intent(this, TestHostActivity::class.java))
            },
            matchWidthWrapHeight()
        )

        root.addView(
            TextView(this).apply {
                text = getString(R.string.privacy_note)
                textSize = 13f
                setPadding(0, dp(20), 0, 0)
            },
            matchWidthWrapHeight()
        )

        setContentView(root)
    }

    private fun addStep(parent: LinearLayout, textId: Int) {
        parent.addView(
            TextView(this).apply {
                text = getString(textId)
                textSize = 15f
                setPadding(0, dp(5), 0, dp(5))
            },
            matchWidthWrapHeight()
        )
    }

    private fun actionButton(textId: Int, action: () -> Unit): Button =
        Button(this).apply {
            text = getString(textId)
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun openInputMethodSettings() {
        try {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.settings_unavailable, Toast.LENGTH_LONG).show()
        }
    }

    private fun showKeyboardPicker() {
        val manager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        manager.showInputMethodPicker()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun matchWidthWrapHeight() =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
}
