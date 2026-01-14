package com.example.chatcompose.conversation

import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf

@Composable
fun BackHandler(onBackPressed: ()-> Unit) {
    val currentOnBackPressed by rememberUpdatedState(onBackPressed)
    val localBackPressedDispatcher = staticCompositionLocalOf<OnBackPressedDispatcher>{error("No Back Dispatcher provided")}

    val backCallback = remember {
        object: OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                currentOnBackPressed()
            }
        }
    }

    val backDispatcher = localBackPressedDispatcher.current

    DisposableEffect(backDispatcher) {
        backDispatcher.addCallback(backCallback)
        onDispose {
            backCallback.remove()
        }
    }
}

val localBackPressedDispatcher =
    staticCompositionLocalOf<OnBackPressedDispatcher> {error("No Back Dispatcher Provider")  }