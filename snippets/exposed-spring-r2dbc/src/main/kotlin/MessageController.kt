@file:Suppress("InvalidPackageDeclaration")

package com.example.exposedspringr2dbc

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/messages")
class MessageController(
    private val messageService: MessageService,
) {
    // Read All Messages, optionally only those written by a User
    @GetMapping
    suspend fun findMessages(
        @RequestParam authorId: Long? = null
    ): ResponseEntity<List<MessageResponse>> {
        val messages = messageService.findMessages(authorId?.let { UserId(it) })
        val response = messages.map { it.toResponse() }

        return if (response.isNotEmpty()) {
            ResponseEntity.ok(response)
        } else {
            ResponseEntity.noContent().build()
        }
    }

    // Read Message
    @GetMapping("/{id}")
    suspend fun findMessageById(
        @PathVariable id: Long
    ): ResponseEntity<MessageResponse> {
        val message = messageService.findMessageById(MessageId(id))

        return if (message != null) {
            ResponseEntity.ok(message.toResponse())
        } else {
            ResponseEntity.notFound().build()
        }
    }

    data class MessageResponse(
        val id: Long,
        val text: String,
        val authorId: Long,
        val authorName: String,
    )

    private fun Message.toResponse() = MessageResponse(
        id = id.value,
        text = text,
        authorId = author.id.value,
        authorName = author.name,
    )

    // Create Message
    @PostMapping
    suspend fun create(
        @RequestBody form: MessageCreateRequestForm
    ): ResponseEntity<MessageCreateResponse> {
        val messageId = messageService.create(
            MessageCreateRequest(
                text = form.text,
                authorId = UserId(form.authorId),
            )
        )

        return if (messageId != null) {
            ResponseEntity.ok(MessageCreateResponse(id = messageId.value))
        } else {
            // the requested author does not exist
            ResponseEntity.badRequest().build()
        }
    }

    data class MessageCreateRequestForm(
        val text: String,
        val authorId: Long,
    )

    data class MessageCreateResponse(val id: Long)

    // Delete Message
    @DeleteMapping("/{id}")
    suspend fun delete(
        @PathVariable id: Long
    ): ResponseEntity<Unit> {
        val deleted = messageService.delete(MessageId(id))

        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
