// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import android.content.Context
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import com.paraskcd.influentiallauncher.tvhome.application.InputLabels
import com.paraskcd.influentiallauncher.tvhome.domain.model.HdmiInput
import com.paraskcd.influentiallauncher.tvhome.domain.ports.CecDevices
import com.paraskcd.influentiallauncher.tvhome.domain.ports.HdmiInputs
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class TvSettingsHdmiInputs @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val cec: CecDevices,
) : HdmiInputs {
    override fun all(): List<HdmiInput> {
        val manager = context.getSystemService(TvInputManager::class.java) ?: return emptyList()
        val inputs = runCatching { manager.tvInputList }.getOrDefault(emptyList())
        val devices = cec.connected()
        return inputs
            .filter { it.type == TvInputInfo.TYPE_HDMI && it.parentId == null && !it.isHidden(context) }
            .map { port ->
                val portLabel = port.loadLabel(context).toString()
                val children = inputs.filter { it.parentId == port.id }
                val device = InputLabels.portNumber(portLabel)?.let { number -> devices.firstOrNull { it.port == number } }
                val name = port.loadCustomLabel(context)?.toString()?.takeIf { it.isNotBlank() }
                    ?: children.firstNotNullOfOrNull { child -> child.loadLabel(context).toString().takeIf(InputLabels::isDeviceName) }
                    ?: device?.name
                val live = (listOf(port) + children).any { runCatching { manager.getInputState(it.id) }.getOrNull() == TvInputManager.INPUT_STATE_CONNECTED }
                HdmiInput(portLabel, port.id, name, live || device?.on == true, device?.type)
            }
            .sortedBy { InputLabels.portNumber(it.port) ?: Int.MAX_VALUE }
    }

    override fun tuner(): String? = runCatching {
        context.getSystemService(TvInputManager::class.java)?.tvInputList?.firstOrNull { it.type == TvInputInfo.TYPE_TUNER && it.parentId == null }?.id
    }.getOrNull()
}
