package com.example.version1sp.ui.theme.Chat

import com.example.version1sp.R
import com.example.version1sp.MainViewModel
import com.example.version1sp.data.TokenManager

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.ui.theme.LocalScale
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

// 1. The Raw Data (Simulating what comes from your MongoDB/Spring Boot API)
data class ActivityFromApi(
    val id: String,
    val amount: Double,
    val date: String,     // e.g., "13 Oct"
    val payerName: String,
    val payerId: String,  // Crucial: Used to check if it's "Me"
    val isPaid: Boolean,  // Used to decide if it's Paid or Unpaid
    val myShare: Double? = null // Only needed if I owe money
)

// 2. The Logic Enum (Same as before)
enum class MessageType {
    SENDER_ME,      // I paid
    RECEIVER_PAID,  // Someone else paid, and I have settled it (or it doesn't involve me)
    RECEIVER_UNPAID // Someone else paid, and I owe money
}

// 3. The UI Model (The transformed object the UI renders)
data class GroupActivityUiModel(
    val id: String,
    val type: MessageType,
    val amount: String,
    val date: String,
    val name: String,
    val owingAmount: String? = null // For the "Pay $70" button
)

/**
 * Unified Chat Card composable with conditional styling based on MessageType.
 *
 * Styling differences:
 * - SENDER_ME: Blue background (#D6E8FF), shows "Payment by You" title, "Split Added" status
 * - RECEIVER_PAID: Gray background (#EBEBEB), shows "Payment by {name}", "Settled" status with checkmark
 * - RECEIVER_UNPAID: Gray background (#EBEBEB), shows "Payment by {name}", "Pay {owingAmount}" button
 */
@Composable
fun ChatCard(
    data: GroupActivityUiModel,
    onPayClick: (String) -> Unit = {},
    onClick: () -> Unit = {}
) {
    val s = LocalScale.current
    // Conditional styling based on message type
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF121212) || MaterialTheme.colorScheme.background == Color.Black
    val backgroundColor = when (data.type) {
        MessageType.SENDER_ME -> if (isDark) Color(0xFF1E293B) else Color(0xFFD6E8FF)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val titleText = when (data.type) {
        MessageType.SENDER_ME -> "Payment by You"
        else -> "Payment by ${data.name}"
    }

    // Dynamic height based on type (unpaid needs space for button)
    val cardHeight = when (data.type) {
        MessageType.RECEIVER_UNPAID -> (190 * s).dp
        else -> (178 * s).dp
    }

    Box(
        Modifier
            .height(cardHeight)
            .width((260 * s).dp)
            .background(backgroundColor, shape = RoundedCornerShape((40 * s).dp))
            .clickable { onClick() }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = (26 * s).dp, vertical = (20 * s).dp)
        ) {
            // Header row with title, date, and optional more button
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = titleText,
                        fontSize = (16 * s).sp,
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold,
                        overflow = TextOverflow.Ellipsis,
                        letterSpacing = (-0.04).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = data.date,
                        fontSize = (16 * s).sp,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        letterSpacing = (-0.04).sp
                    )
                }
                // Show more button for received payments only
                if (data.type != MessageType.SENDER_ME) {
                    Image(
                        contentDescription = "more-button",
                        painter = painterResource(R.drawable.vectormore),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            Spacer(modifier = Modifier.height((16 * s).dp))

            // Amount display
            Text(
                text = data.amount,
                fontSize = (37 * s).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.04).sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.weight(1f))

            // Bottom section: status or pay button
            when (data.type) {
                MessageType.SENDER_ME -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "Split Added",
                            fontSize = (16 * s).sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.04).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                MessageType.RECEIVER_PAID -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Image(contentDescription = "paid", painter = painterResource(R.drawable.paid), colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant))
                        Text(
                            text = "Settled",
                            fontSize = (16 * s).sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.04).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                MessageType.RECEIVER_UNPAID -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { onPayClick(data.id) },
                            modifier = Modifier.height((40 * s).dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                text = "Pay ${data.owingAmount ?: "₹0"}",
                                color = MaterialTheme.colorScheme.onPrimary,
                                letterSpacing = (-0.04).sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// Legacy composables pointing to unified ChatCard for backward compatibility
@Composable
fun ChatCardByClient(data: GroupActivityUiModel) = ChatCard(data)

@Composable
fun ChatCardPaid(data: GroupActivityUiModel) = ChatCard(data)

@Composable
fun ChatCardUnpaid(data: GroupActivityUiModel, onPayClick: (String) -> Unit) =
    ChatCard(data, onPayClick)

fun addGroupId(t_id: String){

}
// ==================== VIEWMODEL-INTEGRATED GROUP CHAT SCREEN ====================

/**
 * Group Chat Screen that works with MainViewModel and fetches real data.
 * Uses the same card design pattern as UdaipurTripScreen.
 * Now has two swipeable tabs: "Chat" and "Add Expenses".
 *
 * Message Differentiation Logic (using payerPhoneNumber):
 * - SENDER_ME (Right, Blue): Current user paid this transaction (payerPhoneNumber == currentUserPhoneNumber)
 * - RECEIVER_UNPAID (Left, Gray + Pay button): Someone else paid, and current user owes money (status = false)
 * - RECEIVER_PAID (Left, Gray): Someone else paid, and current user has settled (status = true)
 */
@Composable
fun GroupChatScreen(
    viewModel: MainViewModel,
    groupId: String,
    groupName: String,
    currentUserPhoneNumber: String,
    onBackClick: (String) -> Unit,
    onTransactionClick: (String) -> Unit = {},
    onPayClick: (String) -> Unit = {},
    onDetailClick: (String) -> Unit = {},
    onGroupDetailClick: () -> Unit = {},
    onPayDuesClick: () -> Unit = {},
    onAddExpenseClick: (transactionId: String,amount:Int) -> Unit) {
    val timeline = viewModel.groupTimeline
    val isLoading = viewModel.isLoading
    val hasMore = viewModel.timelineHasMore
    val chatListState = androidx.compose.foundation.lazy.rememberLazyListState()

    // Pager state for Chat / Add Expenses tabs
    val pagerState = rememberPagerState(initialPage = 0) { 2 }
    val coroutineScope = rememberCoroutineScope()
    val tabTitles = listOf("Chat", "Add Expenses")

    // Fetch timeline when screen opens
    androidx.compose.runtime.LaunchedEffect(groupId) {
        viewModel.fetchGroupTimeline(groupId)
        viewModel.dashboardData
    }

    // Pagination logic
    val shouldLoadMore = androidx.compose.runtime.remember {
        androidx.compose.runtime.derivedStateOf {
            val totalItemsCount = chatListState.layoutInfo.totalItemsCount
            val lastVisibleItemIndex = chatListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            hasMore && (lastVisibleItemIndex >= totalItemsCount - 5)
        }
    }

    androidx.compose.runtime.LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value) {
            viewModel.loadMoreTimeline()
        }
    }

    // Map API data to UI model using the MessageType logic
    val messages = androidx.compose.runtime.remember(timeline, currentUserPhoneNumber) {
        timeline.map { chat ->
            val type = when {
                chat.payerPhoneNumber == currentUserPhoneNumber -> MessageType.SENDER_ME
                !chat.status -> MessageType.RECEIVER_UNPAID
                else -> MessageType.RECEIVER_PAID
            }

            GroupActivityUiModel(
                id = chat.id?.toString() ?: "",
                type = type,
                amount = "₹${chat.total_amount}",
                date = chat.groupName ?: "",
                name = if (type == MessageType.SENDER_ME) "You" else (chat.payerPhoneNumber ?: "Unknown"),
                owingAmount = if (type == MessageType.RECEIVER_UNPAID) "₹${chat.owend_amount}" else null
            )
        }
    }

    // Filter debit-only recent transactions from dashboard data
    val debitTransactions = androidx.compose.runtime.remember(viewModel.dashboardData) {
        viewModel.dashboardData?.recentTransaction
            ?.filter { it.status == com.example.version1sp.data.TransactionStatus.DEBITED }
            ?: emptyList()
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
            ) {
                // ── Header bar ──────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.backbutton),
                        contentDescription = "back-button",
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(28.dp)
                            .clickable {
                                viewModel.clearTimelineState()
                                onBackClick(groupId)
                            },
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                    )

                    Text(
                        text = groupName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = (-0.04).sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    IconButton(
                        onClick = { onGroupDetailClick() },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Group details",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                // ── Tab Row ─────────────────────────────────────────────────
                TabRow(
                    selectedTabIndex = pagerState.currentPage,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                            height = 2.dp,
                            color = MaterialTheme.colorScheme.surfaceDim
                        )
                    }
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = {
                                coroutineScope.launch { pagerState.animateScrollToPage(index) }
                            },
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = if (pagerState.currentPage == index) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 15.sp,
                                    letterSpacing = (-0.04).sp
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) { page ->
            when (page) {
                // ════════════════════════════════════════════════════════════
                // TAB 0 — Chat
                // ════════════════════════════════════════════════════════════
                0 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        LazyColumn(
                            state = chatListState,
                            reverseLayout = true,
                            contentPadding = PaddingValues(start = 16.dp,  end = 16.dp, bottom =130.dp , top = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(messages, key = { it.id }) { message ->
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
                                        onPayClick = {
                                            onPayClick(message.id)
                                        },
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
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        androidx.compose.material3.CircularProgressIndicator()
                                    }
                                }
                            }
                        }

                        if (messages.isEmpty() && !isLoading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(text = "No transactions yet", color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = (-0.04).sp)
                            }
                        }

                        // Bottom buttons
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.background.copy(
                                                alpha = 0.0f
                                            ), MaterialTheme.colorScheme.background
                                        )
                                    )
                                )
                                .padding(end = 23.dp, bottom = 24.dp),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 24.dp)
                            ) {
                                Button(
                                    onClick = { onPayDuesClick() },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(28.dp),
                                    modifier = Modifier.height(56.dp)
                                ) {
                                    Text(
                                        text = "Pay dues",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        letterSpacing = (-0.04).sp
                                    )
                                }
                                Button(
                                    onClick = { },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = CircleShape,
                                    modifier = Modifier.size(56.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = "Scan",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // ════════════════════════════════════════════════════════════
                // TAB 1 — Add Expenses
                // ════════════════════════════════════════════════════════════
                1 -> {
                    AddExpensesTab(
                        debitTransactions = debitTransactions,
                        isLoading = isLoading,
                        currentGroupName = groupName,
                        onAddExpenseClick = onAddExpenseClick
                    )
                }
            }
        }
    }
}

fun String?.toCustomUiString(): String {
    if (this.isNullOrBlank()) return "Unknown Date"

    return try {
        // 1. Parse the backend's ISO string ("2026-03-22T12:18:27.091") into a LocalDateTime object
        val parsedDate = LocalDateTime.parse(this)

        // 2. Format it into your beautiful UI design
        val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
        parsedDate.format(formatter)
    } catch (e: DateTimeParseException) {
        // Fallback just in case the backend sends weird data
        "Invalid Date"
    }
}


var groupId by mutableStateOf<String?>(null)
// ==================== ADD EXPENSES TAB ====================

@Composable
fun AddExpensesTab(
    debitTransactions: List<com.example.version1sp.data.RecentTransaction>,
    isLoading: Boolean,
    currentGroupName: String,
    onAddExpenseClick: (String, Int) -> Unit
) {
    var selectedItem by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val s = LocalScale.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        } else if (debitTransactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No expenses yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp,
                    letterSpacing = (-0.04).sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp) // Leave room for the button
            ) {
                // Group transactions by group name (acting as date grouping from API)
                val grouped = debitTransactions.groupBy { it.time.toCustomUiString() ?:"other"  }

                grouped.forEach { (groupLabel, transactions) ->
                    // Section header (date / group label)
                    item {
                        Text(
                            text = groupLabel,
                            fontSize = (14 * s).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                            letterSpacing = (-0.04).sp
                        )
                    }

                    itemsIndexed(transactions) { index, transaction ->

                        // 2. Use the ID if it exists, otherwise safely fallback to the row's index
                        val currentTxId = transaction.id?.toString() ?: "fallback_${groupLabel}_$index"// 3. Check if THIS specific transaction is the selected one
                        val isSelected = (selectedItem?.first == currentTxId)

                        ExpenseRow(
                            name = transaction.payedToName ?: "Unknown",
                            amount = transaction.amount,
                            isSelected = isSelected,
                            isAlreadyInGroup = transaction.groupName == currentGroupName,
                            onClick = {
                                selectedItem = Pair(currentTxId, transaction.amount)
                            }
                        )
                    }
                }
            }
        }

        // ── "Add Expense" button at bottom ──────────────────────────────
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Button(
                onClick = { selectedItem?.let { item ->
                    // item.first is the ID, item.second is the amount
                    onAddExpenseClick(item.first, item.second)
                } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
                enabled = selectedItem != null && selectedItem?.first?.startsWith("fallback_") == false,            ) {
                Text(
                    text = "Add Expense",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    letterSpacing = (-0.04).sp,
                )
            }
        }
    }
}


// ==================== EXPENSE ROW ====================
@Composable
fun ExpenseRow(
    name: String,
    amount: Int,
    isSelected: Boolean, // <-- 1. Add this parameter
    isAlreadyInGroup: Boolean = false,
    onClick: () -> Unit
) {
    val s = LocalScale.current
    val initials = name.split(" ")
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .take(2)
        .joinToString("")

    // 2. Define the selection colors (matching your ChatCard logic)

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF121212) || MaterialTheme.colorScheme.background == Color.Black
    val selectedBackgroundColor = if (isDark) Color(0xFF1E293B) else Color(0xFFD6E8FF) // #D6E8FF is your light blue

    Row(
        modifier = Modifier
            .graphicsLayer { alpha = if (isAlreadyInGroup) 0.5f else 1f }
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp) // Spacing between rows
            .clip(RoundedCornerShape(16.dp))             // 4. Round the corners first!
            .background(if (isSelected) selectedBackgroundColor else Color.Transparent) // 5. Apply light blue if selected
            .clickable(enabled = !isAlreadyInGroup, onClick = onClick)                // 6. The click listener
            .padding(vertical = 8.dp, horizontal = 8.dp), // Inner padding
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // --- Avatar + Name ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size((44 * s).dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = Color.White,
                    fontSize = (14 * s).sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width((12 * s).dp))
            Text(
                text = name,
                fontSize = (16 * s).sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = (-0.04).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // --- Amount ---
        Text(
            text = "₹$amount",
            fontSize = (20 * s).sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            letterSpacing = (-0.04).sp
        )
    }
}