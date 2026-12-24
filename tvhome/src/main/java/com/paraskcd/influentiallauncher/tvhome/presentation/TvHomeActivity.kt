// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf
import com.paraskcd.influentiallauncher.tvhome.application.HeldKeyPace
import com.paraskcd.influentiallauncher.tvhome.presentation.screens.TvHomeScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TvHomeActivity : ComponentActivity() {
    private val homePresses = mutableIntStateOf(0)
    private val pace = HeldKeyPace()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(null)
        setContent { TvHomeScreen(homePresses = homePresses.intValue) }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val move = event.action == KeyEvent.ACTION_DOWN && event.keyCode in ARROWS
        if (move && !pace.accepts(event.repeatCount, event.downTime, event.eventTime, SystemClock.uptimeMillis())) return true
        return super.dispatchKeyEvent(event)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homePresses.intValue++
    }

    private companion object {
        val ARROWS = KeyEvent.KEYCODE_DPAD_UP..KeyEvent.KEYCODE_DPAD_RIGHT
    }
}
