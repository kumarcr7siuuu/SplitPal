package com.example.version1sp.ui.theme.Chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.ui.theme.LocalScale
import com.example.version1sp.ui.theme.NewGroup.member

// ---------------------------------------------------------------------------
// UI state model
// ---------------------------------------------------------------------------
data class GroupDetailUiState(
    val groupName: String,
    val members: List<member>
)

// ---------------------------------------------------------------------------
// Full screen
// ---------------------------------------------------------------------------
@Composable
fun GroupDetailScreen(
    groupName: String = "",
    members: List<member> = emptyList(),
    isAdmin: Boolean = false,
    onBackClick: () -> Unit = {},
    onAnalyticsClick: () -> Unit = {},
    onAddMemberClick: () -> Unit = {},
    onLeaveGroupClick: () -> Unit = {},
    onKickMember: (member) -> Unit = {}
) {
    val s = LocalScale.current
    var isEditing by remember { mutableStateOf(false) }

    // Kick confirmation dialog state
    var memberToKick by remember { mutableStateOf<member?>(null) }

    // Kick confirmation dialog
    memberToKick?.let { target ->
        AlertDialog(
            onDismissRequest = { memberToKick = null },
            title = null,
            text = {
                Text(
                    text = "Kick ${target.name} from the group",
                    fontSize = (16 * s).sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onKickMember(target)
                    memberToKick = null
                }) {
                    Text(
                        text = "Kick",
                        color = Color(0xFFD32F2F),
                        fontWeight = FontWeight.Bold,
                        fontSize = (15 * s).sp
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { memberToKick = null }) {
                    Text(
                        text = "Cancel",
                        color = Color.Gray,
                        fontSize = (15 * s).sp
                    )
                }
            },
            containerColor = Color(0xFFF0F0F0),
            shape = RoundedCornerShape((20 * s).dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
    ) {
        // ── Header ────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = (48 * s).dp,
                    bottom = (12 * s).dp,
                    start = 16.dp,
                    end = 16.dp
                )
        ) {
            Image(
                painter = painterResource(R.drawable.backbutton),
                contentDescription = "back",
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size((28 * s).dp)
                    .clickable { onBackClick() },
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
            )
            Text(
                text = groupName,
                fontSize = (20 * s).sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                letterSpacing = (-0.04).sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )
            // Edit icon — only visible to admin
            if (isAdmin) {
                Icon(
                    imageVector = Icons.Outlined.DriveFileRenameOutline,
                    contentDescription = "Edit group",
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size((26 * s).dp)
                        .clickable { isEditing = !isEditing },
                    tint = if (isEditing) Color(0xFF1F80FF) else androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // ── Group avatar placeholder ──────────────────────────────────────
        Spacer(modifier = Modifier.height((16 * s).dp))
        Box(
            modifier = Modifier
                .padding(start = (24 * s).dp)
                .size((80 * s).dp)
                .clip(CircleShape)
                .background(Color(0xFFD9D9D9))
        )

        // ── Members section ───────────────────────────────────────────────
        Spacer(modifier = Modifier.height((24 * s).dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = (24 * s).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Member",
                fontSize = (24 * s).sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
            )
            // Show edit pencil only for admin
            if (isAdmin) {
                Icon(
                    imageVector = Icons.Outlined.DriveFileRenameOutline,
                    contentDescription = "Edit members",
                    modifier = Modifier
                        .size((22 * s).dp)
                        .clickable { isEditing = !isEditing },
                    tint = if (isEditing) Color(0xFF1F80FF) else androidx.compose.material3.MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Spacer(modifier = Modifier.height((12 * s).dp))

        // Member avatars row inside rounded box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(298.dp)
                .padding(horizontal = (12 * s).dp)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape((20 * s).dp))
                .padding(horizontal = (20 * s).dp, vertical = (20 * s).dp)
        ) {
            if (members.isEmpty()) {
                // Show while members are loading from API
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    members.take(4).forEach { m ->
                        androidx.compose.runtime.key(m.id) {
                            MemberAvatarItem(
                                member = m,
                                isEditing = isEditing && isAdmin,
                                onRemove = { memberToKick = it }   // open dialog
                            )
                        }
                    }
                }
            }
        }

        // ── Action buttons ────────────────────────────────────────────────
        Spacer(modifier = Modifier.height((16 * s).dp))

        GroupActionButton(
            icon = Icons.AutoMirrored.Outlined.TrendingUp,
            label = "Analytics",
            tint = Color(0xFF313234),
            onClick = onAnalyticsClick
        )

        Spacer(modifier = Modifier.height((10 * s).dp))

        GroupActionButton(
            icon = Icons.Outlined.AddCircle,
            label = "Add member",
            tint = Color(0xFF313234),
            onClick = onAddMemberClick
        )

        Spacer(modifier = Modifier.height((10 * s).dp))

        GroupActionButton(
            icon = Icons.AutoMirrored.Outlined.Logout,
            label = "Leave the group",
            tint = Color(0xFFD32F2F),
            labelColor = Color(0xFFD32F2F),
            onClick = onLeaveGroupClick
        )
    }
}

// ---------------------------------------------------------------------------
// Reusable sub-composables
// ---------------------------------------------------------------------------

@Composable
private fun MemberAvatarItem(
    member: member,
    isEditing: Boolean = false,
    onRemove: (member) -> Unit = {}
) {
    val s = LocalScale.current
    Box(
        modifier = Modifier.wrapContentSize(),
        contentAlignment = Alignment.TopEnd
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((6 * s).dp)
        ) {
            Box(
                modifier = Modifier
                    .size((66 * s).dp)
                    .clip(CircleShape)
                    .background(Color(0xFF313234)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.name.split(" ")
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .take(2)
                        .joinToString(""),
                    fontSize = (16 * s).sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Text(
                text = member.name,
                fontSize = (13 * s).sp,
                color = Color.Black,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                modifier = Modifier.width((66 * s).dp)
            )
        }
        // Red × remove badge — shown only when admin is in edit mode
        if (isEditing) {
            Box(
                modifier = Modifier
                    .size((20 * s).dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD32F2F))
                    .clickable { onRemove(member) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "×",
                    fontSize = (14 * s).sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    lineHeight = (14 * s).sp
                )
            }
        }
    }
}

@Composable
private fun GroupActionButton(
    icon: ImageVector,
    label: String,
    tint: Color = Color(0xFF313234),
    labelColor: Color = Color.Black,
    onClick: () -> Unit
) {
    val s = LocalScale.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = (16 * s).dp)
            .background(Color(0xFFF3F3F3), RoundedCornerShape((16 * s).dp))
            .clickable { onClick() }
            .padding(horizontal = (20 * s).dp, vertical = (18 * s).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((16 * s).dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size((22 * s).dp))
        Text(text = label, fontSize = (16 * s).sp, fontWeight = FontWeight.Medium, color = labelColor)
    }
}

// ---------------------------------------------------------------------------
// Preview
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GroupDetailScreenPreview() {
    GroupDetailScreen(groupName = "Preview Group", members = emptyList())
}
