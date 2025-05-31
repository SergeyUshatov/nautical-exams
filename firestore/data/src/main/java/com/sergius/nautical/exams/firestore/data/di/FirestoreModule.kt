package com.sergius.nautical.exams.firestore.data.di

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.sergius.core.domain.exam.RemoteExamDataSource
import com.sergius.nautical.exams.firestore.data.FirestoreExamDataSource
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val firestoreModule = module {
    single<FirebaseFirestore> { Firebase.firestore }
    singleOf(::FirestoreExamDataSource).bind<RemoteExamDataSource>()
}