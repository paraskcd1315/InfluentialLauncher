// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import android.content.Context
import android.content.Intent
import android.media.tv.TvContract
import com.paraskcd.influentiallauncher.tvhome.domain.ports.TvInputSwitcher
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class TvContractInputSwitcher @Inject constructor(@param:ApplicationContext private val context: Context) : TvInputSwitcher {
    override fun switchTo(inputId: String) {
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(TvContract.buildChannelUriForPassthroughInput(inputId), TvContract.Channels.CONTENT_ITEM_TYPE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}
