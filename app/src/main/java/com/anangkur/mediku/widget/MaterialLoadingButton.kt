package com.anangkur.mediku.widget

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.anangkur.mediku.R

/**
 * Rounded button driven by the `mlb_*` attributes the app's layouts use, with a simple
 * progress state (`showProgress()` / `hideProgress()`).
 *
 * Vendored replacement for `com.github.anangkur:Material-Loading-Button`, which is JitPack-only and
 * built from a private repository (so it cannot be resolved by anyone outside the author's account).
 */
class MaterialLoadingButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.buttonStyle
) : AppCompatButton(context, attrs, defStyleAttr) {

    private var savedText: CharSequence = ""
    private val progressDrawable = CircularProgressDrawable(context).apply {
        strokeWidth = 4f
        centerRadius = 16f
    }

    init {
        if (attrs != null) {
            val a = context.obtainStyledAttributes(attrs, R.styleable.MaterialLoadingButton)
            try {
                val radius = a.getDimension(R.styleable.MaterialLoadingButton_mlb_cornerRadius, 0f)
                val defaultColor = a.getColor(R.styleable.MaterialLoadingButton_mlb_defaultColor, 0)
                if (a.hasValue(R.styleable.MaterialLoadingButton_mlb_textColor)) {
                    setTextColor(a.getColor(R.styleable.MaterialLoadingButton_mlb_textColor, 0))
                }
                a.getString(R.styleable.MaterialLoadingButton_mlb_textButton)?.let { text = it }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = radius
                    setColor(defaultColor)
                }
            } finally {
                a.recycle()
            }
        }
        progressDrawable.setColorSchemeColors(currentTextColor)
    }

    /** Replaces the label with an indeterminate spinner and blocks further clicks. */
    fun showProgress() {
        if (progressDrawable.isRunning) return
        savedText = text
        text = ""
        setCompoundDrawablesRelativeWithIntrinsicBounds(progressDrawable, null, null, null)
        progressDrawable.start()
        isEnabled = false
    }

    /** Restores the label saved by [showProgress]. */
    fun hideProgress() {
        if (!progressDrawable.isRunning) return
        progressDrawable.stop()
        setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null)
        text = savedText
        isEnabled = true
    }
}
