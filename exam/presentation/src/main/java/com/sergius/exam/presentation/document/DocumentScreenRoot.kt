package com.sergius.exam.presentation.document

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.ClickableText
import org.koin.androidx.compose.koinViewModel

@Composable
fun DocumentScreenRoot(
    viewModel: DocumentViewModel = koinViewModel(),
    documentType: String,
    onBackClick: () -> Unit
) {
    val docText = viewModel.getDocumentText(documentType)
    DocumentScreen(
        documentText = docText,
        onAction = { action ->
            when (action) {
                DocumentScreenAction.OnBackClick -> {
                    onBackClick()
                }
            }
        }
    )
}

@Composable
private fun DocumentScreen(
    documentText: String,
    onAction: (DocumentScreenAction) -> Unit,
) {
    NauticalExamsScaffold { innerPadding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClickableText(
                    text = stringResource(R.string.go_back),
                    modifier = Modifier
                        .padding(top = 20.dp, start = 20.dp),
                    onClick = { onAction(DocumentScreenAction.OnBackClick) }
                )
            }

            Spacer(modifier = Modifier.padding(vertical = 4.dp))
            Text(text = documentText)
        }
    }
}

@Preview
@Composable
private fun DocumentScreenPreview() {
    NauticalExamsTheme {
        DocumentScreen(
            documentText = "AAAAA",
            onAction = {}
        )
    }
}