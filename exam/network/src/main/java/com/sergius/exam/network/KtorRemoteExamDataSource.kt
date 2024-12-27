package com.sergius.exam.network

import com.sergius.core.data.networking.constructRoute
import com.sergius.core.data.networking.delete
import com.sergius.core.data.networking.get
import com.sergius.core.data.networking.safeCall
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.RemoteExamDataSource
import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.EmptyResult
import com.sergius.core.domain.util.ResultState
import com.sergius.core.domain.util.map
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Month

class KtorRemoteExamDataSource(
    private val httpClient: HttpClient
) : RemoteExamDataSource {
    override suspend fun getExams(): ResultState<List<Exam>, DataError.Network> {
        return httpClient.get<List<ExamDto>>(
            route = "/runs",
        ).map { runDtos ->
            runDtos.map { it.toExam() }
        }
    }

    override suspend fun postExam(exam: Exam): ResultState<Exam, DataError.Network> {
        val createRunRequestJson = Json.encodeToString(exam.toCreateRunRequest())
        val result = safeCall<ExamDto> {
            httpClient.submitFormWithBinaryData(
                url = constructRoute("/run"),
                formData = formData {
//                    append("MAP_PICTURE", mapPicture, Headers.build {
//                        append(HttpHeaders.ContentType, "image/jpeg")
//                        append(HttpHeaders.ContentDisposition, "filename=mappicture.jpg")
//                    })
                    append("RUN_DATA", createRunRequestJson, Headers.build {
                        append(HttpHeaders.ContentType, "text/plain")
                        append(HttpHeaders.ContentDisposition, "form-data; name=\"RUN_DATA\"")
                    })
                }
            ) {
                method = HttpMethod.Post
            }
        }
        return result.map {
            it.toExam()
        }
    }

    override suspend fun deleteExam(id: String): EmptyResult<DataError.Network> {
        return httpClient.delete(
            route = "/exam",
            queryParameters = mapOf(
                "id" to id
            )
        )
    }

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