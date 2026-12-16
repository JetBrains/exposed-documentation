@file:Suppress("InvalidPackageDeclaration")

package com.example.exposedspringr2dbc

import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.r2dbc.deleteWhere
import org.jetbrains.exposed.v1.r2dbc.insert
import org.jetbrains.exposed.v1.r2dbc.insertAndGetId
import org.jetbrains.exposed.v1.r2dbc.selectAll
import org.jetbrains.exposed.v1.r2dbc.update
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional
class UserService {

    // read user by user primary key
    suspend fun findUserById(id: UserId): User? {
        // Use Exposed DSL without `suspendTransaction { }`
        return UserEntity
            .selectAll()
            .where { UserEntity.id eq id.value }
            .firstOrNull()
            ?.toUser()
    }

    // read all users
    suspend fun findAllUsers(): List<User> {
        return UserEntity
            .selectAll()
            .orderBy(UserEntity.id)
            .map { it.toUser() }
            .toList()
    }

    // create user, along with any messages that they have written
    suspend fun create(request: UserCreateRequest): UserId {
        // All statements are executed in the same transaction, so if any message cannot be created,
        // the transaction is rolled back and neither the user nor any of their messages are stored
        val id = UserEntity.insertAndGetId {
            it[name] = request.name
            it[age] = request.age
        }

        request.messageTexts.forEach { messageText ->
            MessageEntity.insert {
                it[text] = messageText
                it[authorId] = id
            }
        }

        return UserId(id.value)
    }

    // update user, returning whether a matching user was found
    suspend fun update(id: UserId, request: UserUpdateRequest): Boolean {
        val updatedRows = UserEntity.update(where = { UserEntity.id eq id.value }) {
            request.name?.let { name -> it[UserEntity.name] = name }
            request.age?.let { age -> it[UserEntity.age] = age }
        }

        return updatedRows > 0
    }

    // delete user and the messages they have written, returning whether a matching user was found
    suspend fun delete(id: UserId): Boolean {
        // Both statements are executed in the same transaction,
        // so the messages are only deleted if the user is successfully deleted too
        MessageEntity.deleteWhere { MessageEntity.authorId eq id.value }
        val deletedRows = UserEntity.deleteWhere { UserEntity.id eq id.value }

        return deletedRows > 0
    }
}

data class UserCreateRequest(
    val name: String,
    val age: Int,
    val messageTexts: List<String> = emptyList(),
)

data class UserUpdateRequest(
    val name: String? = null,
    val age: Int? = null,
)
