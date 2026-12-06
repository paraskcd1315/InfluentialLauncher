// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

plugins {
    alias(libs.plugins.influential.android.library)
    alias(libs.plugins.influential.android.compose)
    alias(libs.plugins.influential.hilt)
}

android {
    namespace = "com.paraskcd.influentiallauncher.tvhome"

    defaultConfig {
        minSdk = libs.versions.tvMinSdk.get().toInt()
    }
}

dependencies {
    implementation(project(":designsystem"))
    implementation(project(":apps"))
    implementation(project(":statusbar"))
    implementation(project(":glance"))
    implementation(project(":weather"))
    implementation(project(":tvwallpaper"))
    implementation(project(":clock"))
    implementation("com.paraskcd.couchremote:link")
    implementation("com.paraskcd.couchremote:remote")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.tv.material)
    implementation(libs.okhttp)
    implementation(libs.hiddenapibypass)
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)
    implementation(libs.coil.network.okhttp)
    testImplementation(libs.json)
}
