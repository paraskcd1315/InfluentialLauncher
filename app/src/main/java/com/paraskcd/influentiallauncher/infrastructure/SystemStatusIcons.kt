// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.infrastructure

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import com.paraskcd.influentiallauncher.shellaccess.domain.model.ShellState
import com.paraskcd.influentiallauncher.shellaccess.domain.ports.ShellAccess
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemStatusIcons @Inject constructor(
    @ApplicationContext context: Context,
    private val shell: ShellAccess
) {
    private val prefs = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
    private val lock = Mutex()

    suspend fun show(mode: Mode?) = lock.withLock {
        if (shell.state.value !is ShellState.Ready) return@withLock
        val list = when (mode) {
            Mode.ClockOnly -> StatusSlots.joinToString(",")
            Mode.IconsOnly -> ClockSlot
            Mode.Everything, null -> null
        }
        if (list == null) restore() else apply(list)
    }

    private suspend fun apply(list: String) {
        if (!prefs.getBoolean(KeyApplied, false)) {
            val original = shell.run("settings get secure $Setting").out.trim()
            prefs.edit {
                putString(KeyOriginal, original.takeUnless { it.isEmpty() || it == "null" })
                putBoolean(KeyApplied, true)
            }
        }
        if (prefs.getString(KeyCurrent, null) == list) return
        shell.run("settings put secure $Setting $list")
        prefs.edit { putString(KeyCurrent, list) }
    }

    private suspend fun restore() {
        if (!prefs.getBoolean(KeyApplied, false)) return
        val original = prefs.getString(KeyOriginal, null)
        val command = if (original == null) "settings delete secure $Setting" else "settings put secure $Setting $original"
        runCatching { shell.run(command) }.onFailure { Log.w(LogTag, "restoring the status icons failed", it) }
        prefs.edit {
            remove(KeyApplied)
            remove(KeyOriginal)
            remove(KeyCurrent)
        }
    }

    enum class Mode { ClockOnly, IconsOnly, Everything }

    private companion object {
        const val LogTag = "SystemStatusIcons"
        const val PrefsName = "system_status_icons"
        const val KeyApplied = "applied"
        const val KeyOriginal = "original"
        const val KeyCurrent = "current"
        const val Setting = "icon_blacklist"
        const val ClockSlot = "clock"
        val StatusSlots = listOf(
            "batteryshare", "no_calling", "call_strength", "alarm_clock", "rotate", "headset", "data_saver", "ime",
            "sync_failing", "sync_active", "nfc", "tty", "speakerphone", "cdma_eri", "data_connection",
            "phone_evdo_signal", "phone_signal", "secure", "managed_profile", "connected_display", "vpn", "bluetooth",
            "camera", "microphone", "location", "mute", "volume", "zen", "screen_record", "cast", "ethernet",
            "satellite", "hotspot", "stacked_mobile", "mobile", "wifi", "airplane", "battery", "sensors_off"
        )
    }
}
