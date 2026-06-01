
package com.example.version1sp.ui.theme.Chat

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.MainViewModel
import com.example.version1sp.data.SplitDetail
import com.example.version1sp.data.TokenManager
import com.example.version1sp.ui.theme.LocalScale

// ─────────────────────────────────────────────────────────────────────────────
// Pure rebalance helper
// ─────────────────────────────────────────────────────────────────────────────
private fun rebalanceSplits(
    splits: List<SplitDetail>,
    editedId: String,
    newAmount: Int
): List<SplitDetail> {
    val original = splits.first { it.splitId == editedId }
    val delta    = newAmount - original.amount       // positive = user raised their amount
    val others   = splits.filter { it.splitId != editedId }
    if (others.isEmpty()) return splits.map { if (it.splitId == editedId) it.copy(amount = newAmount) else it }

    val perPerson = -delta / others.size
    val remainder = -delta % others.size             // absorb into the first other member
    return splits.map { s ->
        when {
            s.splitId == editedId    -> s.copy(amount = newAmount)
            s.splitId == others.first().splitId -> s.copy(amount = s.amount + perPerson + remainder)
            else                     -> s.copy(amount = s.amount + perPerson)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Screen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun TransactionDetailScreen(
    viewModel: MainViewModel,
    transactionId: String,
    onBackClick: () -> Unit
) {
    val details   = viewModel.transactionDetails
    val isLoading = viewModel.isLoading

    // Only fetch if the ViewModel doesn't already have data for this transaction
    // (MainActivity pre-fetches before navigating, so this is usually a no-op)
    LaunchedEffect(transactionId) {
        if (transactionId.isNotBlank() && details?.id != transactionId) {
            viewModel.fetchTransactionDetails(transactionId)
        }
    }

    // ── local mutable split state ────────────────────────────────────────────
    var localSplits  by remember(details) { mutableStateOf<List<SplitDetail>>(details?.splits ?: emptyList()) }
    val isDirty      = localSplits != (details?.splits ?: emptyList<SplitDetail>())

    // ── edit mode ────────────────────────────────────────────────────────────
    var isEditing    by remember { mutableStateOf(false) }

    // ── who is the initiator? ────────────────────────────────────────────────
    val currentPhone = TokenManager.getPhoneNumber() ?: ""
    val isInitiator  = details?.payedBy?.id?.toString() != null   // backend owns the id check;
    // We additionally guard by comparing phone numbers stored at login:
    // payedBy has no phone field in PayerInfo – so we check the name == currentUser name
    val isInitiatorByName = details?.payedBy?.name == viewModel.currentUser?.userName

    // ── per-edit confirm dialog ──────────────────────────────────────────────
    // Pair<splitId, newAmount>
    var pendingEdit  by remember { mutableStateOf<Pair<String, Int>?>(null) }

    // ── unsaved-changes dialog on back ───────────────────────────────────────
    var showUnsavedDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = isDirty) { showUnsavedDialog = true }

    // ── dialogs ─────────────────────────────────────────────────────────────
    if (pendingEdit != null) {
        val (editedId, newAmt) = pendingEdit!!
        val editedName = localSplits.firstOrNull { it.splitId == editedId }?.userName ?: ""
        AlertDialog(
            onDismissRequest = { pendingEdit = null },
            containerColor   = MaterialTheme.colorScheme.surface,
            shape            = RoundedCornerShape(20.dp),
            title = { Text("Confirm update", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text  = {
                Text("Set ${editedName}'s share to ₹$newAmt?\nOther members will be adjusted automatically.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            confirmButton = {
                TextButton(onClick = {
                    localSplits = rebalanceSplits(localSplits, editedId, newAmt)
                    pendingEdit = null
                }) { Text("Confirm", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingEdit = null }) { Text("Cancel", color = Color.Gray) }
            }
        )
    }

    if (showUnsavedDialog) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            containerColor   = MaterialTheme.colorScheme.surface,
            shape            = RoundedCornerShape(20.dp),
            title = { Text("Unsaved changes", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text  = { Text("You have unsaved split changes. Save before leaving?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = {
                    showUnsavedDialog = false
                    viewModel.updateSplitAmounts(transactionId, localSplits) { onBackClick() }
                }) { Text("Save & Exit", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showUnsavedDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(onClick = { showUnsavedDialog = false; onBackClick() }) {
                        Text("Discard", color = Color(0xFFD32F2F))
                    }
                }
            }
        )
    }

    // ── scaffold ─────────────────────────────────────────────────────────────
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            val s = LocalScale.current
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(bottom = (16 * s).dp, start = 16.dp, end = 16.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.backbutton),
                    contentDescription = "back",
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size((28 * s).dp)
                        .clickable { if (isDirty) showUnsavedDialog = true else onBackClick() },
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                )
                Text(
                    text = details?.groupName ?: "Transaction Details",
                    fontSize = (20 * s).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        },
        bottomBar = {
            if (isEditing && details != null) {
                val s = LocalScale.current
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = (16 * s).dp, vertical = (16 * s).dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.updateSplitAmounts(transactionId, localSplits) {
                                isEditing = false
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((52 * s).dp),
                        shape  = RoundedCornerShape((16 * s).dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = if (isLoading) "Saving…" else "Save Changes",
                            fontWeight = FontWeight.Bold,
                            fontSize   = (16 * s).sp,
                            color      = Color.White
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                isLoading && details == null -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.primary)
                }
                details != null -> {
                    val s = LocalScale.current
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = (24 * s).dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            Spacer(modifier = Modifier.height((20 * s).dp))

                            // ── Paid by row ──────────────────────────────────
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size((50 * s).dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = details.payedBy.name.take(2).uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (14 * s).sp
                                    )
                                }
                                Spacer(modifier = Modifier.width((12 * s).dp))
                                Column {
                                    Text("Payed By", color = Color.Gray, fontSize = (13 * s).sp)
                                    Text(
                                        text = details.payedBy.name,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = (15 * s).sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    if (details.payedBy.upiId != null) {
                                        Text(
                                            text = details.payedBy.upiId,
                                            color = Color.Gray,
                                            fontSize = (12 * s).sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(
                                    painter = painterResource(R.drawable.vectormore),
                                    contentDescription = "copy",
                                    tint = Color.Gray,
                                    modifier = Modifier.size((20 * s).dp)
                                )
                            }

                            Spacer(modifier = Modifier.height((80 * s).dp))

                            // ── Total amount ─────────────────────────────────
                            Text(
                                text = "₹${details.amount}",
                                fontSize = (80 * s).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Spacer(modifier = Modifier.height((42 * s).dp))

                            // ── Description ──────────────────────────────────
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((80 * s).dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape((16 * s).dp))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = details.description ?: "No description",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = (15 * s).sp
                                )
                            }

                            Spacer(modifier = Modifier.height((30 * s).dp))

                            // ── Members header ────────────────────────────────
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Member",
                                    fontSize = (20 * s).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                // Pencil only visible if current user is the initiator
                                if (isInitiatorByName) {
                                    Icon(
                                        imageVector = Icons.Outlined.DriveFileRenameOutline,
                                        contentDescription = "Edit splits",
                                        modifier = Modifier
                                            .size((22 * s).dp)
                                            .clickable { isEditing = !isEditing },
                                        tint = if (isEditing) Color(0xFF1F80FF) else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height((16 * s).dp))
                        }

                        // ── Split rows ────────────────────────────────────────
                        items(items = localSplits, key = { it.splitId }) { split ->
                            MemberSplitRow(
                                split     = split,
                                isEditing = isEditing,
                                onEditConfirm = { newAmt ->
                                    pendingEdit = Pair(split.splitId, newAmt)
                                }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
                viewModel.error != null -> {
                    Text(
                        text = viewModel.error ?: "Unknown error",
                        color = Color.Red,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Member split row — editable when isEditing == true
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun MemberSplitRow(
    split: SplitDetail,
    isEditing: Boolean = false,
    onEditConfirm: (Int) -> Unit = {}
) {
    val s = LocalScale.current
    // Local text field state — reset when edit mode is toggled off or amount gets auto-rebalanced
    var amountText by remember(isEditing, split.amount) { mutableStateOf(split.amount.toString()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // ── Avatar + name ─────────────────────────────────────────────────────
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size((44 * s).dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = split.userName.split(" ")
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .take(2).joinToString(""),
                    color = Color.White,
                    fontSize = (14 * s).sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width((12 * s).dp))
            Column {
                Text(split.userName, fontWeight = FontWeight.Bold, fontSize = (15 * s).sp, color = MaterialTheme.colorScheme.onBackground)
                Text(
                    text = if (split.status) "Paid" else "Un-Paid",
                    color = if (split.status) Color(0xFF4CAF50) else Color.Gray,
                    fontSize = (13 * s).sp
                )
            }
        }

        // ── Amount — TextField in edit mode, Text otherwise ───────────────────
        if (isEditing) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                modifier = Modifier
                    .width((90 * s).dp)
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused && amountText == split.amount.toString()) {
                            amountText = ""
                        } else if (!focusState.isFocused && amountText.isBlank()) {
                            amountText = split.amount.toString()
                        }
                    },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                label = { Text("₹", fontSize = (12 * s).sp) },
                shape = RoundedCornerShape((12 * s).dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor     = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor   = MaterialTheme.colorScheme.onSurface,
                    focusedBorderColor   = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedLabelColor    = MaterialTheme.colorScheme.primary
                ),
                trailingIcon = {
                    // Small tick to confirm this individual edit
                    TextButton(
                        onClick = {
                            val newAmt = amountText.toIntOrNull() ?: split.amount
                            if (newAmt != split.amount) onEditConfirm(newAmt)
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        } else {
            Text(
                text = "₹${split.amount}",
                fontWeight = FontWeight.Bold,
                fontSize = (18 * s).sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
