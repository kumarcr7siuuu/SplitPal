package com.example.version1sp.ui.theme.Dash


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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

data class CardData(
    val id: String,
    val title: String,
    val ownerName: String,
    val amount: String,
    val imageRes: Int
)

@Composable
fun ActionButton() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .padding(horizontal = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ActionButtonItem(iconRes = R.drawable.scanner, description = "gr-scanner")
        ActionButtonItem(iconRes = R.drawable.contact, description = "contact")
        ActionButtonItem(iconRes = R.drawable.bank, description = "bank")
        ActionButtonItem(iconRes = R.drawable.token, description = "token")
    }
}

@Composable
fun ActionButtonItem(iconRes: Int, description: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .height(66.dp)
                .width(66.dp)
                .background(Color(0xFF313234), shape = RoundedCornerShape(17.dp))
                .clickable { /* Handle click */ },
            contentAlignment = Alignment.Center
        ) {
            Image(
                contentDescription = description,
                painter = painterResource(iconRes),
                modifier = Modifier.size(26.dp)
            )
        }
        Box(
            Modifier
                .height(36.dp)
                .width(60.dp)
        ) {
            Text(
                text = description,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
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
    onAddGroupClick: () -> Unit = {},
    onGroupClick: (GroupData) -> Unit = {},
    onTransactionClick: (TransactionUser) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(48.dp))

            // Header with Profile and Actions
            HeaderSection()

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
                        FlatCard(cardData = card)
                    }
                }
                Spacer(modifier = Modifier.height(31.dp))
            }

            ActionButton()

            Spacer(modifier = Modifier.height(28.dp))

            GroupSection(
                groups = groupList,
                onAddClick = onAddGroupClick,
                onGroupClick = onGroupClick
            )

            Spacer(modifier = Modifier.height(40.dp))

            RecentTransactionSection(
                transactions = recentTransactions.take(4), // Only 4 recent transactions
                onTransactionClick = onTransactionClick
            )

            Spacer(modifier = Modifier.height(40.dp))

            History()
        }
    }
}

@Composable
fun HeaderSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0E0E0))
                .clickable { /* Handle profile click */ },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Ku",
                color = Color.Black,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFE5E5))
                    .clickable { /* Handle notifications */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE0E0E0), CircleShape)
                    .clickable { /* Handle settings */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun FlatCard(cardData: FlatCardModel) {
    Column(
        modifier = Modifier
            .height(156.dp)
            .background(Color(0x79BEBEBF), RoundedCornerShape(24.dp))
            .padding(start = 14.dp, bottom = 11.dp, top = 16.dp, end = 14.dp)
            .clickable { /* Handle card click */ },
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            Modifier.width(300.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(
                    modifier = Modifier
                        .size(41.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF313234)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
//                        heere we will use initials of the usern ame string
                        text = cardData.groupName.take(2),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Column {
                    Text(
                        text = cardData.groupName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = cardData.paid_by,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = cardData.owed_amount,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Box(
            Modifier
                .height(70.dp)
                .width(305.dp)
                .background(color = Color.Transparent)
        ) {
            Image(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp)),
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
    onGroupClick: (GroupData) -> Unit
) {
    Column(Modifier.padding(5.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Group",
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Image(
                contentDescription = "more_button",
                painter = painterResource(R.drawable.more),
                modifier = Modifier.clickable { /* Handle more click */ }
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(Color(0xFF313234)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = group.name.take(2),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Box(
            Modifier
                .height(36.dp)
                .width(60.dp)
        ) {
            Text(
                text = group.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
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
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .border(width = 1.dp, color = Color.Black, shape = CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun RecentTransactionSection(
    transactions: List<TransactionUser>,
    onTransactionClick: (TransactionUser) -> Unit
) {
    Column(Modifier.padding(5.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Recent transaction",
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Image(
                contentDescription = "more_button",
                painter = painterResource(R.drawable.more),
                modifier = Modifier.clickable { /* Handle more click */ }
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
                    text = "No recent transactions",
                    fontSize = 16.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Normal
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp),
                horizontalArrangement = Arrangement.SpaceBetween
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(Color(0xFF313234)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = user.initials,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Box(
            Modifier
                .height(36.dp)
                .width(60.dp)
        ) {
            Text(
                text = user.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
fun History() {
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
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Image(
                contentDescription = "more_button",
                painter = painterResource(R.drawable.more),
                modifier = Modifier.clickable { /* Handle more click */ }
            )
        }
    }
    Spacer(modifier = Modifier.height(14.dp))
}

@Composable
fun SpliPalApp(viewModel: com.example.version1sp.MainViewModel) {
    val groups = viewModel.groups
    val debts = viewModel.debts

    val transactions = viewModel.transactions

    // Map Domain Objects to UI Models
    val uiGroups = groups.map { group ->
        GroupData(
            id = group.id ?: "",
            name = group.name
        )
    }

    val uiCards = debts.map { debt ->
        FlatCardModel(
            id = debt.id,
            groupName = debt.groupName,
            paid_by = debt.paid_by,
            owed_amount = debt.owed_amount.toString()
        )
    }

    // Map Transactions
    val uiTransactions = transactions.map { trans ->
        TransactionUser(
            id = trans.id ?: "",
            // Use real userName if available, otherwise fallback
            name = trans.userName ?: "User ${trans.userId.take(5)}...", 
            initials = (trans.userName?.take(2) ?: trans.userId.take(2)).uppercase()
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
//        Image(
//            painter = painterResource(R.drawable.dasvec),
//            contentDescription = "bg_vector",
//            contentScale = ContentScale.None,
//            modifier = Modifier.fillMaxSize()
//        )
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFFEFEFEF)))
        Demo(
            cardList = uiCards,
            groupList = uiGroups,
            recentTransactions = uiTransactions,
            onAddGroupClick = { /* Handle add group */ },
            onGroupClick = { group -> /* Handle group click */ },
            onTransactionClick = { user -> /* Handle transaction click */ }
        )
    }
}

// For testing empty states
@Preview(showBackground = true, name = "Empty State")
@Composable
fun SpliPalAppEmpty() {
    Box(modifier = Modifier.fillMaxSize()) {
//        Image(
//            painter = painterResource(R.drawable.dasvec),
//            contentDescription = "bg_vector",
//            contentScale = ContentScale.None,
//            modifier = Modifier.fillMaxSize()
//        )
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFFEFEFEF)))
        Demo(
            cardList = emptyList(),
            groupList = emptyList(),
            recentTransactions = emptyList()
        )
    }
}

@Preview(showBackground = true, name = "Dashboard Content")
@Composable
fun DashPreview() {
    // Dummy Data
    val dummyCards = listOf(
        FlatCardModel(id = "1", groupName = "Trip to Goa", paid_by = "You", owed_amount = "$500"),
        FlatCardModel(id = "2", groupName = "Home Rent", paid_by = "Alice", owed_amount = "$1200"),
        FlatCardModel(id = "3", groupName = "Dinner", paid_by = "Bob", owed_amount = "$300")
    )

    val dummyGroups = listOf(
        GroupData(id = "1", name = "Roommates"),
        GroupData(id = "2", name = "Office Lunch"),
        GroupData(id = "3", name = "Goa Trip"),
        GroupData(id = "4", name = "Family")
    )

    val dummyTransactions = listOf(
        TransactionUser(id = "1", name = "Alice Smith", initials = "AS"),
        TransactionUser(id = "2", name = "Bob Jones", initials = "BJ"),
        TransactionUser(id = "3", name = "Charlie Day", initials = "CD"),
        TransactionUser(id = "4", name = "David Lee", initials = "DL")
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFFEFEFEF)))
        Demo(
            cardList = dummyCards,
            groupList = dummyGroups,
            recentTransactions = dummyTransactions
        )
    }
}