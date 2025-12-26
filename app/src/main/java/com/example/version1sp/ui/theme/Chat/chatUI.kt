
package com.example.version1sp.ui.theme.Chat

import com.example.version1sp.R

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

@Composable
fun ChatCardByClient(data: GroupActivityUiModel) {
    Box(
        Modifier
            .height(188.dp)
            .width(260.dp)
            .background(Color(0xFFD6E8FF), shape = RoundedCornerShape(40.dp))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Payment by You", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = data.date, fontSize = 16.sp, color = Color.Gray)
                }
//                Icon(Icons.Default.MoreVert, contentDescription = "more", tint = Color.Gray)
            }
            Spacer(modifier = Modifier.height(20.dp))

            // Dynamic Amount
            Text(text = data.amount, fontSize = 37.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(21.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                // Logic: In a real app, you might check if others have paid you back here
//                Icon(Icons.Default.CheckCircle, contentDescription = "status", tint = Color(0xFF4CAF50))
                Text(text = "Split Added", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ChatCardPaid(data: GroupActivityUiModel) {
    Box(
        Modifier
            .height(188.dp)
            .width(260.dp)
            .background(Color(0xFFEBEBEB), shape = RoundedCornerShape(40.dp))
    ) {
        Column(
            Modifier.fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    // Dynamic Name
                    Text(text = "Payment by ${data.name}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = data.date, fontSize = 16.sp, color = Color.Gray)
                }
                Image(
                    contentDescription = "more-button",
                    painter = painterResource(R.drawable.vectormore)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            Text(text = data.amount, fontSize = 37.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(21.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Image(
                    contentDescription = "paid",
                    painter = painterResource(R.drawable.paid)
                )
                Text(text = "Settled", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ChatCardUnpaid(data: GroupActivityUiModel, onPayClick: (String) -> Unit) {
    Box(
        Modifier
            .height(188.dp)
            .width(260.dp)
            .background(Color(0xFFEBEBEB), shape = RoundedCornerShape(40.dp))
    ) {
        Column(
            Modifier.fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Payment by ${data.name}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = data.date, fontSize = 16.sp, color = Color.Gray)
                }
                Image(
                    contentDescription = "more-button",
                    painter = painterResource(R.drawable.vectormore)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            Text(text = data.amount, fontSize = 37.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = { onPayClick(data.id) }, // Pass ID back to screen
                    modifier = Modifier.height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF313234))
                ) {
                    // Dynamic Owing Amount
                    Text(text = "Pay ${data.owingAmount ?: "$0"}", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun UdaipurTripScreen() {
    // 1. SIMULATE LOGGED IN USER ID
    val currentUserId = "user_123"

    // 2. SIMULATE API DATA (In real app, this comes from ViewModel)
    val apiResponseList = listOf(
        ActivityFromApi("tx1", 300.00, "13 Oct", "Yogesh", "user_999", isPaid = true),
        ActivityFromApi("tx2", 150.00, "14 Oct", "Yogesh", "user_999", isPaid = false, myShare = 70.0),
        ActivityFromApi("tx3", 500.00, "15 Oct", "Me", "user_123", isPaid = true), // This is ME
        ActivityFromApi("tx4", 200.00, "16 Oct", "Me", "user_123", isPaid = true), // This is ME
        ActivityFromApi("tx5", 1200.00, "17 Oct", "Amit", "user_888", isPaid = true)
    )

    // 3. MAP API DATA TO UI DATA
    val messages = apiResponseList.map { apiItem ->
        val type = when {
            apiItem.payerId == currentUserId -> MessageType.SENDER_ME
            !apiItem.isPaid -> MessageType.RECEIVER_UNPAID
            else -> MessageType.RECEIVER_PAID
        }

        GroupActivityUiModel(
            id = apiItem.id,
            type = type,
            amount = "$${apiItem.amount.toInt()}", // Format currency properly
            date = apiItem.date,
            name = if (type == MessageType.SENDER_ME) "You" else apiItem.payerName,
            owingAmount = apiItem.myShare?.let { "$${it.toInt()}" }
        )
    }

    Scaffold(
        topBar = { Row(

            modifier = Modifier

                .fillMaxWidth()

                .padding(top = 48.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),

            verticalAlignment = Alignment.CenterVertically

        ) {

            Image(

                painter = painterResource(R.drawable.backbutton),
contentDescription = "backb-button",
                modifier = Modifier.size(28.dp)

            )

            Spacer(modifier = Modifier.weight(1f))

            Text(

                text = "Udaipur Trip",

                fontSize = 22.sp,

                fontWeight = FontWeight.Bold,

                color = Color.Black

            )

            Spacer(modifier = Modifier.weight(1f))

        } },
        containerColor = Color.White
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {

            // 4. THE LIST
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 120.dp) // Enough space for bottom buttons
            ) {
                items(messages) { message ->

                    // Logic to align cards Left or Right
                    val align = if (message.type == MessageType.SENDER_ME) {
                        Alignment.CenterEnd
                    } else {
                        Alignment.CenterStart
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = align
                    ) {
                        when (message.type) {
                            MessageType.SENDER_ME -> ChatCardByClient(data = message)
                            MessageType.RECEIVER_PAID -> ChatCardPaid(data = message)
                            MessageType.RECEIVER_UNPAID -> ChatCardUnpaid(
                                data = message,
                                onPayClick = { txId ->
                                    // Handle payment logic here (e.g., open payment gateway)
                                    println("Pay clicked for transaction: $txId")
                                }
                            )
                        }
                    }
                }
            }

            // 5. BOTTOM BUTTONS (Keep your existing code)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.0f), Color.White)
                        )
                    )
                    .padding(end = 23.dp, bottom = 24.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(120.dp)
                        .padding(end = 23.dp, bottom = 10.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.0f), Color.White)
                            )
                        ),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        // Pay Dues Button
                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF313234)),
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier.height(56.dp)
                        ) {
                            Text(
                                text = "Pay dues",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // QR Scan Button
                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF313234)),
                            shape = CircleShape,
                            modifier = Modifier.size(56.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
@Preview
@Composable
fun chatdemo() {
    Box(
        Modifier.fillMaxSize(), contentAlignment = Alignment.Center
    ) {
        UdaipurTripScreen()

    }
}
