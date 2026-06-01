
package com.example.version1sp.ui.theme.Chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.MainViewModel
import com.example.version1sp.data.TokenManager

@Composable
fun PayTransactionScreen(
    viewModel: MainViewModel,
    transactionId: String,
    onBackClick: () -> Unit,
    onPayClick: (Int) -> Unit
) {
    val details = viewModel.transactionDetails
    val isLoading = viewModel.isLoading
    
    // Find current user's split to show owed amount
    val myPhoneNumber = TokenManager.getPhoneNumber()
    
    // Find split that belongs to current user by matching phone number
    // Backend now returns phoneNumber in SplitDetail
    val mySplit = details?.splits?.find { 
        // Match by phone number if available (most robust)
        it.phoneNumber == myPhoneNumber || 
        // Fallback: match by name if phone not available (less robust)
        (it.userName == viewModel.currentUser?.userName)
    } 
    
    // Current workaround: Find any split that matches current user's name/phone if available
    // OR just use a placeholder logic: "Your Share" based on split math.

    // Only fetch if the ViewModel doesn't already have data for this transaction
    LaunchedEffect(transactionId) {
        if (transactionId.isNotBlank() && details?.id != transactionId) {
            viewModel.fetchTransactionDetails(transactionId)
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.backbutton),
                    contentDescription = "back",
                    modifier = Modifier.align(Alignment.CenterStart).size(28.dp).clickable { onBackClick() },
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
                )
                Text(
                    text = details?.groupName ?: "Payment",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                    letterSpacing = (-0.04).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (details != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(20.dp))

                    // Initials of Payer
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF333333)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = details.payedBy.name.take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = (-0.04).sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = details.payedBy.name, 
                        fontSize = 18.sp, 
                        color = Color.Gray,
                        letterSpacing = (-0.04).sp
                    )
                    Text(
                        text = details.payedBy.upiId ?: "No UPI ID",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color(0xFF333333),
                        letterSpacing = (-0.04).sp
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    // Owed Amount (Big Display)
                    // Since we can't reliably filter "My Split" without ID, 
                    // we'll display the default view or 1st split for now. 
                    // TO-DO: Fix User ID persistence to filter correctly.
                    
                    val owedAmount = mySplit?.amount ?: (details.amount / details.splits.size) // Fallback logic
                    
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(fontSize = 58.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.04).sp)) {
                                append("₹$owedAmount")
                            }
                            withStyle(style = SpanStyle(fontSize = 32.sp, color = Color.Gray, fontWeight = FontWeight.Bold, letterSpacing = (-0.04).sp)) {
                                append("/${details.amount}")
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    // Description Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(Color(0xFFEEEEEE), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = details.description ?: "No description",
                            color = Color.Gray,
                            fontSize = 16.sp,
                            letterSpacing = (-0.04).sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Screenshot placeholder (Blur effect)
                    // In real app this would be an actual image
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF8B4513), Color(0xFFD2B48C), Color(0xFF8B4513))
                                )
                            )
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Pay Button
                    Button(
                        onClick = { 
                            // Set state in ViewModel for use in PaymentScreen/MainActivity
                            viewModel.selectedTransactionId = transactionId
                            viewModel.selectedSplitId = mySplit?.splitId
                            
                            onPayClick(owedAmount.toInt())
                        },
                        modifier = Modifier
                            .padding(bottom = 32.dp)
                            .height(56.dp)
                            .width(200.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Text(
                            text = "Pay ₹$owedAmount",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = (-0.04).sp
                        )
                    }
                }
            } else if (viewModel.error != null) {
                Text(
                    text = viewModel.error ?: "Unknown error",
                    color = Color.Red,
                    modifier = Modifier.align(Alignment.Center),
                    letterSpacing = (-0.04).sp
                )
            }
        }
    }
}
