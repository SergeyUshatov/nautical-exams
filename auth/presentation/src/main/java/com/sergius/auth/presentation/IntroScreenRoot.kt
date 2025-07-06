package com.sergius.auth.presentation

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.core.presentation.designsystem.AnchorIcon
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import org.koin.androidx.compose.koinViewModel

@Composable
fun IntroScreenRoot(
    viewModel: SignInViewModel = koinViewModel(),
    onSignInSuccessful: () -> Unit,
) {
    val isLoggedIn = viewModel.isLoggedIn().collectAsStateWithLifecycle()
    if (isLoggedIn.value) {
        onSignInSuccessful()
    }
    val clientId = stringResource(id = R.string.default_web_client_id)
    val context = LocalActivity.current as Activity
    IntroScreen(
        onAction = { action ->
            when (action) {
                IntroScreenAction.OnLoginWithGoogleClick -> {
                    viewModel.signInWithGoogle(clientId, context)
                }
            }
        }
    )
}

@Composable
fun IntroScreen(
    onAction: (IntroScreenAction) -> Unit
) {
    NauticalExamsScaffold {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = AnchorIcon,
                contentDescription = stringResource(R.string.login),
                modifier = Modifier.size(80.dp)
            )

            Spacer(modifier = Modifier.size(32.dp))
            Button(onClick = { onAction(IntroScreenAction.OnLoginWithGoogleClick) }) {
                Text(
                    text = stringResource(R.string.sign_in_with_google),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                )
            }
        }
    }


}

@Preview
@Composable
fun IntroScreenPreview() {
    NauticalExamsTheme {
        IntroScreen(
            onAction = {}
        )
    }
}