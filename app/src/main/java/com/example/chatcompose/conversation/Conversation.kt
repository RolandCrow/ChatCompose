package com.example.chatcompose.conversation

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFrom
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.chatcompose.R
import com.example.chatcompose.components.ChatAppBar
import com.example.chatcompose.data.model.Message
import com.example.chatcompose.data.model.MessageUiModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationContent(uiState: ConversationUiState) {
    val scrollState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val topBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topBarState)
    val authorId = uiState.authorId.collectAsStateWithLifecycle()

    LaunchedEffect(key1 = uiState.messages) {
        scope.launch {
            scrollState.scrollToItem(0)
        }
    }

    Surface() {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
            ) {
                Messages(
                    messages = uiState.messages,
                    modifier = Modifier.weight(1f),
                    scrollState = scrollState,
                    authorId = authorId.value
                )
                UserInput(
                    onMessageSent = { content ->
                    uiState.addMessage(content,null)
                                    },
                    modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding(),
                    resetScroll = {
                    scope.launch {
                        scrollState.scrollToItem(0)
                    }
                })
            }
            ChannelNameBar(
                channelName = uiState.channelName,
                scrollBehavior = scrollBehavior
            )
        }
    }
}

@Composable
fun Messages(
    messages: List<MessageUiModel>,
    modifier: Modifier = Modifier,
    authorId: String,
    scrollState: LazyListState,
) {
    val scope = rememberCoroutineScope()
    Box(
        modifier = modifier
    ) {
        LazyColumn(
            reverseLayout = true,
            state = scrollState,
            contentPadding = WindowInsets.statusBars.add(WindowInsets(top = 90.dp)).asPaddingValues(),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(
                items = messages,
                key = {_, message -> message.id}
            ) { index, content ->
                val prevAuthor = messages.getOrNull(index -1 )?.message?.userId
                val nextAuthor = messages.getOrNull(index + 1)?.message?.userId
                val userId = messages.getOrNull(index)?.message?.userId
                val isFirstMessageByAuthor = prevAuthor != content.message.userId
                val isLastMessageByAuthor = nextAuthor != content.message.userId
                MessageUI(
                    onAuthorClick = {},
                    msg = content,
                    authorId = authorId,
                    userId = userId ?: "",
                    isFirstMessageByAuthor = isFirstMessageByAuthor,
                    isLastMessageByAuthor = isLastMessageByAuthor
                )
            }
        }

        val jumpThreshold = with(LocalDensity.current) {
            56.dp.toPx()
        }

        val jumpToBottomButtonEnabled by remember {
            derivedStateOf {
                scrollState.firstVisibleItemIndex != 0 ||
                        scrollState.firstVisibleItemScrollOffset > jumpThreshold
            }
        }

        JumpToButton(
            enabled = jumpToBottomButtonEnabled,
            onClicked = {
                scope.launch {
                    scrollState.animateScrollToItem(0)
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun MessageUI(
    onAuthorClick: (String) -> Unit,
    msg: MessageUiModel,
    authorId: String,
    userId: String,
    isFirstMessageByAuthor: Boolean,
    isLastMessageByAuthor: Boolean,
) {
    val isUserMe = authorId == userId
    val borderColor = if(isUserMe) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.tertiary
    }

    val authorImageId: Int =
        if(isUserMe) R.drawable.profile_photo_android_developer else R.drawable.someone_else
    val spaceBetweenAuthors = if(isLastMessageByAuthor) Modifier.padding(8.dp) else Modifier

    Row(modifier = spaceBetweenAuthors) {
        if(isLastMessageByAuthor) {
            Image(
                modifier = Modifier
                    .clickable(onClick = {onAuthorClick(msg.message.userId)})
                    .padding(horizontal = 16.dp)
                    .size(42.dp)
                    .border(1.5.dp,borderColor, CircleShape)
                    .border(3.dp, MaterialTheme.colorScheme.surface,CircleShape)
                    .clip(CircleShape)
                    .align(Alignment.Top),
                painter = painterResource(id = authorImageId),
                contentScale = ContentScale.Crop,
                contentDescription = null
            )
        } else {
            Spacer(modifier = Modifier.width(74.dp))
        }
        AuthorAndTextMessages(
            msg = msg,
            isUserMe = isUserMe,
            isFirstMessageByAuthor = isFirstMessageByAuthor,
            isLastMessageByAuthor = isLastMessageByAuthor,
            authorClicked = onAuthorClick,
            modifier = Modifier
                .padding(end = 16.dp)
                .weight(1f)
        )
    }
}

@Composable
fun AuthorAndTextMessages(
    msg: MessageUiModel,
    isUserMe: Boolean,
    isFirstMessageByAuthor: Boolean,
    isLastMessageByAuthor: Boolean,
    authorClicked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        if(isLastMessageByAuthor) {
            AuthorNameTimeStamp(msg,isUserMe)
        }
        ChatItemBubble(
         msg.message,
            isUserMe,
            authorClicked = authorClicked
        )
        if(isFirstMessageByAuthor) {
            Spacer(modifier = Modifier.height(8.dp))
        } else {
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun AuthorNameTimeStamp(message: MessageUiModel,isUserMe: Boolean= false) {
    var userFullName: String = message.user.fullName
    if(isUserMe) {
        userFullName = "me"
    }
    Row(modifier = Modifier.semantics(mergeDescendants = true){}) {
        Text(
            text = userFullName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .alignBy(LastBaseline)
                .paddingFrom(LastBaseline, after = 8.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = message.message.createdOn.toString(),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.alignBy(LastBaseline),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ChatItemBubble(
    message: Message,
    isUserMe: Boolean,
    authorClicked: (String) -> Unit
) {
    val chatBubbleShape = RoundedCornerShape(4.dp,20.dp,20.dp,20.dp)
    val pressedState = remember { mutableStateOf(false) }
    val backgroundBubbleColor = if(isUserMe) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Column {
        Surface(
            color = backgroundBubbleColor,
            shape = chatBubbleShape
        ) {
            if(message.text.isNotEmpty()) {
                ClickableMessage(
                    message = message,
                    isUserMe = isUserMe,
                    authorClicked = authorClicked
                )
            }
        }
    }
}

@Composable
fun ClickableMessage(
    message: Message,
    isUserMe: Boolean,
    authorClicked: (String) -> Unit
) {
   val uriHandler = LocalUriHandler.current
   val styledMessage = MessageFormatter(
       text = message.text,
       primary = isUserMe
   )
    Text(
        text = styledMessage,
        style = MaterialTheme.typography.bodyLarge.copy(color = LocalContentColor.current),
        modifier = Modifier.padding(16.dp).pointerInput(Unit) {
            detectTapGestures(
                onTap = { offset ->
                    styledMessage
                        .getStringAnnotations(start = offset.x.toInt(), end = offset.y.toInt())
                        .firstOrNull()
                        ?.let { annotation ->
                            when(annotation.tag) {
                                SymbolAnnotationType.LINK.name -> uriHandler.openUri(annotation.item)
                                SymbolAnnotationType.PERSON.name -> authorClicked(annotation.item)
                                else -> Unit
                            }
                        }
                }
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelNameBar(
    channelName: String,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    ChatAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = channelName,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        actions = {
            Icon(
                imageVector = Icons.Outlined.Info,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clickable(onClick = {})
                    .padding(horizontal = 12.dp, vertical = 16.dp)
                    .height(24.dp),
                contentDescription = stringResource(id = R.string.info)
            )
        },
        scrollBehavior = scrollBehavior,
        modifier = modifier
    )
}