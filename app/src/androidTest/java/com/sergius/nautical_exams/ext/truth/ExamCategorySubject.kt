//package com.sergius.nautical_exams.ext.truth
//
//import com.google.common.truth.FailureMetadata
//import com.google.common.truth.Subject
//import com.google.common.truth.Truth
//import com.sergius.core.domain.exam.ExamCategory
//
//class ExamCategorySubject(
//    metadata: FailureMetadata,
//    subject: ExamCategory?
//): Subject(metadata, subject) {
//    private var actual: ExamCategory? = null
//
//    init {
//        this.actual = subject
//    }
//
//    fun isNot(category: ExamCategory): ExamCategorySubject {
//        check("isNotEqualTo").that(actual).isNotEqualTo(category)
//        return this
//    }
//
//    companion object {
//        fun assertThat(examCategory: ExamCategory?): ExamCategorySubject {
//            return Truth.assertAbout(examCategory()).that(examCategory)
//        }
//
//        fun examCategory(): Factory<ExamCategorySubject, ExamCategory> {
//            return Factory { metadata, subject -> ExamCategorySubject(metadata, subject) }
//        }
//    }
//}