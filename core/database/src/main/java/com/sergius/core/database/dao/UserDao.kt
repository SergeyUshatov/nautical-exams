package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sergius.core.database.entities.UserEntity
import com.sergius.core.domain.exam.User

@Dao
interface UserDao {

    @Upsert
    suspend fun upsertUser(user: UserEntity)

    @Query("SELECT * FROM UserEntity WHERE id = :id")
    fun getUser(id: String): UserEntity

    @Query("SELECT * FROM UserEntity WHERE externalId = :id")
    fun getUserByExternalId(id: String): UserEntity
}