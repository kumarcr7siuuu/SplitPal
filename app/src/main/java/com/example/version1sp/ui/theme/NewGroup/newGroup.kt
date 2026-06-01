package com.example.version1sp.ui.theme.NewGroup

import com.example.version1sp.R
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.version1sp.ui.theme.landing.StartButton
import com.example.version1sp.ui.theme.LocalScale


@Composable
fun Header(onBackClick: () -> Unit = {}) {
    val s = LocalScale.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
    ) {
        Image(
            contentDescription = "back-button",
            painter = painterResource(R.drawable.backbutton),
            modifier = Modifier.align(Alignment.CenterStart).clickable { onBackClick() },
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
        )
        Text(
            text = "New Group",
            fontSize = (27 * s).sp,
            fontWeight = FontWeight.SemiBold,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

data class member(val name: String, val id: String)

@Composable
fun MemberCard(body: member, onRemove: (member) -> Unit) {
    val s = LocalScale.current
    Box(
        Modifier.height((60 * s).dp).width((60 * s).dp),
        contentAlignment = Alignment.TopEnd
    ) {
        Box(
            modifier = Modifier.size((60 * s).dp).clip(CircleShape).background(Color(0xFF1F80FF)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = body.name.take(2), fontSize = (16 * s).sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Image(contentDescription = "back-button", painter = painterResource(R.drawable.cross), modifier = Modifier.clickable { onRemove(body) }.size((20 * s).dp))
    }
}

@Composable
fun MemberHolder(members: MutableList<member>) {
    val scrollState = rememberScrollState()
    val s = LocalScale.current
    Row(
        Modifier
            .fillMaxWidth()
            .height((92 * s).dp)
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape((18 * s).dp))
            .horizontalScroll(scrollState)
            .padding(horizontal = (19 * s).dp),
        horizontalArrangement = Arrangement.spacedBy((18 * s).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        members.forEach { card ->
            MemberCard(body = card, onRemove = { memberToRemove -> members.remove(memberToRemove) })
        }
    }
}


    @Composable
    fun MemberlistItems(body: member, isChecked: Boolean, onClick: (member) -> Unit) {
        val s = LocalScale.current
        Row(
            Modifier.fillMaxWidth().height((60 * s).dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((12 * s).dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size((60 * s).dp)
                        .clip(CircleShape)
                        .then(if (isChecked) Modifier.background(Color(0xFF1F80FF)) else Modifier.background(androidx.compose.material3.MaterialTheme.colorScheme.primary)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = body.name.take(2).uppercase(), fontSize = (19 * s).sp, fontWeight = FontWeight.Bold, color = if (isChecked) Color.White else androidx.compose.material3.MaterialTheme.colorScheme.onPrimary)
                }
                Column {
                    Text(text = body.name, fontSize = (18 * s).sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                    Text(text = body.id, fontSize = (14 * s).sp, fontWeight = FontWeight.Normal, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconToggleButton(checked = isChecked, onCheckedChange = { onClick(body) }) {
                if (isChecked) {
                    Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = "Checked", tint = Color.Blue)
                } else {
                    Icon(imageVector = Icons.Outlined.RadioButtonUnchecked, contentDescription = "Unchecked", tint = Color.Gray)
                }
            }
        }
    }

    @Composable
    fun MemberListItemHolder(
        memberList: List<member>,
        selectedMembers: MutableList<member>
    ) {
        val scrollState = rememberScrollState()
        val myList: MutableList<member> = remember {
            mutableStateListOf<member>()
        }
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            memberList.forEach { card ->

                val isChecked = selectedMembers.contains(card)

                MemberlistItems(
                    body = card,
                    isChecked = isChecked,
                    onClick = {
                        if (isChecked) {
                            selectedMembers.remove(card)
                        } else {
                            selectedMembers.add(card)
                        }
                    }
                )
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun demo() {
        val myList = remember {
            mutableStateListOf<member>()
        }

        val demomember = listOf(
            member("kumar", "123"),
            member("Ronaldo", "124"),
            member("Messi", "125"),
            member("Mbappe", "126"),
            member("Behllingham", "127"),
            member("Vini", "128"),
            member("Courtua", "129"),
            member("Arda", "129"),
            member("Thuamani", "129"),
            member("Camavinga", "129"),
            member("Trent ", "129")
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(26.dp)
        ) {
            Header(onBackClick = {})
            Spacer(modifier = Modifier.height(99.dp))

            MemberHolder(myList)

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                MemberListItemHolder(demomember, myList)
            }

            Spacer(modifier = Modifier.height(16.dp))

            StartButton(text = "Continue", onClick = {})
        }
    }

/**
 * Main screen for selecting group members.
 * Called from MainActivity when user taps + on the dashboard.
 */
@Composable
fun NewGroupScreen(
    selectedMembers: MutableList<member>,
    availableMembers: List<member>,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit
) {

    Column(
        Modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
            .padding(26.dp)
    ) {
        Spacer(modifier = Modifier.height(22.dp))
        
        Header(onBackClick = onBackClick)
        
        Spacer(modifier = Modifier.height(40.dp))

        MemberHolder(selectedMembers)

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            MemberListItemHolder(availableMembers, selectedMembers)
        }

        Spacer(modifier = Modifier.height(16.dp))

        StartButton(
            text = "Continue",
            onClick = {
                if (selectedMembers.isNotEmpty()) {
                    onContinueClick()
                }
            }
        )
    }
}

/**
 * Wrapper composable that handles READ_CONTACTS permission and fetches real contacts.
 * Use this instead of NewGroupScreen when you want to load device contacts.
 */
@Composable
fun NewGroupScreenWithContacts(
    onBackClick: () -> Unit,
    onContinueClick: (selectedMembers: List<member>) -> Unit
) {
    val context = LocalContext.current
    val selectedMembers = remember { mutableStateListOf<member>() }
    var availableMembers by remember { mutableStateOf<List<member>>(emptyList()) }
    var isLoadingContacts by remember { mutableStateOf(true) }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
            // contacts will be fetched in the LaunchedEffect below
        } else {
            isLoadingContacts = false
        }
    }

    // Fetch contacts on IO thread when permission is available
    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            isLoadingContacts = true
            availableMembers = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                ContactHelper.getContacts(context)
            }
            isLoadingContacts = false
        } else {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    // Show loader while contacts are being fetched
    if (isLoadingContacts) {
        Column(
            modifier = androidx.compose.ui.Modifier
                .fillMaxSize()
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            androidx.compose.material3.CircularProgressIndicator(
                color = androidx.compose.material3.MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
            Text(
                text = "Loading contacts…",
                fontSize = 16.sp,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    } else {
        NewGroupScreen(
            selectedMembers = selectedMembers,
            availableMembers = availableMembers,
            onBackClick = onBackClick,
            onContinueClick = {
                onContinueClick(selectedMembers.toList())
            }
        )
    }
}

