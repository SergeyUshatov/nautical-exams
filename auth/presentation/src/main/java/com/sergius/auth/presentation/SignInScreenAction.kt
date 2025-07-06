package com.sergius.auth.presentation

sealed interface SignInScreenAction {
    data object OnLoginWithGoogleClick: SignInScreenAction
}