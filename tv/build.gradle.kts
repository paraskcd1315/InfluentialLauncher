// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

plugins {
    alias(libs.plugins.influential.android.application)
    alias(libs.plugins.influential.android.compose)
    alias(libs.plugins.influential.hilt)
}

android {
    namespace = "com.paraskcd.influentialtv"

    defaultConfig {
        applicationId = "com.paraskcd.influentialtv"
        minSdk = libs.versions.tvMinSdk.get().toInt()
        versionCode = 1
        versionName = "1.0.0"
        resValue("string", "app_name", "InfluentialTV")
    }

    buildFeatures {
        resValues = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(project(":designsystem"))
    implementation(project(":clock"))
    implementation(project(":tvhome"))
    implementation(project(":glance"))
    implementation(project(":weather"))
    implementation(project(":tvwallpaper"))
    implementation("com.paraskcd.couchremote:remote")
    implementation("com.paraskcd.couchremote:link")
    implementation("com.paraskcd.couchremote:pairing")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.android)
}
