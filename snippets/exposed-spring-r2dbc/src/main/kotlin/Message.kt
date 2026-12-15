@file:Suppress("InvalidPackageDeclaration")

package com.example.exposedspringr2dbc

import org.jetbrains.exposed.v1.core.ResultRow

data class Message(val id: MessageId, val text: String, val author: User)

@JvmInline
value class MessageId(val value: Long)

// Requires a row that contains the columns of both MessageEntity and UserEntity
fun ResultRow.toMessage() = Message(
    id = MessageId(this[MessageEntity.id].value),
    text = this[MessageEntity.text],
    author = toUser(),
)
