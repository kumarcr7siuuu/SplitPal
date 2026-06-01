package com.example.version1sp.ui.theme.Dash


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.version1sp.ui.theme.LocalScale
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import model.FlatCardModel

// Data Models
data class GroupData(
    val id: String,
    val name: String,
)

data class TransactionUser(
    val id: String,
    val name: String,
    val initials: String
)

data class HistoryItemData(
    val payedTo: String,
    val groupName: String,
    val amount: String,
    val isDebit: Boolean,
    val time: String? = null  // ISO-8601 timestamp from backend e.g. "2025-03-21T18:47:26"
)

@Composable
fun ActionButton(
    onPayContactClick: () -> Unit = {},
    onScannerClick: () -> Unit = {}
) {
    val s = LocalScale.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height((96 * s).dp)
            .padding(horizontal = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ActionButtonItem(
            iconRes = R.drawable.scanner,
            description = "gr-scanner",
            onClick = onScannerClick
        )
        ActionButtonItem(
            iconRes = R.drawable.contact,
            description = "contact",
            onClick = onPayContactClick
        )
        ActionButtonItem(iconRes = R.drawable.bank, description = "bank")
        ActionButtonItem(iconRes = R.drawable.token, description = "token")
    }
}

@Composable
fun ActionButtonItem(iconRes: Int, description: String, onClick: () -> Unit = {}) {
    val s = LocalScale.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .height((72 * s).dp)
                .width((72 * s).dp)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.primary, shape = RoundedCornerShape((17 * s).dp))
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                contentDescription = description,
                painter = painterResource(iconRes),
                modifier = Modifier.size((26 * s).dp)
            )
        }
        Box(
            Modifier
                .height((36 * s).dp)
                .width((60 * s).dp)
        ) {
            Text(
                text = description,
                fontSize = (17 * s).sp,
                fontWeight = FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
fun HeaderSection(onSettingsClick: () -> Unit = {}) {
    val s = LocalScale.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size((56 * s).dp)
                .clip(CircleShape)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                .clickable { /* Handle profile click */ },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Ku",
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = (18 * s).sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy((12 * s).dp)) {
            Box(
                modifier = Modifier
                    .size((48 * s).dp)
                    .clip(CircleShape)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { /* Handle notifications */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size((24 * s).dp)
                )
            }

            Box(
                modifier = Modifier
                    .size((48 * s).dp)
                    .clip(CircleShape)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
                    .border(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable { onSettingsClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size((24 * s).dp)
                )
            }
        }
    }
}

@Composable
fun FlatCard(cardData: FlatCardModel, onClick: () -> Unit = {}) {
    val s = LocalScale.current
    Column(
        modifier = Modifier
            .height((156 * s).dp)
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape((24 * s).dp))
            .clickable { onClick() }
            .width((280 * s).dp)
            .padding(start = (14 * s).dp, bottom = (11 * s).dp, top = (16 * s).dp, end = (14 * s).dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((7 * s).dp)) {
                Box(
                    modifier = Modifier
                        .size((41 * s).dp)
                        .clip(CircleShape)
                        .background(androidx.compose.material3.MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cardData.groupName.take(2),
                        fontSize = (13 * s).sp,
                        letterSpacing = -0.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                    )
                }
                Column {
                    Text(
                        text = cardData.groupName,
                        fontSize = (20 * s).sp,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = cardData.paid_by,
                        fontSize = (16 * s).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = cardData.owed_amount,
                fontSize = (26 * s).sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
            )
        }

        Box(
            Modifier
                .height((70 * s).dp)
                .fillMaxWidth()
                .background(color = Color.Transparent)
        ) {
            Image(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape((18 * s).dp)),
                contentDescription = "Card image",
                painter = painterResource(R.drawable.silversmiths),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun GroupSection(
    groups: List<GroupData>,
    onAddClick: () -> Unit,
    onGroupClick: (GroupData) -> Unit,
    onMoreClick: () -> Unit = {}
) {
    val s = LocalScale.current
    Column(Modifier.padding(5.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Group",
                letterSpacing = -0.5.sp,
                fontSize = (28 * s).sp,
                fontWeight = FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
            )
            Image(
                contentDescription = "more_button",
                painter = painterResource(R.drawable.more),
                modifier = Modifier.clickable { onMoreClick() },
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        // Show only add button if no groups
        if (groups.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                AddGroupButton(onClick = onAddClick)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                groups.take(3).forEach { group ->
                    GroupItem(
                        group = group,
                        onClick = { onGroupClick(group) }
                    )
                }
                AddGroupButton(onClick = onAddClick)
            }
        }
    }
}

@Composable
fun GroupItem(group: GroupData, onClick: () -> Unit) {
    val s = LocalScale.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size((72 * s).dp)
                .clip(CircleShape)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = group.name.take(2),
                fontSize = (20 * s).sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
            )
        }
        Box(
            Modifier
                .height((36 * s).dp)
                .width((60 * s).dp)
        ) {
            Text(
                text = group.name,
                fontSize = (17 * s).sp,
                fontWeight = FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
fun AddGroupButton(onClick: () -> Unit) {
    val s = LocalScale.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size((72 * s).dp)
                .clip(CircleShape)
                .border(width = 1.dp, color = androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant, shape = CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+",
                fontSize = (29 * s).sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RecentTransactionSection(
    transactions: List<TransactionUser>,
    onTransactionClick: (TransactionUser) -> Unit,
    onMoreClick: () -> Unit = {}
) {
    val s = LocalScale.current
    Column(Modifier.padding(5.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Individuals",
                letterSpacing = -0.5.sp,
                fontSize = (28 * s).sp,
                fontWeight = FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
            )
            Image(
                contentDescription = "more_button",
                painter = painterResource(R.drawable.more),
                modifier = Modifier.clickable { onMoreClick() },
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No recent contacts",
                    fontSize = 16.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Normal
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = (9 * s).dp),
                horizontalArrangement = Arrangement.spacedBy((29 * s).dp)
            ) {
                transactions.forEach { user ->
                    TransactionItem(
                        user = user,
                        onClick = { onTransactionClick(user) }
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionItem(user: TransactionUser, onClick: () -> Unit) {
    val s = LocalScale.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size((72 * s).dp)
                .clip(CircleShape)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = user.initials,
                fontSize = (20 * s).sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
            )
        }
        Box(
            Modifier
                .height((36 * s).dp)
                .width((60 * s).dp)
        ) {
            Text(
                text = user.name,
                fontSize = (17 * s).sp,
                fontWeight = FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
fun Demo(
    cardList: List<FlatCardModel> = emptyList(),
    groupList: List<GroupData> = emptyList(),
    recentTransactions: List<TransactionUser> = emptyList(),
    historyList: List<HistoryItemData> = emptyList(),
    onAddGroupClick: () -> Unit = {},
    onGroupClick: (GroupData) -> Unit = {},
    onTransactionClick: (TransactionUser) -> Unit = {},
    onCardClick: (String) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onPayContactClick: () -> Unit = {},
    onScannerClick: () -> Unit = {},
    onSeeAllGroupsClick: () -> Unit = {},
    onSeeAllPeopleClick: () -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 4.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(48.dp))

            // Header with Profile and Actions
            HeaderSection(onSettingsClick = onSettingsClick)

            Spacer(modifier = Modifier.height(26.dp))

            // Cards Section
            if (cardList.isNotEmpty()) {
                val scrollState = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp)
                        .height(156.dp)
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    cardList.forEach { card ->
                        FlatCard(cardData = card, onClick = { onCardClick(card.id) })
                    }
                }
                Spacer(modifier = Modifier.height(31.dp))
            }

            ActionButton(
                onPayContactClick = onPayContactClick,
                onScannerClick = onScannerClick
            )

            Spacer(modifier = Modifier.height(28.dp))

            GroupSection(
                groups = groupList,
                onAddClick = onAddGroupClick,
                onGroupClick = onGroupClick,
                onMoreClick = onSeeAllGroupsClick
            )

            Spacer(modifier = Modifier.height(40.dp))

            RecentTransactionSection(
                transactions = recentTransactions.take(4), // Keep dash limit
                onTransactionClick = onTransactionClick,
                onMoreClick = onSeeAllPeopleClick
            )

            Spacer(modifier = Modifier.height(40.dp))

            History(historyList = historyList)
            
            Spacer(modifier = Modifier.height(80.dp)) // Bottom padding
        }
    }
}

// ... (Other sections unchanged) ...

@Composable
fun History(historyList: List<HistoryItemData>) {
    // Helper: parse timestamp and get a display label like "Today", "Yesterday", or "21 Mar"
    fun dateLabel(isoTime: String?): String {
        if (isoTime == null) return "Unknown"
        return try {
            val dt = java.time.LocalDateTime.parse(
                isoTime.substringBefore(".").replace(" ", "T")
            )
            val today = java.time.LocalDate.now()
            val txDate = dt.toLocalDate()
            when {
                txDate == today -> "Today"
                txDate == today.minusDays(1) -> "Yesterday"
                else -> txDate.format(java.time.format.DateTimeFormatter.ofPattern("d MMM"))
            }
        } catch (e: Exception) {
            "Unknown"
        }
    }

    // Group items by their date label, preserving order
    val grouped = historyList.groupBy { dateLabel(it.time) }

    Column(Modifier.padding(5.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "History",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = -0.5.sp,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
            )
            Image(
                contentDescription = "more_button",
                painter = painterResource(R.drawable.more),
                modifier = Modifier.clickable { /* Handle more click */ },
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        
        if (historyList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No transaction history",
                    fontSize = 16.sp,
                    color = Color.Gray
                )
            }
        } else {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                grouped.forEach { (label, items) ->
                    // Date group header
                    Text(
                        text = label,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                    )
                    items.forEach { item ->
                        HistoryItem(item)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryItem(item: HistoryItemData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
//            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.payedTo.take(2).uppercase(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = item.payedTo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = item.groupName,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        }
        Text(
            text = "${if (item.isDebit) "-" else "+"}₹${item.amount}",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (item.isDebit) Color.Red else Color(0xFF00C853)
        )
    }
}

@Composable
fun SpliPalApp(
    viewModel: com.example.version1sp.MainViewModel,
    onSettingsClick: () -> Unit = {},
    onAddGroupClick: () -> Unit = {},
    onGroupClick: (groupId: String, groupName: String) -> Unit = { _, _ -> },
    onPayContactClick: () -> Unit = {},
    onScannerClick: () -> Unit = {},
    onTransactionClick: (TransactionUser) -> Unit = {},
    onCardClick: (String) -> Unit = {},
    onSeeAllGroupsClick: () -> Unit = {},
    onSeeAllPeopleClick: () -> Unit = {}
) {
    // Automatically fetch dashboard data when this screen is displayed
    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.fetchDashboard()
    }

    val dashboard = viewModel.dashboardData

    // Map GraphQL data to UI Models — memoized so they don't re-allocate on every recomposition
    val uiGroups = androidx.compose.runtime.remember(dashboard) {
        dashboard?.groupList?.map { group ->
            GroupData(
                id = group.id ?: "",
                name = group.name ?: ""
            )
        } ?: emptyList()
    }

    val uiCards = androidx.compose.runtime.remember(dashboard) {
        dashboard?.flatcardList?.map { card ->
            FlatCardModel(
                id = card.transactionId,
                groupName = card.groupName ?: "",
                paid_by = card.initiatorName,
                owed_amount = card.amount.toString()
            )
        } ?: emptyList()
    }

    val uiTransactions = androidx.compose.runtime.remember(dashboard) {
        dashboard?.individuals?.mapIndexed { index, individual ->
            TransactionUser(
                id = individual.targetUser ?: index.toString(),
                name = individual.targetUserName ?: "Unknown",
                initials = (individual.targetUserName ?: "U").take(2).uppercase()
            )
        } ?: emptyList()
    }
    
    val uiHistory = androidx.compose.runtime.remember(dashboard) {
        dashboard?.recentTransaction?.map { transaction ->
            HistoryItemData(
                payedTo = transaction.payedToName ?: "Unknown",
                groupName = transaction.groupName ?: "Personal",
                amount = transaction.amount.toString(),
                isDebit = transaction.status.name == "DEBITED",
                time = transaction.time
            )
        } ?: emptyList()
    }

    val isDarkBg = androidx.compose.material3.MaterialTheme.colorScheme.background == Color(0xFF121212) || androidx.compose.material3.MaterialTheme.colorScheme.background == Color.Black
    Box(modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.background)) {
        if (!isDarkBg) {
            Image(
                painter = painterResource(R.drawable.login),
                contentDescription = "bg_vector",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Demo(
            cardList = uiCards,
            groupList = uiGroups,
            recentTransactions = uiTransactions,
            historyList = uiHistory,
            onAddGroupClick = onAddGroupClick,
            onGroupClick = { group -> onGroupClick(group.id, group.name) },
            onTransactionClick = onTransactionClick,
            onCardClick = onCardClick,
            onSettingsClick = onSettingsClick,
            onPayContactClick = onPayContactClick,
            onScannerClick = onScannerClick,
            onSeeAllGroupsClick = onSeeAllGroupsClick,
            onSeeAllPeopleClick = onSeeAllPeopleClick
        )
        }
}

