@file:Suppress("InvalidPackageDeclaration")

package com.example.exposedspringr2dbc

import com.example.exposedspringr2dbc.MessageController.MessageResponse
import com.example.exposedspringr2dbc.UserController.UserCreateRequestForm
import com.example.exposedspringr2dbc.UserController.UserCreateResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody
import org.springframework.test.web.reactive.server.expectBodyList

// All tests share the application context, and so the H2 in-memory database set in application.yml
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
abstract class ApplicationTest {

    @Autowired
    protected lateinit var webTestClient: WebTestClient

    protected fun createUser(name: String, age: Int = 30, messageTexts: List<String>? = null): Long {
        return webTestClient.post().uri(USERS_PATH)
            .bodyValue(UserCreateRequestForm(name = name, age = age, messageTexts = messageTexts))
            .exchange()
            .expectStatus().isOk
            .expectBody<UserCreateResponse>()
            .returnResult()
            .responseBody!!
            .id
    }

    protected fun findMessages(authorId: Long): List<MessageResponse> {
        return webTestClient.get().uri("$MESSAGES_PATH?authorId={id}", authorId)
            .exchange()
            .expectStatus().isOk
            .expectBodyList<MessageResponse>()
            .returnResult()
            .responseBody
            .orEmpty()
    }

    companion object {
        const val USERS_PATH = "/api/v1/users"
        const val MESSAGES_PATH = "/api/v1/messages"
        const val UNKNOWN_ID = Long.MAX_VALUE
    }
}
