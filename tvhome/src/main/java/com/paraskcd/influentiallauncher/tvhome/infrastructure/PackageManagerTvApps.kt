// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.paraskcd.influentiallauncher.tvhome.domain.model.TvApp
import com.paraskcd.influentiallauncher.tvhome.domain.ports.TvApps
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PackageManagerTvApps @Inject constructor(@param:ApplicationContext private val context: Context) : TvApps {
    override fun installed(): List<TvApp> {
        val manager = context.packageManager
        val launchable = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        return manager.queryIntentActivities(launchable, 0)
            .map { TvApp(it.activityInfo.packageName, it.activityInfo.name, it.loadLabel(manager).toString()) }
            .sortedBy { it.label.lowercase() }
    }

    override fun open(app: TvApp) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
            .setComponent(ComponentName(app.packageName, app.activityName))
        start(intent)
    }

    override fun openSettings() = start(Intent(Settings.ACTION_SETTINGS))

    private fun start(intent: Intent) {
        runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}
