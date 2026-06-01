package com.example.version1sp.ui.theme.Chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.MainViewModel
import com.example.version1sp.R
import com.example.version1sp.data.GroupDueItem
import com.example.version1sp.ui.theme.LocalScale

/**
 * GroupDuesScreen — lists every unpaid split the current user owes in this group.
 * Tapping "Pay" on a due navigates to the existing PAY_TRANSACTION flow.
 *
 * @param groupId   ID of the group whose dues we're listing
 * @param onBackClick   navigate back to GroupChatScreen
 * @param onPayDue  called with (transactionId, splitId, amount) so MainActivity can
 *                  load transaction details and navigate to PAY_TRANSACTION
 */
@Composable
fun GroupDuesScreen(
    viewModel: MainViewModel,
    groupId: String,
    groupName: String,
    onBackClick: () -> Unit = {},
    onPayDue: (transactionId: String, splitId: String) -> Unit = { _, _ -> }
) {
    val s = LocalScale.current
    val dues = viewModel.groupDues
    val isLoading = viewModel.isDuesLoading

    // Fetch dues when screen opens
    LaunchedEffect(groupId) {
        viewModel.fetchGroupDues(groupId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
    ) {

        // ── Top Bar ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.backbutton),
                contentDescription = "back",
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(28.dp)
                    .clickable { onBackClick() },
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    text = "Pay Dues",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    letterSpacing = (-0.04).sp
                )
                Text(
                    text = groupName,
                    fontSize = 13.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = (-0.04).sp
                )
            }
        }

        // ── Content ────────────────────────────────────────────────────────
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            dues.isEmpty() -> {
                // Settled up empty state
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🎉",
                            fontSize = 48.sp
                        )
                        Text(
                            text = "You're all settled up!",
                            fontSize = (18 * s).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF313234),
                            letterSpacing = (-0.04).sp
                        )
                        Text(
                            text = "No pending dues in this group.",
                            fontSize = (14 * s).sp,
                            color = Color.Gray,
                            letterSpacing = (-0.04).sp
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(dues) { due ->
                        DueCard(due = due, onPayClick = { onPayDue(due.transactionId, due.splitId) })
                    }
                }
            }
        }
    }
}

// ── Due Card ────────────────────────────────────────────────────────────────

@Composable
private fun DueCard(due: GroupDueItem, onPayClick: () -> Unit) {
    val s = LocalScale.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF3F3F3), RoundedCornerShape((20 * s).dp))
            .padding(horizontal = (20 * s).dp, vertical = (16 * s).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Paid by ${due.payerName}",
                fontSize = (15 * s).sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF313234),
                letterSpacing = (-0.04).sp
            )
            if (!due.description.isNullOrBlank()) {
                Text(
                    text = due.description,
                    fontSize = (13 * s).sp,
                    color = Color.Gray,
                    maxLines = 1,
                    letterSpacing = (-0.04).sp
                )
            }
            Text(
                text = "₹${due.amount}",
                fontSize = (22 * s).sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F80FF),
                letterSpacing = (-0.04).sp
            )
        }
        Button(
            onClick = onPayClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF313234)),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.height((44 * s).dp)
        ) {
            Text(
                text = "Pay",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = (15 * s).sp,
                letterSpacing = (-0.04).sp
            )
        }
    }
}
