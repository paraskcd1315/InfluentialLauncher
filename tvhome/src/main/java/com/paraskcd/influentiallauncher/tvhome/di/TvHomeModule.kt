// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.di

import android.content.Context
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.svg.SvgDecoder
import com.paraskcd.influentiallauncher.tvhome.domain.ports.PcLibrary
import com.paraskcd.influentiallauncher.tvhome.domain.ports.TvApps
import com.paraskcd.influentiallauncher.tvhome.domain.ports.TvInputSwitcher
import com.paraskcd.influentiallauncher.tvhome.infrastructure.FeedSigningInterceptor
import com.paraskcd.influentiallauncher.tvhome.infrastructure.HttpPcLibrary
import com.paraskcd.influentiallauncher.tvhome.infrastructure.PackageManagerTvApps
import com.paraskcd.influentiallauncher.tvhome.infrastructure.TvContractInputSwitcher
import com.paraskcd.influentiallauncher.tvhome.infrastructure.TvSettingsHdmiInputs
import com.paraskcd.influentiallauncher.tvhome.domain.ports.HdmiInputs
import com.paraskcd.influentiallauncher.tvhome.domain.ports.CecDevices
import com.paraskcd.influentiallauncher.tvhome.infrastructure.DumpCecDevices
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okio.Path.Companion.toOkioPath
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TvHomeModule {
    @Binds
    abstract fun apps(apps: PackageManagerTvApps): TvApps

    @Binds
    abstract fun switcher(switcher: TvContractInputSwitcher): TvInputSwitcher

    @Binds
    abstract fun library(library: HttpPcLibrary): PcLibrary

    @Binds
    abstract fun hdmi(inputs: TvSettingsHdmiInputs): HdmiInputs

    @Binds
    abstract fun cec(devices: DumpCecDevices): CecDevices

    companion object {
        private const val ART_CACHE_FOLDER = "art"
        private const val ART_CACHE_BYTES = 100L * 1024 * 1024
        private const val MEMORY_CACHE_PERCENT = 0.15

        @Provides
        @Singleton
        fun client(signing: FeedSigningInterceptor): OkHttpClient =
            OkHttpClient.Builder().addInterceptor(signing).build()

        @Provides
        @Singleton
        fun images(@ApplicationContext context: Context, client: OkHttpClient): ImageLoader =
            ImageLoader.Builder(context)
                .components {
                    add(OkHttpNetworkFetcherFactory(callFactory = { client }))
                    add(SvgDecoder.Factory())
                }
                .memoryCache { MemoryCache.Builder().maxSizePercent(context, MEMORY_CACHE_PERCENT).build() }
                .diskCache {
                    DiskCache.Builder()
                        .directory(context.cacheDir.resolve(ART_CACHE_FOLDER).toOkioPath())
                        .maxSizeBytes(ART_CACHE_BYTES)
                        .build()
                }
                .build()
    }
}
