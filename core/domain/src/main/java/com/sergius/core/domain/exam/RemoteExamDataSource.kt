package com.sergius.core.domain.exam

import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.EmptyResult
import com.sergius.core.domain.util.ResultState

interface RemoteExamDataSource {
    suspend fun getExams(): ResultState<List<Exam>, DataError.Network>
    suspend fun postExam(exam: Exam): ResultState<Exam, DataError.Network>
    suspend fun deleteExam(id: String): EmptyResult<DataError.Network>
    suspend fun getQuestions(): ResultState<List<Exam>, DataError.Network>
}