package com.example.chatcompose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.example.chatcompose.R

@Composable
fun ChatIcon(
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val semantics = Modifier

    Box(modifier = modifier.then(semantics)) {
        Icon(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = null,
            tint = Color(0xFFFF5A00)
        )
        Icon(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = null,
            tint = Color.White
        )
    }
}