package com.sergius.nautical.exams

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

class Navigator {

    private lateinit var navController: NavHostController

    @Composable
    fun getNavController(): NavHostController {
        if (!::navController.isInitialized) {
            navController = rememberNavController()
        }

        return navController
    }
}