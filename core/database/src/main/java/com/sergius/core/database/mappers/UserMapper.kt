package com.sergius.core.database.mappers

import com.sergius.core.database.entities.UserEntity
import com.sergius.core.domain.exam.User
import org.bson.types.ObjectId

fun User.toUserEntity(): UserEntity {
    return UserEntity(
        id = id ?: ObjectId.get().toHexString(),
        externalId = externalId
    )
}

fun UserEntity.toUser(): User {
    return User(
        id = id,
        externalId = externalId
    )
}