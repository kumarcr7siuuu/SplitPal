package com.example.version1sp.ui.theme.payment

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.data.GroupMemberInfo
import com.example.version1sp.data.LoginResponse
import com.example.version1sp.data.SplitModel
import com.example.version1sp.data.TokenManager
import com.example.version1sp.ui.theme.LocalScale
import com.example.version1sp.ui.theme.landing.StartButton
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.platform.LocalDensity

@Composable
fun SplitConfigScreen(
    paymentAmount: Int,
    paymentName: String,
    paymentNumber: String,
    groupMembers: List<GroupMemberInfo>,
    currentUser: LoginResponse?,
    isLoading: Boolean,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onConfirm: (List<SplitModel>) -> Unit,
    onSkip: () -> Unit
) {
    val s = LocalScale.current
    val focusManager = LocalFocusManager.current
    val isKeyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    // Equal or Custom mode
    var isEqualSplit by remember { mutableStateOf(true) }

    // Selection state per member (all selected by default)
    val selectedMembers = remember { mutableStateListOf<Boolean>() }
    LaunchedEffect(groupMembers) {
        selectedMembers.clear()
        groupMembers.forEach { _ -> selectedMembers.add(true) }
    }

    // Custom input state per member (string for text field)
    val customInputs = remember { mutableStateListOf<String>() }

    // Track which field the user has manually edited (locked)
    val lockedFields = remember { mutableStateListOf<Boolean>() }

    // Initialize / reset custom inputs when members or selection changes
    val selectedCount = selectedMembers.count { it }

    LaunchedEffect(groupMembers) {
        customInputs.clear()
        lockedFields.clear()
        groupMembers.forEach { _ ->
            customInputs.add("")
            lockedFields.add(false)
        }
    }

    // Compute equal share for selected members
    val equalShare = if (selectedCount > 0) paymentAmount / selectedCount else 0
    val equalRemainder = if (selectedCount > 0) paymentAmount % selectedCount else 0

    // Compute display amounts for each member
    val displayAmounts = remember(paymentAmount, selectedMembers.toList(), isEqualSplit, customInputs.toList(), lockedFields.toList()) {
        val amounts = MutableList(groupMembers.size) { 0 }
        val selCount = selectedMembers.count { it }

        if (selCount == 0) return@remember amounts

        if (isEqualSplit) {
            val base = paymentAmount / selCount
            val rem = paymentAmount % selCount
            var remCounter = 0
            for (i in groupMembers.indices) {
                if (selectedMembers.getOrElse(i) { false }) {
                    amounts[i] = base + if (remCounter < rem) 1 else 0
                    remCounter++
                }
            }
        } else {
            // Custom mode: locked fields keep their user value, rest share the remainder
            var lockedTotal = 0
            var lockedCount = 0
            for (i in groupMembers.indices) {
                if (selectedMembers.getOrElse(i) { false } && lockedFields.getOrElse(i) { false }) {
                    val v = customInputs.getOrElse(i) { "" }.toIntOrNull() ?: 0
                    lockedTotal += v
                    lockedCount++
                }
            }

            val remaining = (paymentAmount - lockedTotal).coerceAtLeast(0)
            val unlockedSelected = selCount - lockedCount
            val unlockedBase = if (unlockedSelected > 0) remaining / unlockedSelected else 0
            val unlockedRem = if (unlockedSelected > 0) remaining % unlockedSelected else 0
            var remCounter = 0

            for (i in groupMembers.indices) {
                if (!selectedMembers.getOrElse(i) { false }) {
                    amounts[i] = 0
                } else if (lockedFields.getOrElse(i) { false }) {
                    amounts[i] = customInputs.getOrElse(i) { "" }.toIntOrNull() ?: 0
                } else {
                    amounts[i] = unlockedBase + if (remCounter < unlockedRem) 1 else 0
                    remCounter++
                }
            }
        }
        amounts
    }

    // Sync custom inputs when switching to custom mode or when selection changes
    LaunchedEffect(isEqualSplit, selectedMembers.toList()) {
        if (!isEqualSplit) {
            // Reset locks and fill with equal values when switching to custom
            for (i in groupMembers.indices) {
                if (!lockedFields.getOrElse(i) { false }) {
                    val amt = displayAmounts.getOrElse(i) { 0 }
                    if (i < customInputs.size) customInputs[i] = if (amt > 0) amt.toString() else ""
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
    ) {
        val isDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
        Image(
            painter = painterResource(if (isDarkTheme) R.drawable.darkthemevector else R.drawable.dasvec),
            contentDescription = "bg",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp)
                .padding(top = statusBarTop + 8.dp, bottom = 4.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // ── Back button ───────────────────────────────────────────
            Image(
                contentDescription = "back-button",
                painter = painterResource(R.drawable.backbutton),
                modifier = Modifier.clickable { onBackClick() },
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
            )

            Spacer(modifier = Modifier.height((16 * s).dp))

            // ── Paying to header ──────────────────────────────────────
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy((10 * s).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size((56 * s).dp)
                            .clip(CircleShape)
                            .background(Color(0xFF313234)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = paymentName.take(2).uppercase(),
                            fontSize = (18 * s).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Column {
                        Text("Paying to", fontSize = (14 * s).sp, color = Color.Gray)
                        Text(
                            paymentName,
                            fontSize = (16 * s).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Image(contentDescription = "copy", painter = painterResource(R.drawable.copy))
            }

            Spacer(modifier = Modifier.height((32 * s).dp))

            // ── Amount display ────────────────────────────────────────
            Text(
                text = "₹${"%,d".format(paymentAmount)}",
                fontSize = (80 * s).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height((24 * s).dp))

            // ── Split mode toggle icons ───────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size((28 * s).dp)
                        .clickable {
                            isEqualSplit = true
                            // Reset all locks
                            for (i in lockedFields.indices) lockedFields[i] = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "=",
                        fontSize = (36 * s).sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isEqualSplit) MaterialTheme.colorScheme.onBackground else Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.offset(y = (-4).dp) // Optical alignment to match the icon's visual center
                    )
                }
                Spacer(modifier = Modifier.width((30 * s).dp))
                Icon(
                    imageVector = Icons.Outlined.DriveFileRenameOutline,
                    contentDescription = "Custom Split",
                    tint = if (!isEqualSplit) MaterialTheme.colorScheme.onBackground else Color.Gray,
                    modifier = Modifier
                        .size((28 * s).dp)
                        .clickable {
                            if (isEqualSplit) {
                                // Switching to custom: initialize inputs with equal values
                                for (i in groupMembers.indices) {
                                    lockedFields[i] = false
                                    customInputs[i] = displayAmounts.getOrElse(i) { 0 }.let {
                                        if (it > 0) it.toString() else ""
                                    }
                                }
                            }
                            isEqualSplit = false
                        }
                )
            }

            Spacer(modifier = Modifier.height((32 * s).dp))

            // ── Member list ───────────────────────────────────────────
            Column {
                groupMembers.forEachIndexed { index, member ->
                    val isSelected = selectedMembers.getOrElse(index) { true }
                    val amount = displayAmounts.getOrElse(index) { 0 }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = (10 * s).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Blue dot (selection toggle)
                        Box(
                            modifier = Modifier
                                .size((12 * s).dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color(0xFF2196F3) else Color.Gray.copy(alpha = 0.3f))
                                .clickable {
                                    if (index < selectedMembers.size) {
                                        selectedMembers[index] = !selectedMembers[index]
                                        // If deselected, unlock and clear
                                        if (!selectedMembers[index]) {
                                            if (index < lockedFields.size) lockedFields[index] = false
                                            if (index < customInputs.size) customInputs[index] = ""
                                        } else {
                                            // Re-selected: will get auto-calculated
                                            if (index < lockedFields.size) lockedFields[index] = false
                                        }
                                    }
                                }
                        )

                        Spacer(modifier = Modifier.width((12 * s).dp))

                        // Avatar
                        Box(
                            modifier = Modifier
                                .size((44 * s).dp)
                                .clip(CircleShape)
                                .background(Color(0xFF313234)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (member.userName ?: "?").take(2).uppercase(),
                                fontSize = (14 * s).sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width((12 * s).dp))

                        // Name
                        Text(
                            text = member.userName ?: "Unknown",
                            fontSize = (16 * s).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        // Amount (text or input)
                        if (isEqualSplit) {
                            Text(
                                text = if (isSelected) "%,d".format(amount) else "—",
                                fontSize = (18 * s).sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Gray
                            )
                        } else {
                            if (isSelected) {
                                // Editable text field
                                var isFocused by remember { mutableStateOf(false) }
                                val fieldValue = if (isFocused) {
                                    customInputs.getOrElse(index) { "" }
                                } else {
                                    val computed = displayAmounts.getOrElse(index) { 0 }
                                    if (computed > 0) "%,d".format(computed) else ""
                                }

                                BasicTextField(
                                    value = if (isFocused) customInputs.getOrElse(index) { "" } else fieldValue,
                                    onValueChange = { newVal ->
                                        val digitsOnly = newVal.filter { it.isDigit() }
                                        val parsed = digitsOnly.toIntOrNull() ?: 0
                                        // Don't allow custom amount to exceed total
                                        if (parsed <= paymentAmount) {
                                            if (index < customInputs.size) customInputs[index] = digitsOnly
                                        }
                                    },
                                    textStyle = TextStyle(
                                        fontSize = (18 * s).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.Center
                                    ),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                    modifier = Modifier
                                        .width((90 * s).dp)
                                        .border(
                                            1.dp,
                                            if (isFocused) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                        .onFocusChanged { focusState ->
                                            if (focusState.isFocused && !isFocused) {
                                                // Entering focus: clear field for fresh input
                                                isFocused = true
                                                if (index < customInputs.size) customInputs[index] = ""
                                            } else if (!focusState.isFocused && isFocused) {
                                                // Leaving focus: lock the value
                                                isFocused = false
                                                val enteredVal = customInputs.getOrElse(index) { "" }.toIntOrNull()
                                                if (enteredVal != null && enteredVal > 0) {
                                                    if (index < lockedFields.size) lockedFields[index] = true
                                                    if (index < customInputs.size) customInputs[index] = enteredVal.toString()
                                                } else {
                                                    // No valid input — unlock so it gets auto-calculated
                                                    if (index < lockedFields.size) lockedFields[index] = false
                                                    if (index < customInputs.size) customInputs[index] = ""
                                                }
                                            }
                                        }
                                )
                            } else {
                                Text(
                                    text = "—",
                                    fontSize = (18 * s).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            } // End of inner Member list Column
        } // End of scrollable main content Column

        // Error
        if (errorMessage != null) {
                Text(errorMessage, color = Color.Red, fontSize = 14.sp, modifier = Modifier.padding(bottom = 4.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Continue button ───────────────────────────────────────
            StartButton(
                text = if (isKeyboardVisible) "Done Editing" else "Continue",
                onClick = {
                    if (isKeyboardVisible) {
                        focusManager.clearFocus()
                    } else {
                        // Build SplitModel list from display amounts
                        val splits = groupMembers.mapIndexed { i, member ->
                            SplitModel(
                                splitAmount = if (selectedMembers.getOrElse(i) { false }) displayAmounts.getOrElse(i) { 0 } else 0,
                                payedBy = TokenManager.getPhoneNumber() ?: "Unknown",
                                owedBy = member.id ?: member.phoneNumber ?: member.userName ?: "Unknown",
                                status = (member.phoneNumber == TokenManager.getPhoneNumber())
                            )
                        }.filter { it.splitAmount > 0 }
                        onConfirm(splits)
                    }
                }
            )
        }

        // Loading overlay
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }
}
