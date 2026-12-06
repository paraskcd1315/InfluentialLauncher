// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import com.paraskcd.influentiallauncher.tvhome.domain.model.PcLibrarySnapshot
import com.paraskcd.influentiallauncher.tvhome.domain.ports.PcLibrary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

class HttpPcLibrary @Inject constructor(private val client: OkHttpClient) : PcLibrary {
    override suspend fun read(host: String): PcLibrarySnapshot? = withContext(Dispatchers.IO) {
        runCatching {
            client.newCall(Request.Builder().url(FeedUrls.library(host)).build()).execute().use { response ->
                if (response.isSuccessful) LibraryJson.parse(response.body.string()) else null
            }
        }.getOrNull()
    }
}
