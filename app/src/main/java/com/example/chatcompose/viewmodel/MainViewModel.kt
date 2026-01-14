package com.example.chatcompose.viewmodel

import android.net.Uri
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatcompose.data.DEFAULT_PUBLIC_ROOM_MESSAGES_COLLECTION_ID
import com.example.chatcompose.data.initialMessages
import com.example.chatcompose.data.model.ChatRoom
import com.example.chatcompose.data.model.Message
import com.example.chatcompose.data.model.MessageUiModel
import com.example.chatcompose.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import java.util.UUID

class MainViewModel: ViewModel() {
    private val userId = UUID.randomUUID().toString()
    var currentUserId = MutableStateFlow(userId)

    private val _message: MutableList<MessageUiModel> = initialMessages.toMutableStateList()
    private val _messageFlow: MutableStateFlow<List<MessageUiModel>> by lazy {
        MutableStateFlow(emptyList())
    }
    val message = _messageFlow.asStateFlow()

    private val emptyChatRoom = ChatRoom(
        id = "public",
        name = "Android Apprentice",
        createdOn = Clock.systemUTC().instant(),
        messagesCollectionId = DEFAULT_PUBLIC_ROOM_MESSAGES_COLLECTION_ID,
        isPrivate = false,
        collectionId = "public",
        createdBy = "User"
    )

    private val _currentChatRoom = MutableStateFlow(emptyChatRoom)
    val currentRoom = _currentChatRoom.asStateFlow()

    fun onCreatedNewMessageClick(messageText: String,photoUri: Uri?) {
        val currentMoment: Instant = Clock.systemUTC().instant()
        val message = Message(
            UUID.randomUUID().toString(),
            currentMoment,
            currentRoom.value.id,
            messageText,
            userId,
            photoUri

        )

        if(message.photoUri == null) {
            viewModelScope.launch(Dispatchers.Default) {
                createMessageForRoom(message,currentRoom.value)
            }
        }
    }

    suspend fun createMessageForRoom(message: Message,chatRoom: ChatRoom) {
        val user = User(userId)
        val messageUIModel = MessageUiModel(message,user)
        _message.add(0,messageUIModel)
        _messageFlow.emit(_message)
    }
}