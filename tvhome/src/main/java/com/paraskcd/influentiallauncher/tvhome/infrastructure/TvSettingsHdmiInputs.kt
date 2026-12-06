// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import android.content.Context
import android.media.tv.TvInputManager
import android.provider.Settings
import com.paraskcd.couchremote.remote.domain.TvInputs
import com.paraskcd.influentiallauncher.tvhome.application.InputLabels
import com.paraskcd.influentiallauncher.tvhome.domain.model.HdmiInput
import com.paraskcd.influentiallauncher.tvhome.domain.ports.HdmiInputs
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class TvSettingsHdmiInputs @Inject constructor(@param:ApplicationContext private val context: Context) : HdmiInputs {
    override fun all(): List<HdmiInput> {
        val labels = InputLabels.parse(Settings.Secure.getString(context.contentResolver, CUSTOM_LABELS_SETTING))
        val manager = context.getSystemService(TvInputManager::class.java)
        return TvInputs.HDMI_INPUTS.mapNotNull { port ->
            val inputId = TvInputs.hdmiInputId(port) ?: return@mapNotNull null
            val state = runCatching { manager?.getInputState(inputId) }.getOrNull()
            HdmiInput(port, inputId, labels[inputId], state == TvInputManager.INPUT_STATE_CONNECTED)
        }
    }

    private companion object {
        const val CUSTOM_LABELS_SETTING = "tv_input_custom_labels"
    }
}
