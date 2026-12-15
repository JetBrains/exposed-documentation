@file:Suppress("InvalidPackageDeclaration")

package com.example.exposedspringr2dbc

import org.jetbrains.exposed.v1.core.dao.id.LongIdTable

object UserEntity : LongIdTable(name = "users") {
    val name = varchar("name", length = 50)
    val age = integer("age")
}
