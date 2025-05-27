package com.sergius.core.domain.exam

data class  ExamResult(
    val id: String? = null,
    val createdAt: Long? = null,
    val category: ExamCategory,
    val type: ExamResultType,
    val userId: String,
    val answers: List<AnswerDetails> = emptyList(),
)

fun ExamResult.correctBySubject() = answersBySubject()
    .map { (subject, answers) ->
        subject to answers.count { it.isCorrect!! }
    }
    .toMap()

fun ExamResult.correctAnswers() = answers.count { it.selectedOption == it.correctOption }

fun ExamResult.incorrectAnswers() = answers.count { it.selectedOption != it.correctOption }

fun ExamResult.verify(): ExamStatus {
    val totalMistakesNotExceeded = totalMistakes() <= maxMistakes()
    val mistakesBySubjectNotExceeded = mistakesBySubject()
        .all { (subject, mistakes) -> mistakes <= subject.maxMistakes }

    return if (totalMistakesNotExceeded && mistakesBySubjectNotExceeded) ExamStatus.Passed else ExamStatus.Failed
}

private fun ExamResult.maxMistakes(): Int {
    return when (category) {
        ExamCategory.PNB -> ExamMaxMistakes.PNB.maxMistakes
        ExamCategory.PER -> ExamMaxMistakes.PER.maxMistakes
        ExamCategory.PER_REDUCED -> ExamMaxMistakes.PER_REDUCED.maxMistakes
        ExamCategory.PY -> ExamMaxMistakes.PY.maxMistakes
        ExamCategory.CY -> ExamMaxMistakes.CY.maxMistakes
        else -> 0
    }
}

private fun ExamResult.totalMistakes() = answers.count { !it.isCorrect!! }

private fun ExamResult.answersBySubject() = answers
    .associate {
        val subject = it.question!!.subject
        val answers = answers.filter { answer -> answer.question!!.subject == subject }
        subject to answers
    }

private fun ExamResult.mistakesBySubject() = answersBySubject()
    .map { (subject, answers) ->
        subject to answers.count { !it.isCorrect!! }
    }