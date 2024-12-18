package com.sergius.core.domain.exam

import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.EmptyResult
import com.sergius.core.domain.util.Result

interface RemoteExamDataSource {
    suspend fun getExams(): Result<List<Exam>, DataError.Network>
    suspend fun postExam(exam: Exam): Result<Exam, DataError.Network>
    suspend fun deleteExam(id: String): EmptyResult<DataError.Network>
    suspend fun getQuestions(): Result<List<Exam>, DataError.Network>
}