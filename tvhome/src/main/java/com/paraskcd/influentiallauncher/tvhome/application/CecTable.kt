// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.application

import com.paraskcd.influentiallauncher.tvhome.domain.model.CecDevice

object CecTable {
    private const val POWER_ON = 0
    private const val TV_PORT = 0
    private val DEVICE = Regex("""CEC: logical_address: \S+ device_type: (\d+) .*?display_name: (.+?) power_status: (\d+) physical_address: \S+ port_id: (\d+)""")

    fun parse(dump: String): List<CecDevice> = DEVICE.findAll(dump)
        .mapNotNull { match ->
            val (type, name, power, port) = match.destructured
            val portId = port.toIntOrNull() ?: return@mapNotNull null
            if (portId == TV_PORT) null else CecDevice(portId, name.trim(), power.toIntOrNull() == POWER_ON, type.toIntOrNull() ?: -1)
        }
        .distinctBy { it.port }
        .toList()
}
