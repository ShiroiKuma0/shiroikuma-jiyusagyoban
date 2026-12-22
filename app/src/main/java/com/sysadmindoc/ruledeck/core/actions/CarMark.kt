package com.sysadmindoc.ruledeck.core.actions

import android.content.Context
import android.net.Uri
import android.os.Bundle
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

/**
 * The mark in the car while a memo records: 白い熊 車 draws a microphone in its bar when it is told
 * `car_mark` / `recording` / `on`, and takes it away on `off`, after `limit_s` without news, or
 * when the car session ends (docs/sister-app-contract-run-task.md). Sent for every memo, whatever
 * started it. Nothing here may delay or fail a recording: the calls run on a thread of their own
 * and every failure — 車 not installed, no car, an older 車 — is only logged.
 */
object CarMark {
    private const val TAG = "CarMark"
    private const val AUTHORITY = "shiroikuma.kuruma.automation"
    private const val METHOD = "car_mark"
    private const val LIMIT_S = 600
    private const val AGAIN_S = 240L // well inside the limit, so the mark never goes out mid-memo

    private val worker = Executors.newSingleThreadScheduledExecutor { r -> Thread(r, "car-mark").apply { isDaemon = true } }
    private var again: ScheduledFuture<*>? = null

    @Synchronized
    fun recording(app: Context, on: Boolean) {
        val ctx = app.applicationContext
        again?.cancel(false)
        again = null
        if (on) {
            again = worker.scheduleWithFixedDelay({ send(ctx, true) }, 0, AGAIN_S, TimeUnit.SECONDS)
        } else {
            worker.execute { send(ctx, false) }
        }
    }

    private fun send(ctx: Context, on: Boolean) {
        val answer = runCatching {
            val extras = Bundle().apply {
                putString("mark", "recording")
                putString("state", if (on) "on" else "off")
                if (on) putInt("limit_s", LIMIT_S)
            }
            ctx.contentResolver.call(Uri.parse("content://$AUTHORITY"), METHOD, null, extras)?.getString("result") ?: "no answer"
        }.getOrElse { "failed: ${it.message}" }
        AppLogger.info(TAG, "car_mark recording ${if (on) "on" else "off"} → $answer")
    }
}
