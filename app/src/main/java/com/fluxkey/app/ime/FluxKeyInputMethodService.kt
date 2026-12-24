package com.fluxkey.app.ime

import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.fluxkey.app.R

/**
 * Phase 1 technical spike only.
 *
 * This service proves that Android can bind FluxKey as a system IME and that the active
 * InputConnection can receive an explicitly selected test character. It is not the
 * randomized production keyboard.
 */
class FluxKeyInputMethodService : InputMethodService() {

    private var statusView: TextView? = null

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setBackgroundColor(0xFFF1F3F5.toInt())
        }

        root.addView(
            TextView(this).apply {
                text = getString(R.string.test_keyboard_title)
                textSize = 18f
                setTextColor(0xFF17212B.toInt())
            },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(
            TextView(this).apply {
                text = getString(R.string.test_keyboard_description)
                textSize = 13f
                setTextColor(0xFF49545F.toInt())
                setPadding(0, dp(5), 0, dp(10))
            },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(
            Button(this).apply {
                text = getString(R.string.test_key)
                isAllCaps = false
                minHeight = dp(52)
                setOnClickListener { commitTestCharacter() }
            },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        statusView = TextView(this).apply {
            textSize = 12f
            setTextColor(0xFF49545F.toInt())
            setPadding(0, dp(6), 0, 0)
        }
        root.addView(
            statusView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        return root
    }

    private fun commitTestCharacter() {
        val connection = currentInputConnection
        if (connection == null) {
            statusView?.setText(R.string.test_no_editor)
            return
        }

        val accepted = connection.commitText("F", 1)
        statusView?.setText(
            if (accepted) R.string.test_commit_ok else R.string.test_commit_failed
        )
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
