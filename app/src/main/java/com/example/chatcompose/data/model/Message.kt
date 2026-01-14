package com.example.chatcompose.data.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import com.example.chatcompose.R
import java.time.Clock.*
import java.time.Instant
import java.util.UUID

@Immutable
data class Message (
    val id: String = UUID.randomUUID().toString(),
    val createdOn: Instant? = systemUTC().instant(),
    val roomId: String = "public",
    val text: String = "test",
    val userId: String = UUID.randomUUID().toString(),
    val photoUri: Uri? = null,
    val authorImage: Int = if(userId == "me") R.drawable.profile_photo_android_developer else R.drawable.someone_else
)