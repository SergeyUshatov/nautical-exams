package com.sergius.admob.data

import android.app.Activity
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.OnPaidEventListener
import com.google.android.gms.ads.ResponseInfo
import com.google.android.gms.ads.interstitial.InterstitialAd

class InterstitialAdFake: InterstitialAd() {
    override fun getFullScreenContentCallback(): FullScreenContentCallback? {
        TODO("Not yet implemented")
    }

    override fun getOnPaidEventListener(): OnPaidEventListener? {
        TODO("Not yet implemented")
    }

    override fun getPlacementId(): Long {
        TODO("Not yet implemented")
    }

    override fun setPlacementId(p0: Long) {
        TODO("Not yet implemented")
    }

    override fun getResponseInfo(): ResponseInfo {
        TODO("Not yet implemented")
    }

    override fun getAdUnitId(): String {
        TODO("Not yet implemented")
    }

    override fun setFullScreenContentCallback(p0: FullScreenContentCallback?) {
        TODO("Not yet implemented")
    }

    override fun setImmersiveMode(p0: Boolean) {
        TODO("Not yet implemented")
    }

    override fun setOnPaidEventListener(p0: OnPaidEventListener?) {
        TODO("Not yet implemented")
    }

    override fun show(p0: Activity) {
        TODO("Not yet implemented")
    }
}