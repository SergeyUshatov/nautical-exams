package com.sergius.nautical.exams

data class MainState(
    val isLoggedIn: Boolean = false,
    val isCheckingAuth: Boolean = true,
    val isPremiumUser: Boolean = false,
    val purchaseDate: Long? = null,
    val subscriptionEndDate: Long? = null,
)