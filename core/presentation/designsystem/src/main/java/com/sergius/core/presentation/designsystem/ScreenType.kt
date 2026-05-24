package com.sergius.core.presentation.designsystem

import android.app.Activity
import androidx.compose.runtime.Composable

enum class ScreenType {
    PHONE,
    TABLET;

    companion object {
        @JvmStatic
        @Composable
        fun getScreenType(activity: Activity): ScreenType =
            if (activity.resources.configuration.smallestScreenWidthDp < 600) PHONE else TABLET
    }
}