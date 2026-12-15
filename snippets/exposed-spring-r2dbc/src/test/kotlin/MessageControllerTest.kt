@file:Suppress("InvalidPackageDeclaration")

package com.example.exposedspringr2dbc

import com.example.exposedspringr2dbc.MessageController.MessageCreateRequestForm
import com.example.exposedspringr2dbc.MessageController.MessageCreateResponse
import com.example.exposedspringr2dbc.MessageController.MessageResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.test.web.reactive.server.expectBody
import org.springframework.test.web.reactive.server.expectBodyList

class MessageControllerTest : ApplicationTest() {

    @Test
    fun `create returns id of new message`() {
        val userId = createUser(name = "Alice")

        val firstId = createMessage(text = "Hello!", authorId = userId)
        val secondId = createMessage(text = "Bonjour!", authorId = userId)

        assertTrue(firstId > 0)
        assertTrue(secondId > firstId)
    }

    @Test
    fun `create returns conflict for duplicate text of same author`() {
        val aliceId = createUser(name = "Alice")
        val bobId = createUser(name = "Bob")
        createMessage(text = "Hello!", authorId = aliceId)

        webTestClient.post().uri(MESSAGES_PATH)
            .bodyValue(MessageCreateRequestForm(text = "Hello!", authorId = aliceId))
            .exchange()
            .expectStatus().isEqualTo(HttpStatus.CONFLICT)

        // the same text can still be used for a message that is written by another user
        createMessage(text = "Hello!", authorId = bobId)
    }

    @Test
    fun `create returns bad request for unknown author`() {
        webTestClient.post().uri(MESSAGES_PATH)
            .bodyValue(MessageCreateRequestForm(text = "Hello?", authorId = UNKNOWN_ID))
            .exchange()
            .expectStatus().isBadRequest
    }

    @Test
    fun `find message by id returns message or not found`() {
        val userId = createUser(name = "Alice")
        val id = createMessage(text = "Hello!", authorId = userId)

        val message = webTestClient.get().uri("$MESSAGES_PATH/{id}", id)
            .exchange()
            .expectStatus().isOk
            .expectBody<MessageResponse>()
            .returnResult()
            .responseBody

        assertEquals(MessageResponse(id = id, text = "Hello!", authorId = userId, authorName = "Alice"), message)

        webTestClient.get().uri("$MESSAGES_PATH/{id}", UNKNOWN_ID)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `find messages without author returns messages of all users`() {
        val aliceId = createUser(name = "Alice")
        val bobId = createUser(name = "Bob")
        val firstId = createMessage(text = "Hello!", authorId = aliceId)
        val secondId = createMessage(text = "Bonjour!", authorId = bobId)

        // the status is not checked, because other tests share the database
        val messageIds = webTestClient.get().uri(MESSAGES_PATH)
            .exchange()
            .expectBodyList<MessageResponse>()
            .returnResult()
            .responseBody
            .orEmpty()
            .map { it.id }

        assertTrue(firstId in messageIds && secondId in messageIds)
    }

    @Test
    fun `find messages by author returns only messages of that user`() {
        val aliceId = createUser(name = "Alice")
        val bobId = createUser(name = "Bob")
        val firstId = createMessage(text = "Hello!", authorId = aliceId)
        val secondId = createMessage(text = "Bonjour!", authorId = aliceId)
        createMessage(text = "Privet!", authorId = bobId)

        val expected = listOf(
            MessageResponse(id = firstId, text = "Hello!", authorId = aliceId, authorName = "Alice"),
            MessageResponse(id = secondId, text = "Bonjour!", authorId = aliceId, authorName = "Alice"),
        )
        assertEquals(expected, findMessages(authorId = aliceId))
    }

    @Test
    fun `find messages by author returns no content for user without messages`() {
        val userId = createUser(name = "Alice")

        webTestClient.get().uri("$MESSAGES_PATH?authorId={id}", userId)
            .exchange()
            .expectStatus().isNoContent
    }

    @Test
    fun `delete removes message or returns not found`() {
        val userId = createUser(name = "Alice")
        val firstId = createMessage(text = "Hello!", authorId = userId)
        val secondId = createMessage(text = "Bonjour!", authorId = userId)

        webTestClient.delete().uri("$MESSAGES_PATH/{id}", firstId)
            .exchange()
            .expectStatus().isNoContent

        assertEquals(listOf(secondId), findMessages(authorId = userId).map { it.id })

        webTestClient.delete().uri("$MESSAGES_PATH/{id}", firstId)
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `deleting a user also deletes their messages`() {
        val aliceId = createUser(name = "Alice")
        val bobId = createUser(name = "Bob")
        createMessage(text = "Hello!", authorId = aliceId)
        val remainingId = createMessage(text = "Bonjour!", authorId = bobId)

        webTestClient.delete().uri("$USERS_PATH/{id}", aliceId)
            .exchange()
            .expectStatus().isNoContent

        webTestClient.get().uri("$MESSAGES_PATH?authorId={id}", aliceId)
            .exchange()
            .expectStatus().isNoContent

        assertEquals(listOf(remainingId), findMessages(authorId = bobId).map { it.id })
    }

    private fun createMessage(text: String, authorId: Long): Long {
        return webTestClient.post().uri(MESSAGES_PATH)
            .bodyValue(MessageCreateRequestForm(text = text, authorId = authorId))
            .exchange()
            .expectStatus().isOk
            .expectBody<MessageCreateResponse>()
            .returnResult()
            .responseBody!!
            .id
    }
}
