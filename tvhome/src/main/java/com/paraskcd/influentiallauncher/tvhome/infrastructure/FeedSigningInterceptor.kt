// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import com.paraskcd.couchremote.link.application.LinkClient
import com.paraskcd.couchremote.protocol.application.feed.FeedSignature
import com.paraskcd.couchremote.protocol.domain.ProtocolConstants
import com.paraskcd.couchremote.protocol.domain.toHex
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class FeedSigningInterceptor @Inject constructor(private val link: LinkClient) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val pc = link.paired.value
        val tv = link.tv
        if (pc == null || tv == null || request.url.host != pc.host) return chain.proceed(request)
        val signature = FeedSignature.of(pc.key, request.url.encodedPath).toHex()
        return chain.proceed(
            request.newBuilder()
                .header(ProtocolConstants.FEED_TV_HEADER, tv.toString())
                .header(ProtocolConstants.FEED_SIGNATURE_HEADER, signature)
                .build(),
        )
    }
}
