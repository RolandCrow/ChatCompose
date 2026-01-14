package com.example.chatcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.chatcompose.conversation.ConversationContent
import com.example.chatcompose.conversation.ConversationUiState
import com.example.chatcompose.data.exampleUiState
import com.example.chatcompose.ui.theme.ChatComposeTheme
import com.example.chatcompose.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val messageWithUsers by viewModel.message.collectAsState()
            val currentUiState = ConversationUiState(
                channelName = "Compose Master",
                initialMessages = messageWithUsers,
                viewModel = viewModel
            )
            ChatComposeTheme {
                ConversationContent(
                    uiState = currentUiState
                )
            }
        }
    }
}
