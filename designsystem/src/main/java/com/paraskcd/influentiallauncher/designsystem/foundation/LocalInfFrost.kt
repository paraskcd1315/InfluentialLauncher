// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.foundation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap

/** A backdrop blurred once into a small picture, which every glass surface on the screen draws its own part of. */
@Stable
class InfFrost {
    var image by mutableStateOf<ImageBitmap?>(null)
}

val LocalInfFrost = staticCompositionLocalOf<InfFrost?> { null }
