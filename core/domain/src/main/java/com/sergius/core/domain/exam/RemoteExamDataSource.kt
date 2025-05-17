package com.sergius.core.domain.exam

import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.EmptyResult
import com.sergius.core.domain.util.ResultState

fun interface RemoteExamDataSource {
    suspend fun getQuestions(): ResultState<List<Exam>, DataError.Network>
}