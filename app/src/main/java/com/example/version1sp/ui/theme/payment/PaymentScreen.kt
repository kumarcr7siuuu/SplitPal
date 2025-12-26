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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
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
import kotlin.collections.forEach


@Composable
fun Header() {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(66.dp)) {
            Image(
                contentDescription = "back-button",
                painter = painterResource(R.drawable.backbutton),
                modifier = Modifier.clickable { }
            )

            Text(
                text = "Add amount",
                fontSize = 27.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterVertically)

            )
        }
        Spacer(modifier = Modifier.height(27.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically)
            {
                Box(
                    modifier = Modifier
                        .size(67.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF313234)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
//                        heere we will use initials of the usern ame string
                        text = "Ni",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Column {
                    Text(
                        text = "Paying to",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Nikhil885498@oksbi.pnb",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Image(
                contentDescription = "copy",
                painter = painterResource(R.drawable.copy)
            )

        }
    }
}

@Composable
fun RoundedBasicTextField(
    value: String,
//    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(274.dp)
            .height(76.dp)
            .background(
                color = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 2.dp,
                color = Color(0xFFD9D9D9),
                shape = RoundedCornerShape(21.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = {  },
            textStyle = TextStyle(
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            singleLine = true
        )
    }
}

@Composable
fun SplitToSection(
    transactions: List<TransactionUser>,
//    onTransactionClick: (TransactionUser) -> Unit
) {
    Column(Modifier.padding(5.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Split to",
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Image(
                contentDescription = "more_button",
                painter = painterResource(R.drawable.more),
                modifier = Modifier.clickable { /* Handle more click */ }
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No recent transactions",
                    fontSize = 16.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Normal
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                transactions.forEach { user ->
                    SplitTOItem(
                        user = user,
                        onClick = {  }
                    )
                }
            }
        }
    }
}

@Composable
fun SplitTOItem(user: TransactionUser, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(Color(0xFF313234)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = user.initials,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Box(
            Modifier
                .height(36.dp)
                .width(60.dp)
        ) {
            Text(
                text = user.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun demoPayment() {
    val dummyTransactions = listOf(
        TransactionUser("1", "Nikhil Chaursiya", "Nc"),
        TransactionUser("2", "Rajeev Jadugar", "Rj"),
        TransactionUser("3", "Yogesh Dangi", "Yd"),
        TransactionUser("4", "Vivek Sutar", "Vs")
    )
    val myList = remember {
        mutableStateListOf<member>()
    }
    Box(){
        Image(
            painter = painterResource(R.drawable.dasvec),
            contentDescription = "bg_vector",
            contentScale = ContentScale.None,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))
            Header()
            Spacer(modifier = Modifier.height(90.dp))
            RoundedBasicTextField("2,000")
            Spacer(modifier = Modifier.height(290.dp))
            SplitToSection(dummyTransactions)
            Spacer(modifier = Modifier.weight(1f))

            StartButton(text = "Continue", onClick = {})
        }
    }
}
