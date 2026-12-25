package com.sysadmindoc.ruledeck.core.dialog

import android.content.Context
import android.view.View
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import java.util.concurrent.ConcurrentHashMap

/** A live preview shown inside a form: one view, told the form's present values whenever one changes. */
interface FormPreview {
    val view: View
    fun update(values: Map<String, String>)
}

/**
 * What a `preview` field of a `dialog.form` can show, by its `kind`.
 *
 * The form knows nothing about what is previewed: a feature registers a factory under a kind of its
 * own, and a form whose JSON carries `{"type":"preview","kind":"<that kind>"}` asks for one view from
 * it. The form shows the view and hands [FormPreview.update] every value of the form — variable name
 * to value, exactly as OK would return them — once when it opens and again after each change.
 *
 * Register before the form opens and in the process that shows it; the application's start is the
 * place. A kind nobody registered shows nothing.
 */
object FormPreviews {
    private val factories = ConcurrentHashMap<String, (Context) -> FormPreview>()

    /** [factory] makes the preview of [kind]; registering a kind again replaces its factory. */
    fun register(kind: String, factory: (Context) -> FormPreview) {
        factories[kind] = factory
    }

    /**
     * A new preview of [kind], or null when nobody registered that kind. A factory that throws gives
     * null too: a preview that cannot be built must never take the form down with it.
     */
    fun create(kind: String, context: Context): FormPreview? {
        val factory = factories[kind] ?: return null
        return runCatching { factory(context) }
            // Guarded, because a plain JVM test has no Android logging behind it.
            .onFailure { e -> runCatching { AppLogger.warn("FormPreviews", "The preview “$kind” could not be made: ${e.message}") } }
            .getOrNull()
    }
}
