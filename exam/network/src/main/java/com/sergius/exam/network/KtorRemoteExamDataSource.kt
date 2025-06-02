package com.sergius.exam.network

import com.sergius.core.data.networking.get
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamGroupBy
import com.sergius.core.domain.exam.RemoteExamDataSource
import com.sergius.core.domain.exam.toQuestion
import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.ResultState
import com.sergius.core.domain.util.map
import io.ktor.client.HttpClient
import java.time.Month

class KtorRemoteExamDataSource(
    private val httpClient: HttpClient
) : RemoteExamDataSource {
    override suspend fun getQuestions(): ResultState<List<Exam>, DataError.Network> {
        val resultState: ResultState<QuestionsResponseDto, DataError.Network> =
            httpClient.get<QuestionsResponseDto>(
                route = "/exams",
                queryParameters = mapOf("distinct" to true)
            )

        return resultState
            .map { dto -> dto.data?.questions }
            .map { questions ->
                questions?.groupBy {
                    ExamGroupBy(
                        year = it.year,
                        month = it.month,
                        liberated = it.liberated,
                        category = it.category,
                        examNumber = it.examNumberInt
                    )
                }
            }
            .map {
                it?.entries?.map {
                    Exam(
                        year = it.key.year,
                        month = Month.valueOf(it.key.month),
                        liberated = it.key.liberated,
                        category = ExamCategory.valueOf(it.key.category),
                        examNumber = it.key.examNumber,
                        questions = it.value.map { questionDto -> questionDto.toQuestion() }
                    )
                }?.toList()!!
            }
    }
}