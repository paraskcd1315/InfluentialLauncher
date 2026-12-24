// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.application

/** Lets a held arrow key repeat only after a real hold, so a slow frame never turns one press into several moves. */
class HeldKeyPace {
    private var lastMove = 0L

    fun accepts(repeat: Int, downAt: Long, eventAt: Long, now: Long): Boolean {
        val early = eventAt - downAt < HOLD_MS || now - lastMove < STEP_MS
        if (repeat > 0 && (early || now - eventAt > STALE_MS)) return false
        lastMove = now
        return true
    }

    private companion object {
        const val HOLD_MS = 650L
        const val STEP_MS = 120L
        const val STALE_MS = 150L
    }
}
