package com.owncut.app

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.concurrent.Executors

/** New Project screen: name, aspect ratio, resolution and frame rate. Creates a catalog entry and opens the editor. */
class NewProjectActivity : LocalizedActivity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var library: ProjectLibrary
    private lateinit var body: LinearLayout
    /** Created once so a typed name survives option re-renders. */
    private val nameInput: EditText by lazy {
        EditText(this).apply {
            setSingleLine(); hint = AppLanguage.text(R.string.newproject_name); setText(AppLanguage.text(R.string.newproject_default_name))
            setTextColor(StudioUi.text); setHintTextColor(StudioUi.muted); textSize = 17f
            setPadding(dp(16), dp(12), dp(16), dp(12)); background = fieldBackground(StudioUi.surface)
        }
    }
    private lateinit var createButton: Button
    private var busy = false

    private var aspect = "16:9"
    private var aspectCustom = false
    private var resolution = intArrayOf(1920, 1080)
    private var resolutionCustom = false
    private var fps = 24.0
    private var fpsCustom = false

    private val aspectWidth = EditText(this)
    private val aspectHeight = EditText(this)
    private val resWidth = EditText(this)
    private val resHeight = EditText(this)
    private val fpsInput = EditText(this)

    private fun dp(value: Int) = StudioUi.dp(this, value)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        library = ProjectLibrary(filesDir)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(24))
            setBackgroundColor(StudioUi.background)
        }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(StudioUi.background) }
        root.addView(ScrollView(this).apply { addView(body); layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) })
        root.addView(bottomBar(), LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
        render()
    }

    private fun render() {
        body.removeAllViews()
        body.addView(TextView(this).apply {
            text = AppLanguage.text(R.string.newproject_title); textSize = 26f; setTextColor(StudioUi.text)
            setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD))
            setPadding(0, dp(8), 0, dp(14))
        })
        (nameInput.parent as? android.view.ViewGroup)?.removeView(nameInput)
        body.addView(nameInput, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(18) })

        section(R.string.newproject_section_aspect, R.string.newproject_section_aspect_hint)
        val aspects = listOf(
            "16:9" to R.string.newproject_ar_widescreen, "9:16" to R.string.newproject_ar_vertical,
            "1:1" to R.string.newproject_ar_square, "4:5" to R.string.newproject_ar_social,
            "5:4" to R.string.newproject_ar_medium, "3:2" to R.string.newproject_ar_film35,
            "4:3" to R.string.newproject_ar_standard, "21:9" to R.string.newproject_ar_ultrawide,
            "2.35:1" to R.string.newproject_ar_cinematic, "2.39:1" to R.string.newproject_ar_scope,
        )
        grid(aspects.map { (value, sub) -> Choice(value, AppLanguage.text(sub), !aspectCustom && aspect == value) {
            aspect = value; aspectCustom = false; render()
        } })
        body.addView(option(AppLanguage.text(R.string.newproject_custom), AppLanguage.text(R.string.newproject_custom_aspect_sub), aspectCustom) {
            aspectCustom = true; render()
        }, fullWidth())
        if (aspectCustom) {
            body.addView(customRow(aspectWidth, aspectHeight, AppLanguage.text(R.string.newproject_width), AppLanguage.text(R.string.newproject_height)))
        }

        section(R.string.newproject_section_resolution, R.string.newproject_section_resolution_hint)
        val resolutions = listOf(
            (1280 to 720) to R.string.newproject_res_hd, (1920 to 1080) to R.string.newproject_res_fhd,
            (2560 to 1440) to R.string.newproject_res_qhd, (3840 to 2160) to R.string.newproject_res_4k,
        )
        grid(resolutions.map { (dims, sub) -> Choice("${dims.first}×${dims.second}", AppLanguage.text(sub), !resolutionCustom && resolution[0] == dims.first && resolution[1] == dims.second) {
            resolution = intArrayOf(dims.first, dims.second); resolutionCustom = false; render()
        } })
        body.addView(option(AppLanguage.text(R.string.newproject_custom), AppLanguage.text(R.string.newproject_custom_res_sub), resolutionCustom) {
            resolutionCustom = true; render()
        }, fullWidth())
        if (resolutionCustom) {
            resWidth.setText(resolution[0].toString()); resHeight.setText(resolution[1].toString())
            body.addView(customRow(resWidth, resHeight, AppLanguage.text(R.string.newproject_width), AppLanguage.text(R.string.newproject_height)))
        }

        section(R.string.newproject_section_fps, R.string.newproject_section_fps_hint)
        val rates = listOf(
            23.976 to R.string.newproject_fps_film, 24.0 to R.string.newproject_fps_cinematic,
            25.0 to R.string.newproject_fps_pal, 29.97 to R.string.newproject_fps_ntsc,
            30.0 to R.string.newproject_fps_standard, 50.0 to R.string.newproject_fps_smooth,
            59.94 to R.string.newproject_fps_ntsc_hd, 60.0 to R.string.newproject_fps_action,
            120.0 to R.string.newproject_fps_slowmo,
        )
        grid(rates.map { (rate, sub) -> Choice(formatFps(rate) + " fps", AppLanguage.text(sub), !fpsCustom && fps == rate) {
            fps = rate; fpsCustom = false; render()
        } })
        body.addView(option(AppLanguage.text(R.string.newproject_custom), AppLanguage.text(R.string.newproject_custom_fps_sub), fpsCustom) {
            fpsCustom = true; render()
        }, fullWidth())
        if (fpsCustom) {
            fpsInput.apply {
                setText(formatFps(fps)); inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
                setSingleLine(); setTextColor(StudioUi.text); textSize = 17f; gravity = Gravity.CENTER
                setPadding(dp(12), dp(12), dp(12), dp(12)); background = fieldBackground(StudioUi.surface)
            }
            body.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                addView(StudioUi.label(this@NewProjectActivity, AppLanguage.text(R.string.newproject_fps_value), 13f, true))
                detach(fpsInput)
                addView(fpsInput, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
            }, fullWidth().apply { topMargin = dp(8) })
        }
    }

    private fun section(title: Int, hint: Int) {
        body.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.BOTTOM
            addView(StudioUi.label(this@NewProjectActivity, AppLanguage.text(title), 17f).apply {
                setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)); layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            })
            addView(StudioUi.label(this@NewProjectActivity, AppLanguage.text(hint), 12f, true))
        }, fullWidth().apply { topMargin = dp(12); bottomMargin = dp(8) })
    }

    private class Choice(val title: String, val sub: String, val selected: Boolean, val onClick: () -> Unit)

    /** Two-column grid of option cards; each option is at least 48dp tall and keeps its own click action. */
    private fun grid(items: List<Choice>) = grid2(items.map { option(it.title, it.sub, it.selected, it.onClick) })

    private fun grid2(cards: List<View>) {
        var i = 0
        while (i < cards.size) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.addView(cards[i], LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(0, 0, dp(6), dp(8)) })
            if (i + 1 < cards.size) row.addView(cards[i + 1], LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(6), 0, 0, dp(8)) })
            else row.addView(View(this), LinearLayout.LayoutParams(0, -2, 1f))
            body.addView(row, fullWidth())
            i += 2
        }
    }

    private fun option(title: String, sub: String, selected: Boolean, onClick: () -> Unit): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = GradientDrawable().apply {
            setColor(if (selected) StudioUi.selection else StudioUi.surface); cornerRadius = dp(14).toFloat()
            setStroke(dp(if (selected) 2 else 1), if (selected) StudioUi.accent else StudioUi.border)
        }
        minimumHeight = dp(48)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        addView(StudioUi.label(this@NewProjectActivity, title, 17f))
        addView(StudioUi.label(this@NewProjectActivity, sub, 12f, true))
        isClickable = true; isFocusable = true
        setOnClickListener { onClick() }
    }

    private fun customRow(first: EditText, second: EditText, firstHint: String, secondHint: String) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(4), 0, dp(10))
        first.hint = firstHint; second.hint = secondHint
        for (field in listOf(first, second)) {
            field.apply {
                setSingleLine(); inputType = InputType.TYPE_CLASS_NUMBER; gravity = Gravity.CENTER
                setTextColor(StudioUi.text); textSize = 17f; setPadding(dp(12), dp(12), dp(12), dp(12)); background = fieldBackground(StudioUi.surface)
            }
            detach(field)
            addView(field, LinearLayout.LayoutParams(0, -2, 1f))
            if (field === first) addView(TextView(this@NewProjectActivity).apply { text = "×"; setTextColor(StudioUi.muted); setPadding(dp(8), 0, dp(8), 0); textSize = 18f })
        }
    }

    private fun bottomBar() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; setPadding(dp(14), dp(10), dp(14), dp(14)); setBackgroundColor(StudioUi.surface)
        addView(Button(this@NewProjectActivity).apply {
            text = AppLanguage.text(R.string.newproject_cancel); setAllCaps(false); setTextColor(StudioUi.text)
            background = fieldBackground(StudioUi.raised); minimumHeight = dp(48)
            setOnClickListener { if (!busy) finish() }
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(0, 0, dp(8), 0) })
        createButton = Button(this@NewProjectActivity).apply {
            text = AppLanguage.text(R.string.newproject_create); setAllCaps(false); setTextColor(0xFFFFFFFF.toInt())
            background = fieldBackground(StudioUi.accent); minimumHeight = dp(48)
            setOnClickListener { create() }
        }
        addView(createButton, LinearLayout.LayoutParams(0, -2, 2f))
    }

    private fun create() {
        if (busy) return
        val name = nameInput.text.toString().trim()
        if (name.isEmpty() || name.length > 80 || name.any { it.isISOControl() }) { nameInput.error = AppLanguage.text(R.string.newproject_error_name); return }
        val canvas = resolveCanvas() ?: return
        busy = true; createButton.isEnabled = false; createButton.text = AppLanguage.text(R.string.message_521ec4f4e0)
        worker.execute {
            val result = runCatching { library.create(name, null, canvas) }
            runOnUiThread {
                if (isDestroyed || isFinishing) return@runOnUiThread
                result.onSuccess { project ->
                    startActivity(Intent(this, MainActivity::class.java).putExtra(MainActivity.EXTRA_LIBRARY_ID, project.id))
                    finish()
                }.onFailure { error ->
                    busy = false; createButton.isEnabled = true; createButton.text = AppLanguage.text(R.string.newproject_create)
                    nameInput.error = error.message ?: AppLanguage.text(R.string.newproject_error_size)
                }
            }
        }
    }

    /** Builds the canvas from the visible choices, or shows the field error and returns null. */
    private fun resolveCanvas(): ProjectCanvas? {
        val (width, height) = if (resolutionCustom) {
            (resWidth.text.toString().toIntOrNull() ?: 0) to (resHeight.text.toString().toIntOrNull() ?: 0)
        } else resolution[0] to resolution[1]
        val rate = if (fpsCustom) fpsInput.text.toString().toDoubleOrNull() ?: 0.0 else fps
        val aw = aspectWidth.text.toString().toIntOrNull() ?: 0
        val ah = aspectHeight.text.toString().toIntOrNull() ?: 0
        if (aspectCustom && (aw <= 0 || ah <= 0)) { aspectWidth.error = AppLanguage.text(R.string.newproject_error_aspect); return null }
        val shape = if (aspectCustom) "$aw:$ah" else aspect
        val candidate = ProjectCanvas(width, height, rate, shape)
        if (!candidate.valid()) {
            val message = if (rate < 1.0 || rate > 240.0) AppLanguage.text(R.string.newproject_error_fps) else AppLanguage.text(R.string.newproject_error_size)
            if (rate < 1.0 || rate > 240.0) fpsInput.error = message else resWidth.error = message
            return null
        }
        return candidate
    }

    /** Views survive re-renders as fields; remove them from any previous parent before re-adding. */
    private fun detach(view: View) { (view.parent as? android.view.ViewGroup)?.removeView(view) }
    private fun fullWidth() = LinearLayout.LayoutParams(-1, -2)
    private fun fieldBackground(color: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(14).toFloat(); setStroke(dp(1), StudioUi.border) }
    private fun formatFps(value: Double) = if (value % 1.0 == 0.0) value.toInt().toString() else String.format(java.util.Locale.US, "%.3f", value).trimEnd('0')

    override fun onDestroy() { worker.shutdown(); super.onDestroy() }
}
