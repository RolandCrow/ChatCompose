package com.example.chatcompose.data.model

import androidx.compose.runtime.Immutable
import java.time.Clock.systemUTC
import java.time.Instant

@Immutable
data class ChatRoom(
    val id: String,
    val name: String,
    val createdOn: Instant? = systemUTC().instant(),
    val messagesCollectionId: String,
    val isPrivate: Boolean = false,
    val collectionId: String?,
    val createdBy: String
)
