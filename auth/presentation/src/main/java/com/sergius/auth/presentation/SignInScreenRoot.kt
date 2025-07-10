package com.sergius.auth.presentation

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.sergius.core.presentation.designsystem.ContinueWithGoogleDark
import com.sergius.core.presentation.designsystem.ContinueWithGoogleLight
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import org.koin.androidx.compose.koinViewModel

@Composable
fun SignInScreenRoot(
    viewModel: SignInViewModel = koinViewModel(),
    onSignInSuccessful: () -> Unit,
) {
    val isLoggedIn = viewModel.loggedIn.collectAsStateWithLifecycle()
    if (isLoggedIn.value) {
        onSignInSuccessful()
    }
    val clientId = stringResource(id = R.string.default_web_client_id)
    val context = LocalActivity.current as Activity
    SignInScreen(
        onAction = { action ->
            when (action) {
                SignInScreenAction.OnLoginWithGoogleClick -> {
                    viewModel.signInWithGoogle(clientId, context)
                }
            }
        }
    )
}

@Composable
fun SignInScreen(
    onAction: (SignInScreenAction) -> Unit
) {
    NauticalExamsScaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = AnchorIcon,
                contentDescription = stringResource(R.string.login),
                modifier = Modifier.size(80.dp)
            )

            Spacer(modifier = Modifier.size(32.dp))
            Image(
                imageVector = ContinueWithGoogleDark,
                contentDescription = stringResource(R.string.continue_with_google),
                modifier = Modifier
                    .clickable(onClick = { onAction(SignInScreenAction.OnLoginWithGoogleClick) })
            )
        }
    }
}

@Preview
@Composable
fun IntroScreenPreview() {
    NauticalExamsTheme {
        SignInScreen(
            onAction = {}
        )
    }
}