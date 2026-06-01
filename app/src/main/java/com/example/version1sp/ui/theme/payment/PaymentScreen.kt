package com.example.version1sp.ui.theme.payment


import com.example.version1sp.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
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
import com.example.version1sp.ui.theme.Dash.TransactionUser
import com.example.version1sp.ui.theme.NewGroup.member
import com.example.version1sp.ui.theme.landing.StartButton
import com.example.version1sp.ui.theme.LocalScale
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import kotlin.collections.forEach
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation


@Composable
fun Header(name: String, number: String, onBackClick: () -> Unit) {
    val s = LocalScale.current
    Column {
        Box(
            modifier = Modifier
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
                text = "Add amount",
                fontSize = (27 * s).sp,
                fontWeight = FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Spacer(modifier = Modifier.height((27 * s).dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((10 * s).dp),
                verticalAlignment = Alignment.CenterVertically)
            {
                Box(
                    modifier = Modifier
                        .size((67 * s).dp)
                        .clip(CircleShape)
                        .background(Color(0xFF313234)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.take(2).uppercase(),
                        fontSize = (20 * s).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Column {
                    Text(text = "Paying to", fontSize = (16 * s).sp, fontWeight = FontWeight.Medium, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = name, fontSize = (18 * s).sp, fontWeight = FontWeight.SemiBold, color = Color.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = number, fontSize = (14 * s).sp, fontWeight = FontWeight.Normal, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Image(contentDescription = "copy", painter = painterResource(R.drawable.copy))
        }
    }
}



@Composable
fun RoundedBasicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalScale.current
    val textColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                fontSize = (80 * s).sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center
            ),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = { text ->
                val prefix = "₹ "
                val coloredPrefix = AnnotatedString(
                    text = prefix,
                    spanStyle = SpanStyle(color = if (text.text.isEmpty()) Color.Gray.copy(alpha = 0.4f) else Color.Gray)
                )
                val bodyText = if (text.text.isEmpty()) "0" else text.text
                val coloredBody = AnnotatedString(
                    text = bodyText,
                    spanStyle = SpanStyle(color = textColor)
                )
                
                val transformedText = coloredPrefix + coloredBody
                
                val offsetMapping = object : OffsetMapping {
                    override fun originalToTransformed(offset: Int): Int {
                        if (text.text.isEmpty()) return prefix.length // Cursor gracefully stays at 0
                        return offset + prefix.length
                    }
                    override fun transformedToOriginal(offset: Int): Int {
                        if (text.text.isEmpty()) return 0
                        if (offset <= prefix.length) return 0
                        return offset - prefix.length
                    }
                }
                TransformedText(transformedText, offsetMapping)
            }
        )
    }
}

@Composable
fun SplitToSection(
    transactions: List<TransactionUser>,
    selectedGroupId: String? = null,
    onGroupSelect: (String) -> Unit = {}
) {
    val s = LocalScale.current
    Column(Modifier.padding(5.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Split to", fontSize = (28 * s).sp, fontWeight = FontWeight.SemiBold, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
            Image(contentDescription = "more_button", painter = painterResource(R.drawable.more), modifier = Modifier.clickable { })
        }
        Spacer(modifier = Modifier.height((14 * s).dp))

        if (transactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().height((100 * s).dp), contentAlignment = Alignment.Center) {
                Text(text = "No recent transactions", fontSize = (16 * s).sp, color = Color.Gray)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy((15 * s).dp)
            ) {
                transactions.forEach { user ->
                    SplitTOItem(user = user, isSelected = user.id == selectedGroupId, onClick = { onGroupSelect(user.id) })
                }
            }
        }
    }
}

@Composable
fun SplitTOItem(user: TransactionUser, isSelected: Boolean = false, onClick: () -> Unit) {
    val s = LocalScale.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .size((70 * s).dp)
                .clip(CircleShape)
                .background(if (isSelected) Color(0xFF2196F3) else Color(0xFF313234))
                .border(width = if (isSelected) 2.dp else 0.dp, color = if (isSelected) Color.White else Color.Transparent, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = user.initials, fontSize = (20 * s).sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Box(Modifier.height((36 * s).dp).width((60 * s).dp)) {
            Text(
                text = user.name,
                fontSize = (14 * s).sp,
                fontWeight = FontWeight.SemiBold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}


@Composable
fun PaymentScreenContent(
    name: String,
    number: String,
    amount: String,
    onAmountChange: (String) -> Unit,
    transactions: List<TransactionUser>,
    selectedGroupId: String?,
    onGroupSelect: (String) -> Unit,
    isLoading: Boolean,
    errorMessage: String? = null,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    // UPI Integration State
    val context = androidx.compose.ui.platform.LocalContext.current
    var showAppChooser by remember { mutableStateOf(false) }
    var installedUpiApps by remember { mutableStateOf<List<com.example.version1sp.ui.theme.payment.UpiPaymentHandler.UpiApp>>(emptyList()) }

    // Activity Result Launcher for UPI Intent
    val upiLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK || result.data != null) {
            val response = result.data?.getStringExtra("response") ?: ""
            val isSuccess = response.contains("Status=SUCCESS", ignoreCase = true) ||
                            response.contains("SUCCESS", ignoreCase = true) ||
                            result.resultCode == android.app.Activity.RESULT_OK
            if (isSuccess) {
                onContinueClick()
            }
        }
    }

    fun initiatePayment() {
        if (amount.isEmpty() || amount.toFloatOrNull() == 0f) return

        // --- TEMPORARILY BYPASSED FOR EMULATOR TESTING ---
        onContinueClick()

        /*
        val defaultAppPackage = com.example.version1sp.data.TokenManager.getDefaultPaymentApp()
        if (defaultAppPackage != null &&
            com.example.version1sp.ui.theme.payment.UpiPaymentHandler.isAppInstalled(context, defaultAppPackage)) {
            val intent = com.example.version1sp.ui.theme.payment.UpiPaymentHandler.createUpiIntent(
                name = name, upiId = number, amount = amount
            )
            intent.setPackage(defaultAppPackage)
            upiLauncher.launch(intent)
        } else {
            installedUpiApps = com.example.version1sp.ui.theme.payment.UpiPaymentHandler.getInstalledUpiApps(context)
            if (installedUpiApps.isNotEmpty()) {
                showAppChooser = true
            } else {
                android.widget.Toast.makeText(context, "No UPI Apps found", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        */
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                .padding(top = statusBarTop + 8.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Header(
                name = name,
                number = number,
                onBackClick = onBackClick
            )
            Spacer(modifier = Modifier.weight(1f))
            RoundedBasicTextField(
                value = amount,
                onValueChange = onAmountChange
            )
            Spacer(modifier = Modifier.weight(1f))
            SplitToSection(
                transactions = transactions,
                selectedGroupId = selectedGroupId,
                onGroupSelect = onGroupSelect
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            StartButton(text = "Pay", onClick = { initiatePayment() })
        }

        // Loader Overlay
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator(color = Color.White)
            }
        }

        // App Chooser Dialog
        if (showAppChooser) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showAppChooser = false },
                title = { Text("Choose Payment App") },
                text = {
                    LazyColumn {
                        items(count = installedUpiApps.size) { index ->
                            val app = installedUpiApps[index]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        com.example.version1sp.data.TokenManager.saveDefaultPaymentApp(app.packageName)
                                        showAppChooser = false
                                        val intent = com.example.version1sp.ui.theme.payment.UpiPaymentHandler.createUpiIntent(
                                            name = name, upiId = number, amount = amount
                                        )
                                        intent.setPackage(app.packageName)
                                        upiLauncher.launch(intent)
                                    }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = app.name,
                                    fontSize = 18.sp,
                                    modifier = Modifier.padding(start = 16.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = { showAppChooser = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
