package com.opentasker.widget

import com.sysadmindoc.ruledeck.widget.*
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.widget.RemoteViews
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.engine.VariableStore
import com.sysadmindoc.ruledeck.core.engine.variables.InMemoryGlobalScope
import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import com.sysadmindoc.ruledeck.core.engine.variables.expandAgainstGlobals
import com.sysadmindoc.ruledeck.standby.StandbyHold
import com.sysadmindoc.ruledeck.core.storage.SUPER_GLOBAL_PROJECT_ID
import com.sysadmindoc.ruledeck.core.widget.WidgetLayoutCodec
import com.sysadmindoc.ruledeck.core.widget.WidgetRenderer
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore

/**
 * A home-screen widget whose content is a [com.sysadmindoc.ruledeck.core.widget.WidgetNode] layout rendered to
 * a Bitmap (so it can carry custom fonts / arbitrary styling). The layout is set when the widget is
 * placed, and updated live from a task via the `Set Widget` action ([updateByName]).
 */
class StyledWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { renderWidget(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, newOptions: Bundle) {
        renderWidget(context, manager, id)
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        ids.forEach { StyledWidgetStore.clear(context, it); forgetDrawn() }
    }

    companion object {
        // Cap the rendered bitmap. Generous so a wide one-line widget (big font, many glyphs) can be
        // drawn at full width instead of being clamped and wrapping; a widget can't exceed the screen
        // anyway, so this only lifts the artificial limit.
        private const val MAX_PX = 2880

        /** What each placed widget was last drawn from; lost with the process, so a new start draws all. */
        private val drawn = java.util.concurrent.ConcurrentHashMap<Int, String>()

        /** Makes the next [refreshAll] draw every widget again: a font file was added, replaced or removed. */
        fun forgetDrawn() = drawn.clear()

        /** Everything a widget's picture and tap are made of, as one text. */
        internal fun drawnFrom(layoutJson: String?, wPx: Int, hPx: Int, tapName: String, legacyTapId: Long): String =
            "$wPx×$hPx\u0000$tapName\u0000$legacyTapId\u0000${layoutJson.orEmpty()}"

        /**
         * Draws widget [id] and hands the picture to the launcher. With [onlyIfChanged] a widget
         * whose layout, values, size and tap are what they were at the last drawing is left alone:
         * `widget.refresh` runs every minute for 21 widgets, of which the minute changes a few —
         * each of the others cost a bitmap, a transfer to the launcher and a redraw there.
         */
        fun renderWidget(context: Context, manager: AppWidgetManager, id: Int, onlyIfChanged: Boolean = false) {
            val dm = context.resources.displayMetrics
            val opts = manager.getAppWidgetOptions(id)
            val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250).coerceAtLeast(40)
            val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 120).coerceAtLeast(40)
            val wPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, wDp.toFloat(), dm).toInt().coerceIn(1, MAX_PX)
            val hPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, hDp.toFloat(), dm).toInt().coerceIn(1, MAX_PX)

            // Pull model: a template-bound slot renders its template, expanded against the current
            // persisted globals (`%DT_*` etc.) right here — no task run needed. Otherwise the static layout.
            val templateName = StyledWidgetStore.getTemplate(context, id)
            val layoutJson = if (templateName != null) {
                TemplateStore.get(templateName)?.let { expandGlobals(it, context) }
            } else {
                StyledWidgetStore.getLayout(context, id)
            }
            val tapName = StyledWidgetStore.getTapTaskName(context, id)
            val legacyTapId = StyledWidgetStore.getTapTask(context, id)
            val from = drawnFrom(layoutJson, wPx, hPx, tapName, legacyTapId.toLong())
            if (onlyIfChanged && drawn[id] == from) return
            val node = layoutJson?.let { WidgetLayoutCodec.decode(it) } ?: WidgetLayoutCodec.PLACEHOLDER
            val renderer = WidgetRenderer(dm.density) { ThemeStore.typeface(it) }
            val bitmap = runCatching { renderer.render(node, wPx, hPx) }.getOrNull()

            val views = RemoteViews(context.packageName, R.layout.styled_widget)
            if (bitmap != null) views.setImageViewBitmap(R.id.styled_widget_image, bitmap)

            // Prefer the task NAME (survives bundle re-imports that change ids); fall back to a legacy id.
            if (tapName.isNotBlank() || legacyTapId > 0) {
                val intent = Intent(context, TaskRunActivity::class.java).apply {
                    if (tapName.isNotBlank()) putExtra(TaskRunActivity.EXTRA_TASK_NAME, tapName)
                    else putExtra(TaskRunActivity.EXTRA_TASK_ID, legacyTapId)
                    putExtra(TaskRunActivity.EXTRA_SOURCE, TaskRunActivity.SOURCE_WIDGET)
                    // Our own widget: its tap runs without the shortcut question (ShortcutGate).
                    ShortcutGate.seal(context, this)
                }
                val pi = PendingIntent.getActivity(
                    context, id, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                views.setOnClickPendingIntent(R.id.styled_widget_image, pi)
            }
            manager.updateAppWidget(id, views)
            // A picture that could not be drawn is tried again at the next refresh.
            if (bitmap != null) drawn[id] = from else drawn.remove(id)
        }

        /** Set the layout of every placed widget bound to [name] and re-render. Returns how many updated. */
        fun updateByName(context: Context, name: String, layoutJson: String): Int {
            val manager = AppWidgetManager.getInstance(context)
            val ids = StyledWidgetStore.idsForName(context, name)
            ids.forEach {
                StyledWidgetStore.setLayout(context, it, layoutJson)
                renderWidget(context, manager, it)
            }
            return ids.size
        }

        /** What [refreshAll] answers when the redraw was put aside until the always-on clock leaves. */
        const val WAITS = -1

        /** Pull model: re-render every placed styled widget (template-bound ones pull fresh `%var` values). */
        fun refreshAll(context: Context): Int {
            // Under the always-on clock nobody sees the home screen: one redraw, when the clock leaves.
            val app = context.applicationContext
            if (StandbyHold.putAside("widget.refresh") { refreshAll(app) }) return WAITS
            val manager = AppWidgetManager.getInstance(context)
            val ids = StyledWidgetStore.allIds(context)
            val entries = ids.map { id ->
                renderWidget(context, manager, id, onlyIfChanged = true)
                val name = StyledWidgetStore.getName(context, id)
                val template = StyledWidgetStore.getTemplate(context, id)
                val label = when {
                    name.isNotBlank() && template != null -> "$name ← $template"
                    name.isNotBlank() -> name
                    template != null -> template
                    else -> "#$id"
                }
                // isPull = template-bound → re-expands globals every tick; a static layout never updates.
                com.sysadmindoc.ruledeck.core.engine.WidgetRefreshLog.Entry(label, template != null)
            }
            com.sysadmindoc.ruledeck.core.engine.WidgetRefreshLog.record(entries)
            return ids.size
        }

        /**
         * Expand `%vars` in a template against all persisted globals (super + every project), merged.
         * With a [context], a template naming `%JIKAN_*` also gets 白い熊 時間's values ([JikanValues]).
         */
        internal fun expandGlobals(raw: String, context: Context? = null): String {
            val jikan = if (context == null) emptyMap() else com.sysadmindoc.ruledeck.core.widget.JikanValues.resolve(context, raw)
            // Nothing to lay over the variables: the table every scene shares, instead of a copy of
            // all of them — over a thousand — for each widget at each refresh.
            if (jikan.isEmpty()) return expandAgainstGlobals(raw)
            val scope = InMemoryGlobalScope()
            PersistentGlobalScope.snapshotAll().forEach { (k, v) -> scope.set(SUPER_GLOBAL_PROJECT_ID, k, v) }
            jikan.forEach { (k, v) -> scope.set(SUPER_GLOBAL_PROJECT_ID, k, v) }
            return runCatching { VariableStore(scope, SUPER_GLOBAL_PROJECT_ID).expand(raw) }.getOrDefault(raw)
        }
    }
}
