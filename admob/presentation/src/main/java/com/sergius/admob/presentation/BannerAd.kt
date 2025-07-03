package com.sergius.admob.presentation


import android.annotation.SuppressLint
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.sergius.admob.data.ExamBannerLifecycleEventObserver
import org.koin.compose.getKoin

@SuppressLint("MissingPermission")
@Composable
fun BannerAd(adUnitId: String, modifier: Modifier = Modifier) {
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

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Remember the AdView instance across recompositions
    val adView = remember {
        AdView(context).apply {
            this.adUnitId = adUnitId
            this.setAdSize(AdSize.FULL_BANNER)
        }
    }

    val adListener = getKoin().get<AdListener>()
    // Load ad only once and manage lifecycle
    DisposableEffect(lifecycleOwner) {
        val lifecycleObserver = ExamBannerLifecycleEventObserver(adView = adView)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        adView.loadAd(AdRequest.Builder().build())
        adView.adListener = adListener

        onDispose {
            // Clean up when the Composable is removed from the composition
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            // adView.destroy() // Already handled by ON_DESTROY via observer
        }
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(), // Fill width of its parent
        factory = { context ->
            FrameLayout(context).apply {
                addView(adView)
            }
        }
    )
}