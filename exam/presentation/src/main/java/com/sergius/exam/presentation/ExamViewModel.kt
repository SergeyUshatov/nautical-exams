package com.sergius.exam.presentation

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.admob.data.nextDelay
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.random.Random

abstract class ExamViewModel(
    protected val examRepository: ExamRepository,
    protected val appSettings: AppSettings,
    protected val adMobManager: IInterstitialAdManager,
    protected val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    protected val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
): ViewModel() {

    protected var userId by mutableStateOf("")
    protected val _questionsUi = mutableStateListOf<QuestionUiDto>()
    protected val _questionsNumbers = mutableStateListOf<QuestionNumberUiDto>()
    val questionsNumbers: List<QuestionNumberUiDto> = _questionsNumbers

    var currentQuestion = mutableStateOf(QuestionUiDto(id = "", userId = ""))
        protected set

    fun proceedToTheNextQuestion() {
        coroutineScope.launch(dispatcher) {
            if (!isLastQuestion()) {
                Timber.i("Proceeding To The Next Question")
                val currentIndex = _questionsUi.indexOf(currentQuestion.value)
                currentQuestion.value = _questionsUi[currentIndex + 1]
                currentQuestion.value.answered = false
            }
        }
    }

    fun isLastQuestion(): Boolean {
        return currentQuestion.value.questionNumber == _questionsNumbers.size
    }

    fun loadAndShowInterstitialAd(context: Context, interstitialAdId: String) {
        coroutineScope.launch(dispatcher) {
            delay(Random.nextDelay())
            adMobManager.showInterstitialAd(context, interstitialAdId = interstitialAdId)
        }
    }

    fun incrementAppEngagement() {
        coroutineScope.launch(dispatcher) {
            appSettings.incrementAppEngagementScore()
        }
    }

    fun incrementAdOpportunity() {
        coroutineScope.launch(dispatcher) {
            appSettings.incrementAdOpportunityCount()
        }
    }
}