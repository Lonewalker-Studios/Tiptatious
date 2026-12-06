package com.lonewalkerstudios.tiptatious.ui

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.SeekBar
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.google.android.material.color.MaterialColors
import com.lonewalkerstudios.tiptatious.MainActivity
import com.lonewalkerstudios.tiptatious.R
import com.lonewalkerstudios.tiptatious.ThemeMode
import com.lonewalkerstudios.tiptatious.ThemeSettings
import java.util.Locale

/** Lets the user pick the app background: follow system, light, dark or a custom color. */
class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private lateinit var preview: View
    private lateinit var hexEdit: EditText
    private lateinit var sliders: List<SeekBar>

    /** Guards against listeners firing while the UI is updated from code. */
    private var updating = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val context = requireContext()
        val group: RadioGroup = view.findViewById(R.id.themeGroup)
        val customSection: View = view.findViewById(R.id.customSection)
        preview = view.findViewById(R.id.colorPreview)
        hexEdit = view.findViewById(R.id.hexEdit)
        sliders = listOf(
            view.findViewById(R.id.redBar),
            view.findViewById(R.id.greenBar),
            view.findViewById(R.id.blueBar),
        )

        val mode = ThemeSettings.mode(context)
        group.check(
            when (mode) {
                ThemeMode.SYSTEM -> R.id.themeSystem
                ThemeMode.LIGHT -> R.id.themeLight
                ThemeMode.DARK -> R.id.themeDark
                ThemeMode.CUSTOM -> R.id.themeCustom
            }
        )
        customSection.isVisible = mode == ThemeMode.CUSTOM
        showColor(ThemeSettings.customColor(context))

        group.setOnCheckedChangeListener { _, checkedId ->
            val newMode = when (checkedId) {
                R.id.themeLight -> ThemeMode.LIGHT
                R.id.themeDark -> ThemeMode.DARK
                R.id.themeCustom -> ThemeMode.CUSTOM
                else -> ThemeMode.SYSTEM
            }
            customSection.isVisible = newMode == ThemeMode.CUSTOM
            ThemeSettings.setMode(context, newMode)
            applyTheme()
        }

        buildSwatches(view.findViewById(R.id.swatchContainer))

        sliders.forEach { bar ->
            bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (!fromUser || updating) return
                    val color = Color.rgb(sliders[0].progress, sliders[1].progress, sliders[2].progress)
                    // Update the background live; switch light/dark text when the drag ends.
                    setColor(color, applyNightMode = false)
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) = applyTheme()
            })
        }

        hexEdit.afterTextChanged { text ->
            if (updating) return@afterTextChanged
            parseHex(text)?.let { setColor(it, applyNightMode = true) }
        }
    }

    private fun buildSwatches(container: LinearLayout) {
        val size = resources.getDimensionPixelSize(R.dimen.swatch_size)
        val margin = resources.getDimensionPixelSize(R.dimen.swatch_margin)
        val outline = MaterialColors.getColor(container, com.google.android.material.R.attr.colorOutline)
        ThemeSettings.PRESETS.toList().chunked(6).forEach { rowColors ->
            val row = LinearLayout(requireContext()).apply { orientation = LinearLayout.HORIZONTAL }
            rowColors.forEach { color ->
                row.addView(View(requireContext()).apply {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(color)
                        setStroke(resources.getDimensionPixelSize(R.dimen.swatch_stroke), outline)
                    }
                    contentDescription = hex(color)
                    setOnClickListener { setColor(color, applyNightMode = true) }
                }, LinearLayout.LayoutParams(size, size).apply { setMargins(margin, margin, margin, margin) })
            }
            container.addView(row)
        }
    }

    private fun setColor(color: Int, applyNightMode: Boolean) {
        ThemeSettings.setCustomColor(requireContext(), color)
        showColor(color)
        if (applyNightMode) applyTheme() else (activity as? MainActivity)?.applyBackground()
    }

    private fun applyTheme() {
        (activity as? MainActivity)?.applyBackground()
        ThemeSettings.applyNightMode(requireContext())
    }

    private fun showColor(color: Int) {
        updating = true
        (preview.background?.mutate() as? GradientDrawable)?.setColor(color)
        sliders[0].progress = Color.red(color)
        sliders[1].progress = Color.green(color)
        sliders[2].progress = Color.blue(color)
        val text = hex(color)
        if (!hexEdit.text.toString().equals(text, ignoreCase = true)) {
            hexEdit.setText(text)
            hexEdit.setSelection(text.length)
        }
        updating = false
    }

    private fun hex(color: Int) = String.format(Locale.US, "#%06X", color and 0xFFFFFF)

    private fun parseHex(text: String): Int? {
        val digits = text.trim().removePrefix("#")
        if (digits.length != 6) return null
        return digits.toIntOrNull(16)?.let { it or 0xFF000000.toInt() }
    }
}
