// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import android.content.Context
import android.content.Intent
import android.media.tv.TvContract
import com.paraskcd.influentiallauncher.tvhome.domain.ports.TvInputSwitcher
import com.paraskcd.couchremote.remote.domain.TvInputs
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class TclInputSwitcher @Inject constructor(@param:ApplicationContext private val context: Context) : TvInputSwitcher {
    override fun switchTo(inputId: String) {
        val intent = Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(inputId))
            .setClassName(TvInputs.TV_PACKAGE, TvInputs.TV_ACTIVITY)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }
}
