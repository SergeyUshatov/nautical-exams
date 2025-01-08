package com.sergius.auth.presentation

sealed interface IntroScreenAction {
    data object OnLoginWithGoogleClick: IntroScreenAction
}