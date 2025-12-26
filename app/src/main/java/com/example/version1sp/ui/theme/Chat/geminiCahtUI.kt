//package com.example.version1sp.ui.theme.Chat
//
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Brush
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//
//// 1. Define a simple model to handle the list logic
//enum class MessageType {
//    SENDER_ME,      // Blue card (Right)
//    RECEIVER_PAID,  // Grey card (Left)
//    RECEIVER_UNPAID // Grey card with Button (Left)
//}
//
//data class ChatMessageModel(
//    val id: Int,
//    val type: MessageType
//)
//
//@Composable
//fun UdaipurTripScreen() {
//    // Dummy Data to replicate your screenshot
//    val messages = listOf(
//        ChatMessageModel(1, MessageType.RECEIVER_PAID),
//        ChatMessageModel(2, MessageType.RECEIVER_UNPAID),
//        ChatMessageModel(3, MessageType.SENDER_ME),
//        ChatMessageModel(4, MessageType.SENDER_ME),
//        // Add spacing at bottom so last message isn't hidden by buttons
//        ChatMessageModel(5, MessageType.RECEIVER_PAID)
//    )
//
//    Scaffold(
//        topBar = {
//            // Simple Top Bar matching image
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(top = 48.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Icon(
//                    imageVector = Icons.Default.ArrowBack,
//                    contentDescription = "Back",
//                    tint = Color(0xFF007AFF), // Blue tint
//                    modifier = Modifier.size(28.dp)
//                )
//                Spacer(modifier = Modifier.weight(1f))
//                Text(
//                    text = "Udaipur Trip",
//                    fontSize = 22.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.Black
//                )
//                Spacer(modifier = Modifier.weight(1f))
//            }
//        },
//        containerColor = Color.White // White background
//    ) { paddingValues ->
//
//        Box(modifier = Modifier.fillMaxSize()) {
//
//            // 2. The Chat List
//            LazyColumn(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(paddingValues)
//                    .padding(horizontal = 16.dp),
//                verticalArrangement = Arrangement.spacedBy(16.dp), // Space between bubbles
//                contentPadding = PaddingValues(bottom = 100.dp) // Space for bottom buttons
//            ) {
//                items(messages) { message ->
//                    // Alignment Logic
//                    val align = if (message.type == MessageType.SENDER_ME) {
//                        Alignment.CenterEnd
//                    } else {
//                        Alignment.CenterStart
//                    }
//
//                    Box(
//                        modifier = Modifier.fillMaxWidth(),
//                        contentAlignment = align
//                    ) {
//                        when (message.type) {
//                            MessageType.SENDER_ME -> ChatCardByClient()
//                            MessageType.RECEIVER_PAID -> ChatCard()
//                            MessageType.RECEIVER_UNPAID -> ChatCardUnpaid()
//                        }
//                    }
//                }
//            }
//
//            // 3. Floating Bottom Buttons (Pay Dues & Scan)
//            // Added a white gradient at the bottom for the "fade" effect
//            Box(
//                modifier = Modifier
//                    .align(Alignment.BottomCenter)
//                    .fillMaxWidth()
//                    .height(120.dp)
//                    .padding(end = 23.dp, bottom = 10.dp)
//                    .background(
//                        Brush.verticalGradient(
//                            colors = listOf(Color.White.copy(alpha = 0.0f), Color.White)
//                        )
//                    ),
//                contentAlignment = Alignment.BottomEnd
//            ) {
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(12.dp),
//                    verticalAlignment = Alignment.CenterVertically,
//                    modifier = Modifier.padding(bottom = 24.dp)
//                ) {
//                    // Pay Dues Button
//                    Button(
//                        onClick = { },
//                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF313234)),
//                        shape = RoundedCornerShape(28.dp),
//                        modifier = Modifier.height(56.dp)
//                    ) {
//                        Text(
//                            text = "Pay dues",
//                            fontSize = 18.sp,
//                            fontWeight = FontWeight.SemiBold,
//                            modifier = Modifier.padding(horizontal = 16.dp)
//                        )
//                    }
//
//                    // QR Scan Button
//                    Button(
//                        onClick = { },
//                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF313234)),
//                        shape = CircleShape,
//                        modifier = Modifier.size(56.dp),
//                        contentPadding = PaddingValues(0.dp)
//                    ) {
//                        Icon(
//                            imageVector = Icons.Default.QrCodeScanner,
//                            contentDescription = "Scan",
//                            tint = Color.White
//                        )
//                    }
//                }
//            }
//        }
//    }
//}
//
//// --- YOUR COMPONENTS (Slightly modified to use standard Icons for preview) ---
//
//@Composable
//fun ChatCardByClient() {
//    Box(
//        Modifier
//            .height(188.dp)
//            .width(260.dp)
//            .background(Color(0xFFD6E8FF), shape = RoundedCornerShape(40.dp))
//    ) {
//        Column(
//            Modifier
//                .fillMaxSize()
//                .padding(start = 26.dp, end = 26.dp, top = 16.dp, bottom = 24.dp),
//        ) {
//            Row(
//                Modifier
//                    .height(46.dp)
//                    .width(194.dp),
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Column {
//                    Text(
//                        text = "Payment by You",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black
//                    )
//                    Text(
//                        text = "13 Oct",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.Medium,
//                        color = Color.Gray
//                    )
//                }
//                // Replaced generic painter with Icon for demo
//                Icon(Icons.Default.MoreVert, contentDescription = "more", tint = Color.Gray)
//            }
//            Spacer(modifier = Modifier.height(20.dp))
//
//            Text(
//                text = "$300",
//                fontSize = 37.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black
//            )
//            Spacer(modifier = Modifier.height(21.dp))
//
//            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
//                // Replaced generic painter with Icon for demo
//                Icon(Icons.Default.HighlightOff, contentDescription = "unpaid", tint = Color.Red)
//                Text(
//                    text = "Unpaid",
//                    fontSize = 16.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.Black
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun ChatCard() {
//    Box(
//        Modifier
//            .height(188.dp)
//            .width(260.dp)
//            .background(Color(0xFFEBEBEB), shape = RoundedCornerShape(40.dp))
//    ) {
//        Column(
//            Modifier
//                .fillMaxSize()
//                .padding(start = 26.dp, end = 26.dp, top = 16.dp, bottom = 24.dp),
//        ) {
//            Row(
//                Modifier
//                    .height(46.dp)
//                    .width(194.dp),
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Column {
//                    Text(
//                        text = "Payment by Yogesh",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black
//                    )
//                    Text(
//                        text = "13 Oct",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.Medium,
//                        color = Color.Gray
//                    )
//                }
//                Icon(Icons.Default.MoreVert, contentDescription = "more", tint = Color.Gray)
//            }
//            Spacer(modifier = Modifier.height(20.dp))
//
//            Text(
//                text = "$300",
//                fontSize = 37.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black
//            )
//            Spacer(modifier = Modifier.height(21.dp))
//
//            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
//                Icon(Icons.Default.CheckCircle, contentDescription = "paid", tint = Color(0xFF4CAF50))
//                Text(
//                    text = "Paid . 16 Oct",
//                    fontSize = 16.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.Black
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun ChatCardUnpaid() {
//    Box(
//        Modifier
//            .height(188.dp)
//            .width(260.dp)
//            .background(Color(0xFFEBEBEB), shape = RoundedCornerShape(40.dp))
//    ) {
//        Column(
//            Modifier
//                .fillMaxSize()
//                .padding(start = 26.dp, end = 26.dp, top = 16.dp, bottom = 24.dp),
//        ) {
//            Row(
//                Modifier
//                    .height(46.dp)
//                    .width(194.dp),
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Column {
//                    Text(
//                        text = "Payment by Yogesh",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black
//                    )
//                    Text(
//                        text = "13 Oct",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.Medium,
//                        color = Color.Gray
//                    )
//                }
//                Icon(Icons.Default.MoreVert, contentDescription = "more", tint = Color.Gray)
//            }
//            Spacer(modifier = Modifier.height(20.dp))
//
//            Text(
//                text = "$300",
//                fontSize = 37.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black
//            )
//            // Spacer removed to allow row to align properly
//            Spacer(modifier = Modifier.height(10.dp))
//
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.End
//            ) {
//                Button(
//                    onClick = {},
//                    modifier = Modifier.height(40.dp),
//                    shape = RoundedCornerShape(28.dp),
//                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = Color(0xFF313234)
//                    ),
//                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp)
//                ) {
//                    Text(
//                        text = "Pay $70",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.White,
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun PreviewChat() {
//    UdaipurTripScreen()
//}