package com.fluxkey.app.app

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.fluxkey.app.R

class TestHostActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(28))
        }

        content.addView(
            TextView(this).apply {
                text = getString(R.string.test_pad_title)
                textSize = 24f
            },
            matchWidthWrapHeight()
        )

        content.addView(
            TextView(this).apply {
                text = getString(R.string.test_pad_intro)
                textSize = 14f
                setPadding(0, dp(10), 0, dp(12))
            },
            matchWidthWrapHeight()
        )

        content.addView(
            Button(this).apply {
                text = getString(R.string.show_picker)
                isAllCaps = false
                setOnClickListener { showKeyboardPicker() }
            },
            matchWidthWrapHeight()
        )

        addField(content, R.string.plain_text_label, R.string.plain_text_hint, InputType.TYPE_CLASS_TEXT)
        addField(content, R.string.numeric_label, R.string.numeric_hint, InputType.TYPE_CLASS_NUMBER)
        addField(content, R.string.phone_label, R.string.phone_hint, InputType.TYPE_CLASS_PHONE)
        addField(
            content,
            R.string.password_label,
            R.string.password_hint,
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        )
        addField(
            content,
            R.string.multiline_label,
            R.string.multiline_hint,
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE,
            multiline = true
        )

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        })
    }

    private fun addField(
        parent: LinearLayout,
        labelId: Int,
        hintId: Int,
        inputType: Int,
        multiline: Boolean = false
    ) {
        parent.addView(
            TextView(this).apply {
                text = getString(labelId)
                textSize = 15f
                setPadding(0, dp(16), 0, dp(4))
            },
            matchWidthWrapHeight()
        )

        parent.addView(
            EditText(this).apply {
                hint = getString(hintId)
                this.inputType = inputType
                if (multiline) {
                    minLines = 3
                    maxLines = 5
                    gravity = Gravity.TOP or Gravity.START
                } else {
                    setSingleLine(true)
                }
            },
            matchWidthWrapHeight()
        )
    }

    private fun showKeyboardPicker() {
        val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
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
