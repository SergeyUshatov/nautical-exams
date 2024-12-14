package com.sergius.nautical_exams

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MainViewModel: ViewModel() {
    var state by mutableStateOf(MainState())
        private set

//    init {
//        viewModelScope.launch {
//            state = state.copy(isCheckingAuth = false)
//        }
//    }
}