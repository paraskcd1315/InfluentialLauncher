// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.presentation.utils

import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.lucide.Cable
import com.composables.icons.lucide.Gamepad2
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Monitor
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.Speaker
import com.composables.icons.lucide.Tv
import com.paraskcd.influentiallauncher.tvhome.domain.model.CecDeviceType
import com.paraskcd.influentiallauncher.tvhome.domain.model.HdmiInput

object TileIcons {
    val liveTv: ImageVector get() = Lucide.Tv

    val settings: ImageVector get() = Lucide.Settings

    fun of(input: HdmiInput, pcInputId: String?): ImageVector = when {
        input.inputId == pcInputId -> Lucide.Monitor
        input.deviceType == CecDeviceType.PLAYBACK -> Lucide.Gamepad2
        input.deviceType == CecDeviceType.AUDIO_SYSTEM -> Lucide.Speaker
        input.deviceType == CecDeviceType.TUNER || input.deviceType == CecDeviceType.RECORDER -> Lucide.Tv
        else -> Lucide.Cable
    }
}
