@file:Suppress("InvalidPackageDeclaration")

package com.example.exposedspringr2dbc

import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.r2dbc.deleteWhere
import org.jetbrains.exposed.v1.r2dbc.insertAndGetId
import org.jetbrains.exposed.v1.r2dbc.selectAll
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional
class MessageService {

    // read all messages, or only those written by a specific user
    suspend fun findMessages(authorId: UserId? = null): List<Message> {
        return (MessageEntity innerJoin UserEntity)
            .selectAll()
            .apply { authorId?.let { where { MessageEntity.authorId eq it.value } } }
            .orderBy(MessageEntity.id)
            .map { it.toMessage() }
            .toList()
    }

    // read message by message primary key
    suspend fun findMessageById(id: MessageId): Message? {
        // Use Exposed DSL without `suspendTransaction { }`
        return (MessageEntity innerJoin UserEntity)
            .selectAll()
            .where { MessageEntity.id eq id.value }
            .firstOrNull()
            ?.toMessage()
    }

    // create message, returning null if the author does not exist
    suspend fun create(request: MessageCreateRequest): MessageId? {
        // Both statements are executed in the same transaction
        UserEntity
            .selectAll()
            .where { UserEntity.id eq request.authorId.value }
            .firstOrNull()
            ?: return null

        val id = MessageEntity.insertAndGetId {
            it[text] = request.text
            it[authorId] = request.authorId.value
        }

        return MessageId(id.value)
    }

    // delete message, returning whether a matching message was found
    suspend fun delete(id: MessageId): Boolean {
        val deletedRows = MessageEntity.deleteWhere { MessageEntity.id eq id.value }

        return deletedRows > 0
    }
}

data class MessageCreateRequest(
    val text: String,
    val authorId: UserId,
)
