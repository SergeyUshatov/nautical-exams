package com.sergius.exam.presentation.document

import androidx.lifecycle.ViewModel
import com.sergius.core.domain.document.DocumentType
import com.sergius.core.domain.ext.toDocumentType

class DocumentViewModel: ViewModel() {
    fun getDocumentText(documentType: String): String {
        val docType = documentType.toDocumentType()
        return when (docType) {
            DocumentType.TERMS_AND_CONDITIONS -> "Terms and Conditions content goes here."
            DocumentType.PRIVACY_POLICY -> "Privacy Policy content goes here."
            else -> "Document not found."
        }
    }
}