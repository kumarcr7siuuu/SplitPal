package com.example.version1sp.ui.theme.payment

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.ui.theme.Dash.TransactionUser
import com.example.version1sp.ui.theme.NewGroup.member
import com.example.version1sp.ui.theme.LocalScale

@Preview
@Composable
fun paycontactdemo() {
    val dummyTransactions = listOf(
        member("kumar", "123"),
        member("kumar", "123"),
        member("kumar", "123"),
        member("kumar", "123")
    )
    PayContactScreen(contacts =dummyTransactions, onContactClick = {name, number -> {}}, onBackClick = {})
}

@Composable
fun PayContactScreen(
    contacts: List<member>,
    onBackClick: () -> Unit,
    onContactClick: (name: String, number: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredContacts = remember(contacts, searchQuery) {
        if (searchQuery.isBlank()) contacts
        else contacts.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }
    val s = LocalScale.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(painter = painterResource(id = R.drawable.backbutton), contentDescription = "Back", modifier = Modifier.align(Alignment.CenterStart).clickable { onBackClick() }, colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground))
            Text(text = "Pay Contact", fontSize = (24 * s).sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Search Bar
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search") },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                disabledContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Contact List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredContacts) { contact ->
                ContactItem(contact = contact, onClick = {
                    onContactClick(contact.name, contact.id) // id holds the phone number
                })
            }
        }
    }
}

@Composable
fun ContactItem(contact: member, onClick: () -> Unit) {
    val s = LocalScale.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.size((50 * s).dp).clip(CircleShape).background(androidx.compose.material3.MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(text = contact.name.take(2).uppercase(), color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = (16 * s).sp)
        }
        Spacer(modifier = Modifier.width((16 * s).dp))
        Text(text = contact.name, fontSize = (18 * s).sp, fontWeight = FontWeight.SemiBold, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
    }
}
