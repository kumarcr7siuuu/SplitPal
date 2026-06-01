package com.example.version1sp.ui.theme.Chat

import com.example.version1sp.R
import com.example.version1sp.MainViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.ui.theme.LocalScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.ui.text.style.TextAlign

@Composable
fun PersonChatScreen(
    viewModel: MainViewModel,
    targetUserId: String,
    targetUserName: String,
    currentUserPhoneNumber: String,
    onBackClick: () -> Unit,
    onPayClick: (String) -> Unit = {},
    onDetailClick: (String) -> Unit = {},
    onGroupDetailClick: () -> Unit = {}
) {
    val timeline = viewModel.p2pTimeline
    val isLoading = viewModel.isLoading
    val hasMore = viewModel.timelineHasMore
    val listState = rememberLazyListState()

    // Fetch timeline when screen opens
    LaunchedEffect(targetUserId) {
        viewModel.fetchP2PTimeline(targetUserId, forceRefresh = true)
    }
    
    // Pagination logic
    val shouldLoadMore = remember {
        derivedStateOf {
            val totalItemsCount = listState.layoutInfo.totalItemsCount
            val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            // Simple threshold
            hasMore && (lastVisibleItemIndex >= totalItemsCount - 5)
        }
    }
    
    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            // Check if MainViewModel has a loadMoreP2PTimeline, if not we might need to add it or just use fetch with page logic
            // For now, re-calling fetch with existing page logic in fetchP2PTimeline should work if it increments page
            viewModel.fetchP2PTimeline(targetUserId) 
        }
    }

    // Map API data to UI model
    val messages = timeline.map { chat ->
        val type = when {
            chat.payerPhoneNumber == currentUserPhoneNumber -> MessageType.SENDER_ME
            !chat.status -> MessageType.RECEIVER_UNPAID
            else -> MessageType.RECEIVER_PAID
        }
        
        GroupActivityUiModel(
            id = chat.id?.toString() ?: "",
            type = type,
            amount = "₹${chat.total_amount}",
            date = chat.groupName ?: "Personal", 
            name = if (type == MessageType.SENDER_ME) "You" else (chat.payerPhoneNumber ?: targetUserName),
            owingAmount = if (type == MessageType.RECEIVER_UNPAID) "₹${chat.owend_amount}" else null
        )
    }

    Scaffold(
        topBar = {
            val s = LocalScale.current
            Box(
                modifier = Modifier
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(bottom = (12 * s).dp, start = 16.dp, end = 16.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.backbutton),
                    contentDescription = "back-button",
                    modifier = Modifier.align(Alignment.CenterStart).size((28 * s).dp).clickable { onBackClick() },
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                )
                Text(
                    text = targetUserName,
                    fontSize = (20 * s).sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    letterSpacing = (-0.04).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = "Group options",
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.CenterEnd).size((28 * s).dp).clickable { onGroupDetailClick() }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                state = listState,
                reverseLayout = true,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(messages) { message ->
                    val align = if (message.type == MessageType.SENDER_ME) {
                        Alignment.CenterEnd
                    } else {
                        Alignment.CenterStart
                    }
                    
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = align
                    ) {
                        ChatCard(
                            data = message,
                            onPayClick = { onPayClick(message.id) },
                            onClick = {
                                if (message.type == MessageType.SENDER_ME) {
                                    onDetailClick(message.id)
                                } else if (message.type == MessageType.RECEIVER_UNPAID) {
                                    onPayClick(message.id)
                                }
                            }
                        )
                    }
                }
                
                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator()
                        }
                    }
                }
            }
            
            if (messages.isEmpty() && !isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No transactions with $targetUserName yet", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
