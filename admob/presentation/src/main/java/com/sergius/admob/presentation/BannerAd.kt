package com.sergius.admob.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BannerAd(
    adUnitId: String,
    modifier: Modifier = Modifier,
    viewModel: BannerViewModel = koinViewModel(),
) {
    // Ad load does not work in preview mode because it requires a network connection.
    if (LocalInspectionMode.current) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Google Mobile Ads preview banner.")
        }
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    // Remember the AdView instance across recompositions
    val adView = remember(adUnitId) {
        viewModel.createAdView(adUnitId = adUnitId)
    }

    // Load ad only once and manage lifecycle
    DisposableEffect(lifecycleOwner, adView) {
        viewModel.setAdListener(adView)
        val lifecycleObserver = viewModel.createLifecycleEventObserverFor(adView = adView)
        lifecycleOwner.lifecycle.addObserver(observer = lifecycleObserver)
        viewModel.loadBannerAd(adView = adView)

        onDispose {
            // adView.destroy() // Already handled by ON_DESTROY via observer
            lifecycleOwner.lifecycle.removeObserver(observer = lifecycleObserver)
        }
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { adView }
    )
}