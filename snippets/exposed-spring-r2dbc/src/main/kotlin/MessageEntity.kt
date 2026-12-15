@file:Suppress("InvalidPackageDeclaration")

package com.example.exposedspringr2dbc

import org.jetbrains.exposed.v1.core.dao.id.LongIdTable

object MessageEntity : LongIdTable(name = "messages") {
    val text = varchar("text", length = 250)
    val authorId = reference("author_id", UserEntity)

    init {
        // a user cannot post two messages with the same text
        uniqueIndex(authorId, text)
    }
}
