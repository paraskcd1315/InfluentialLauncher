// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import android.os.IBinder
import android.os.ParcelFileDescriptor
import com.paraskcd.influentiallauncher.tvhome.application.CecTable
import com.paraskcd.influentiallauncher.tvhome.domain.model.CecDevice
import com.paraskcd.influentiallauncher.tvhome.domain.ports.CecDevices
import org.lsposed.hiddenapibypass.HiddenApiBypass
import javax.inject.Inject
import kotlin.concurrent.thread

class DumpCecDevices @Inject constructor() : CecDevices {
    override fun connected(): List<CecDevice> = runCatching { CecTable.parse(dump()) }.getOrDefault(emptyList())

    private fun dump(): String {
        val binder = service() ?: return ""
        val (read, write) = ParcelFileDescriptor.createPipe()
        val writer = thread {
            write.use { runCatching { binder.dump(it.fileDescriptor, emptyArray()) } }
        }
        val text = ParcelFileDescriptor.AutoCloseInputStream(read).bufferedReader().use { it.readText() }
        writer.join()
        return text
    }

    private fun service(): IBinder? {
        HiddenApiBypass.addHiddenApiExemptions(SERVICE_MANAGER_SIGNATURE)
        val manager = Class.forName(SERVICE_MANAGER)
        return manager.getMethod(GET_SERVICE, String::class.java).invoke(null, HDMI_SERVICE) as? IBinder
    }

    private companion object {
        const val SERVICE_MANAGER = "android.os.ServiceManager"
        const val SERVICE_MANAGER_SIGNATURE = "Landroid/os/ServiceManager;"
        const val GET_SERVICE = "getService"
        const val HDMI_SERVICE = "hdmi_control"
    }
}
