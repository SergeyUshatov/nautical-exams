package com.sergius.auth.data.di

import androidx.credentials.CredentialManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.sergius.auth.data.FirebaseAuthRepository
import com.sergius.auth.domain.AuthRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {
    single<FirebaseAuth> { Firebase.auth }
    single { CredentialManager.create(androidContext()) }
    singleOf(::FirebaseAuthRepository).bind<AuthRepository>()
}