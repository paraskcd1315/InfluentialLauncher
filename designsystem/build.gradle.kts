// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

plugins {
    alias(libs.plugins.influential.android.library)
    alias(libs.plugins.influential.android.compose)
}

android {
    namespace = "com.paraskcd.influentiallauncher.designsystem"

    defaultConfig {
        minSdk = libs.versions.tvMinSdk.get().toInt()
    }
}

dependencies {
    api(libs.icons.lucide)
    api(libs.haze)
    api(libs.haze.blur)
    implementation(libs.androidx.tv.material)
}
