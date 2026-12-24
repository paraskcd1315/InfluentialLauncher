// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.domain.model

import com.paraskcd.couchremote.protocol.domain.ProtocolConstants

data class PcTile(
    val id: String,
    val title: String,
    val subtitle: String?,
    val installed: Boolean,
    val background: String?,
    val art: Set<String>,
    val faces: Int = 0,
    val accounts: List<PcAccount> = emptyList(),
) {
    val onPs5: Boolean get() = id.startsWith(ProtocolConstants.PS5_TILE_PREFIX)
    val asksAccount: Boolean get() = accounts.size > 1

    /** The same tile, whose id tells the PC which account the person chose. */
    fun openedWith(account: PcAccount): PcTile = copy(id = id + ProtocolConstants.PS5_ACCOUNT_SEPARATOR + account.id)
}
