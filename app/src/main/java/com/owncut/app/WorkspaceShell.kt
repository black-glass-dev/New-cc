package com.owncut.app

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.abs

/**
 * Persistent workspace chrome for the Cinema Cut editor.
 *
 * Original design: one always-visible page strip with exactly five pages, a page-panel registry that
 * only ever changes view visibility (the live viewer and the timeline are never rebuilt), and an
 * inspector container that presents editor panels inline — never as a full-screen dialog.
 *
 * Nothing here mutates timeline data or calls the engine; it is layout and selection state only.
 */
internal enum class WorkspacePage(val group: String, val labelRes: Int, val icon: StudioIcon) {
    MEDIA("Media", R.string.page_media, StudioIcon.MEDIA),
    EDIT("Edit", R.string.page_edit, StudioIcon.EDIT),
    COLOR("Color", R.string.page_color, StudioIcon.COLOR),
    AUDIO("Audio", R.string.page_audio, StudioIcon.AUDIO),
    EXPORT("Export", R.string.page_export, StudioIcon.EXPORT);

    companion object {
        /** Switcher order, left to right. Qualified entries: a companion cannot use bare entry names. */
        val ordered: List<WorkspacePage> =
            listOf(WorkspacePage.MEDIA, WorkspacePage.EDIT, WorkspacePage.COLOR, WorkspacePage.AUDIO, WorkspacePage.EXPORT)

        /** Secondary tool drawer. A panel group, not a page: no tab represents it. */
        const val TOOLS = "Tools"

        /** The tab a panel group highlights. */
        fun pageFor(raw: String?): WorkspacePage =
            ordered.firstOrNull { it.group == normalize(raw) } ?: WorkspacePage.EDIT

        /**
         * Legacy keys and non-page states mapped onto a panel group.
         * Deliver was the render page (now Export); Flow is a status chip (its route text lives on Edit).
         */
        fun normalize(raw: String?): String = when (raw) {
            null -> WorkspacePage.EDIT.group
            "Deliver" -> WorkspacePage.EXPORT.group
            "Flow" -> WorkspacePage.EDIT.group
            else -> raw
        }
    }
}

/**
 * The five-page switcher. It lives in fixed chrome above the stage, so switching pages never rebuilds
 * it and the selected tab always reflects where the user is.
 */
internal class WorkspaceTabStrip(
    private val activity: Activity,
    buttonFactory: (String, StudioIcon, () -> Unit) -> Button,
    onSelect: (String) -> Unit,
) {
    private fun dp(value: Int) = StudioUi.dp(activity, value)
    val view = LinearLayout(activity).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    private val tabs = LinkedHashMap<WorkspacePage, Button>()

    init {
        for (page in WorkspacePage.ordered) {
            val tab = buttonFactory(AppLanguage.text(page.labelRes), page.icon) { onSelect(page.group) }.apply {
                contentDescription = AppLanguage.text(page.labelRes)
                tooltipText = contentDescription
                isAllCaps = false
            }
            tabs[page] = tab
            view.addView(tab, LinearLayout.LayoutParams(0, dp(52), 1f).apply { setMargins(dp(3), dp(6), dp(3), dp(6)) })
        }
    }

    /** Highlights exactly one tab, or none while the Tools drawer is open over the Edit page. */
    fun select(raw: String?) {
        val page = WorkspacePage.pageFor(raw)
        val drawer = WorkspacePage.normalize(raw) == WorkspacePage.TOOLS
        for ((key, tab) in tabs) tab.isSelected = !drawer && key == page
    }
}

/**
 * Maps a panel group to the views belonging to it. [apply] only toggles visibility, which is what keeps
 * the single AspectRatioTextureView and the single TimelineView instance alive across page changes.
 */
internal class PagePanelRegistry {
    private val panels = LinkedHashMap<String, MutableList<View>>()

    fun register(group: String, vararg views: View) {
        panels.getOrPut(group) { mutableListOf() }.addAll(views)
    }

    fun groups(): Set<String> = panels.keys

    fun apply(group: String) {
        for ((key, views) in panels) {
            val next = if (key == group) View.VISIBLE else View.GONE
            for (view in views) if (view.visibility != next) view.visibility = next
        }
    }
}

/**
 * Hosts every editor panel inline, in one of two presentations of the same container:
 *  - [Layout.BOTTOM_SHEET]: portrait and short windows. Slides up over the bottom of the stage,
 *    drag the grab handle down to dismiss; the viewer stays partly visible above it.
 *  - [Layout.RIGHT_COLUMN]: wide landscape. A fixed side column, so viewer and timeline never get
 *    covered and the panel can stay open while the user scrubs.
 *
 * The container is built once; the shell only changes where it is attached and its size policy.
 */
internal class InspectorContainer(
    private val activity: Activity,
    private val closeLabel: String,
    private val onClose: () -> Unit,
) {
    enum class Layout { BOTTOM_SHEET, RIGHT_COLUMN }

    private fun dp(value: Int) = StudioUi.dp(activity, value)

    private val grab = View(activity).apply { background = StudioUi.shape(activity, StudioUi.border, 3) }
    private val titleView: TextView = StudioUi.label(activity, "", 17f)
    private val targetView: TextView = StudioUi.label(activity, "", 12f, secondary = true)
    private val body = FrameLayout(activity)
    private val actions = LinearLayout(activity).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(0, dp(8), 0, 0)
    }
    private val placeholder: TextView = StudioUi.label(activity, "", 13f, secondary = true)

    /** The panel itself; the shell decides where it is attached. */
    val view = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        background = StudioUi.shape(activity, StudioUi.surface, 22)
        setPadding(dp(16), dp(8), dp(16), dp(12))
        isClickable = true
        visibility = View.GONE
    }

    var layout: Layout = Layout.BOTTOM_SHEET
        private set
    var isOpen: Boolean = false
        private set
    private var lastSpec: PanelSpec? = null
    private var lastTarget: String? = null

    init {
        val closeButton = Button(activity).apply {
            text = closeLabel
            isAllCaps = false
            setTextColor(StudioUi.text)
            background = StudioUi.shape(activity, StudioUi.raised, 14)
            minimumHeight = dp(48)
            contentDescription = closeLabel
            tooltipText = closeLabel
            setOnClickListener { onClose() }
        }
        val textColumn = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        textColumn.addView(titleView, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        textColumn.addView(targetView, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        val header = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(textColumn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(
            closeButton,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)).apply { leftMargin = dp(8) },
        )
        view.addView(grab, LinearLayout.LayoutParams(dp(40), dp(4)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            bottomMargin = dp(6)
        })
        view.addView(header, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        view.addView(body, LinearLayout.LayoutParams(-1, dp(220)))
        view.addView(actions, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        body.addView(placeholder, FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
        installDragToClose()
        applyLayout(Layout.BOTTOM_SHEET)
    }

    /** Sheet mode only: pull the panel down past a third of its height and it closes. */
    private fun installDragToClose() {
        var downY = 0f
        var dragged = 0f
        grab.setOnTouchListener { _, event ->
            if (layout != Layout.BOTTOM_SHEET) return@setOnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> { downY = event.rawY; dragged = 0f; view.animate().cancel(); true }
                MotionEvent.ACTION_MOVE -> {
                    dragged = abs(event.rawY - downY).let { if (event.rawY > downY) it else 0f }
                    view.translationY = dragged
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (dragged > view.height / 3f) dismiss(animated = true) else settleOpen()
                    true
                }
                else -> false
            }
        }
    }

    private fun settleOpen() {
        if (layout == Layout.BOTTOM_SHEET && isOpen) {
            view.animate().translationY(0f).setDuration(160).setInterpolator(DecelerateInterpolator(1.4f)).start()
        }
    }

    /** Re-applies size and animation policy. Safe to call while a panel is showing (after rotation). */
    fun applyLayout(next: Layout) {
        val changed = next != layout
        layout = next
        when (next) {
            Layout.BOTTOM_SHEET -> {
                grab.visibility = View.VISIBLE
                view.elevation = dp(12).toFloat()
                body.layoutParams = LinearLayout.LayoutParams(-1, sheetBodyHeight())
                if (!isOpen) view.translationY = 0f
            }
            Layout.RIGHT_COLUMN -> {
                grab.visibility = View.GONE
                view.elevation = 0f
                view.translationY = 0f
                view.alpha = 1f
                body.layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
            }
        }
        view.requestLayout()
        if (changed && isOpen) reopen()
    }

    private fun sheetBodyHeight(): Int {
        val screen = activity.resources.displayMetrics.heightPixels
        return (screen * 0.42f).toInt().coerceIn(dp(200), dp(420))
    }

    /** Column width for wide layouts: fixed target, capped so the timeline keeps most of the width. */
    fun columnWidth(): Int {
        val screen = activity.resources.displayMetrics.widthPixels
        return dp(320).coerceAtMost((screen * 0.40f).toInt()).coerceAtLeast(dp(240))
    }

    fun present(spec: PanelSpec, target: String?) {
        lastSpec = spec
        lastTarget = target
        titleView.text = spec.title
        targetView.text = target.orEmpty()
        targetView.visibility = if (target.isNullOrEmpty()) View.GONE else View.VISIBLE
        placeholder.visibility = View.GONE
        body.removeAllViews()
        val content = spec.content
        (content.parent as? ViewGroup)?.removeView(content)
        val scrollable = if (content is ScrollView) content else ScrollView(activity).apply {
            isVerticalScrollBarEnabled = false
            addView(content)
        }
        body.addView(scrollable, FrameLayout.LayoutParams(-1, -1))
        actions.removeAllViews()
        spec.actions.forEachIndexed { index, action ->
            actions.addView(
                Button(activity).apply {
                    text = action.label
                    isAllCaps = false
                    setTextColor(if (index == 0) Color.WHITE else StudioUi.text)
                    background = StudioUi.shape(
                        activity,
                        if (index == 0) StudioUi.accent else StudioUi.raised,
                        14,
                    )
                    minHeight = dp(48)
                    setOnClickListener { action.run(); onClose() }
                },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(dp(4), 0, dp(4), 0)
                },
            )
        }
        open()
    }

    /** Text shown when no panel is open; only visible in the wide right-column layout. */
    fun showPlaceholder(message: String) {
        placeholder.text = message
        if (!isOpen) placeholder.visibility = View.VISIBLE
    }

    private fun open() {
        view.visibility = View.VISIBLE
        when (layout) {
            Layout.BOTTOM_SHEET -> if (!isOpen) {
                isOpen = true
                view.translationY = dp(480).toFloat()
                view.animate().translationY(0f).setDuration(280)
                    .setInterpolator(android.view.animation.PathInterpolator(0.2f, 0.8f, 0.2f, 1f)).start()
            } else settleOpen()
            Layout.RIGHT_COLUMN -> {
                isOpen = true
                view.alpha = 1f
            }
        }
    }

    fun dismiss(animated: Boolean = true) {
        if (!isOpen) return
        isOpen = false
        lastSpec = null
        lastTarget = null
        when (layout) {
            Layout.BOTTOM_SHEET -> {
                view.animate().cancel()
                val offset = if (view.height > 0) view.height.toFloat() else dp(480).toFloat()
                if (animated) {
                    view.animate().translationY(offset).setDuration(200)
                        .setInterpolator(DecelerateInterpolator(2f))
                        .withEndAction { if (!isOpen) view.visibility = View.GONE }
                        .start()
                } else {
                    view.translationY = offset
                    view.visibility = View.GONE
                }
            }
            Layout.RIGHT_COLUMN -> clearColumnBody()
        }
    }

    private fun clearColumnBody() {
        body.removeAllViews()
        body.addView(placeholder, FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
        actions.removeAllViews()
    }

    private fun reopen() {
        val spec = lastSpec ?: return
        if (layout == Layout.BOTTOM_SHEET) {
            // The column body stretches to weight; the sheet needs its fixed height back.
            body.removeAllViews()
            body.addView(placeholder, FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
            present(spec, lastTarget)
        } else {
            clearColumnBody()
            present(spec, lastTarget)
        }
    }

    /** Keep the header honest when the selection changes while a panel is open. */
    fun updateTarget(target: String?) {
        lastTarget = target
        targetView.text = target.orEmpty()
        targetView.visibility = if (target.isNullOrEmpty()) View.GONE else View.VISIBLE
    }
}

/**
 * Small status chip for the read-only Flow route summary. Flow used to be a page; the page model keeps
 * five real destinations, so Flow stays reachable from the chrome without occupying a tab.
 */
internal class FlowStatusChip(activity: Activity, label: String, onTap: () -> Unit) {
    private val dp = { value: Int -> StudioUi.dp(activity, value) }
    val view = LinearLayout(activity).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = StudioUi.shape(activity, StudioUi.raised, 16)
        setPadding(dp(10), dp(5), dp(10), dp(6))
        isClickable = true
        isFocusable = true
    }

    init {
        view.addView(RouteMarkView(activity), LinearLayout.LayoutParams(dp(16), dp(16)).apply { rightMargin = dp(6) })
        view.addView(TextView(activity).apply {
            text = label
            textSize = 12f
            setTextColor(StudioUi.muted)
            letterSpacing = 0.04f
        })
        view.setOnClickListener { onTap() }
        Motion.press(view)
    }
}

/** Compact node-route mark for the Flow chip, drawn here so the chip can be smaller than a StudioButton. */
private class RouteMarkView(context: Activity) : View(context) {
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        val side = minOf(width, height).toFloat()
        if (side <= 0f) return
        ink.color = StudioUi.muted
        ink.strokeWidth = (side / 24f) * 2f
        canvas.save()
        canvas.scale(side / 24f, side / 24f)
        canvas.drawRoundRect(RectF(2f, 2f, 9f, 9f), 2f, 2f, ink)
        canvas.drawRoundRect(RectF(15f, 15f, 22f, 22f), 2f, 2f, ink)
        val route = Path()
        route.moveTo(9f, 5f)
        route.lineTo(19f, 5f)
        route.lineTo(19f, 15f)
        canvas.drawPath(route, ink)
        canvas.restore()
    }
}
