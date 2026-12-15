@file:Suppress("InvalidPackageDeclaration")

package com.example.exposedspringr2dbc

import org.jetbrains.exposed.v1.core.ResultRow

data class User(val id: UserId, val name: String, val age: Int)

@JvmInline
value class UserId(val value: Long)

fun ResultRow.toUser() = User(
    id = UserId(this[UserEntity.id].value),
    name = this[UserEntity.name],
    age = this[UserEntity.age],
)
