package com.sergius.firestore.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObjects
import com.sergius.core.data.BuildConfig
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamGroupBy
import com.sergius.core.domain.exam.RemoteExamDataSource
import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.ResultState
import com.sergius.firestore.domain.FirestoreQuestion
import com.sergius.firestore.domain.mapper.toQuestion
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.Month

class FirestoreExamDataSource(
    private val firestore: FirebaseFirestore,
    private val appSettings: AppSettings,
    private val applicationScope: CoroutineScope
) : RemoteExamDataSource {

    init {
        if (BuildConfig.DEBUG && BuildConfig.USE_EMULATOR) {
            firestore.useEmulator(BuildConfig.FIRESTORE_EMULATOR_HOST, BuildConfig.FIRESTORE_EMULATOR_PORT)
        }
    }

    override suspend fun getQuestions(): ResultState<List<Exam>, DataError.Network> {
        val deferred: CompletableDeferred<Any?> = CompletableDeferred()
        var exams: ResultState<List<Exam>, DataError.Network> = ResultState.Success(emptyList())
        firestore.collection("exams_questions").get()
            .addOnSuccessListener { result ->
                val objects = result.toObjects<FirestoreQuestion>()
                if (objects.isNotEmpty()) {
                    applicationScope.launch {
                        appSettings.setQuestionsAmountRemote(objects.size)
                    }

                    val list = objects.groupBy {
                        ExamGroupBy(
                            year = it.year,
                            month = it.month,
                            liberated = it.liberated,
                            category = it.category,
                            examNumber = it.examNumberInt
                        )
                    }.entries.map {
                        Exam(
                            year = it.key.year,
                            month = Month.valueOf(it.key.month),
                            liberated = it.key.liberated,
                            category = ExamCategory.valueOf(it.key.category),
                            examNumber = it.key.examNumber,
                            questions = it.value.map { questionDto -> questionDto.toQuestion() }
                        )
                    }.toList()

                    exams = ResultState.Success(list)
                    deferred.complete(null)
                }
            }
            .addOnFailureListener {
                Timber.e(it, "Error getting documents")
            }
        deferred.await()
        return exams
    }
}