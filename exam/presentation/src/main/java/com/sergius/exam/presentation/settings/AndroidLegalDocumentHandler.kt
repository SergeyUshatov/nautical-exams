package com.sergius.exam.presentation.settings

import android.content.Context
import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import com.sergius.core.data.settings.LegalDocumentHandler
import timber.log.Timber

class AndroidLegalDocumentHandler(private val context: Context): LegalDocumentHandler {

    override fun openDocument(url: String) {
        val uri = url.toUri()

        try {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
                .launchUrl(context, uri)
        } catch (e: Exception) {
            Timber.e(e, "Error opening legal document")
            val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallbackIntent)
        }
    }
}