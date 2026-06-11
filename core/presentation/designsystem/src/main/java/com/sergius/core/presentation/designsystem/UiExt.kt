package com.sergius.core.presentation.designsystem

import android.content.res.Configuration.ORIENTATION_LANDSCAPE
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable

@Composable
fun isLandscape(): Boolean {
    val context = LocalActivity.current
    return ORIENTATION_LANDSCAPE == context?.resources?.configuration?.orientation
}