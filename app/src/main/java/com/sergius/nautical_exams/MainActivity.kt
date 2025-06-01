package com.sergius.nautical_exams

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.google.firebase.analytics.FirebaseAnalytics
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import org.koin.androidx.viewmodel.ext.android.viewModel
import com.google.firebase.analytics.logEvent
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val viewModel by viewModel<MainViewModel>()
    private val firebaseAnalytics: FirebaseAnalytics by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.ITEM_ID, "MainActivity")
            param(FirebaseAnalytics.Param.ITEM_NAME, "MainActivity")
            param(FirebaseAnalytics.Param.CONTENT_TYPE, "text")
        }

        enableEdgeToEdge()
        setContent {
            NauticalExamsTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val isLoggedIn = viewModel.isLoggedIn()
                    NavigationRoot(
                        navController = navController,
                        isLoggedIn = isLoggedIn
                    )
                }
            }
        }
    }
}