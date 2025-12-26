//package com.example.version1sp.ui.theme.Dash
//
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.background
//import androidx.compose.foundation.border
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.horizontalScroll
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.PaddingValues
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.LazyRow
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Add
//import androidx.compose.material.icons.filled.Notifications
//import androidx.compose.material.icons.filled.Settings
//import androidx.compose.material3.Icon
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.mutableStateListOf
//import androidx.compose.runtime.remember
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.PathEffect
//import androidx.compose.ui.graphics.drawscope.Stroke
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import com.example.splipal.SpliPalLoginScreen
//import com.example.version1sp.R
//
//
//@Composable
//fun ActionButton() {
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(66.dp)
//            .padding(horizontal = 15.dp),
//        horizontalArrangement = Arrangement.SpaceBetween
//    ) {
//        Box(
//            modifier = Modifier
//                .height(66.dp)
//                .width(66.dp)
//                .background(Color(0xFF313234), shape = RoundedCornerShape(17.dp)),
//            contentAlignment = Alignment.Center
//        ) {
//            Image(
//                contentDescription = "gr-scanner",
//                painter = painterResource(R.drawable.scanner),
//                modifier = Modifier.size(26.dp)
//            )
//        }
//        Box(
//            modifier = Modifier
//                .height(66.dp)
//                .width(66.dp)
//                .background(Color(0xFF313234), shape = RoundedCornerShape(17.dp)),
//
//            contentAlignment = Alignment.Center
//        ) {
//            Image(
//                contentDescription = "contact",
//                painter = painterResource(R.drawable.contact),
//                modifier = Modifier.size(26.dp)
//            )
//        }
//        Box(
//            modifier = Modifier
//                .height(66.dp)
//                .width(66.dp)
//                .background(Color(0xFF313234), shape = RoundedCornerShape(17.dp)),
//            contentAlignment = Alignment.Center
//        ) {
//            Image(
//                contentDescription = "bank",
//                painter = painterResource(R.drawable.bank),
//                modifier = Modifier.size(26.dp)
//            )
//        }
//        Box(
//            modifier = Modifier
//                .height(66.dp)
//                .width(66.dp)
//                .background(Color(0xFF313234), shape = RoundedCornerShape(17.dp)),
//            contentAlignment = Alignment.Center
//        ) {
//            Image(
//                contentDescription = "token",
//                painter = painterResource(R.drawable.token),
//                modifier = Modifier.size(26.dp)
//            )
//        }
//    }
//}
//
//@Composable
//fun Demo() {
//    LazyColumn(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(horizontal = 16.dp)
//    ) {
//        item {
//            Spacer(modifier = Modifier.height(48.dp))
//
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 12.dp),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Box(
//                    modifier = Modifier
//                        .size(56.dp)
//                        .clip(CircleShape)
//                        .background(Color(0xFFE0E0E0)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "Ku",
//                        color = Color.Black,
//                        fontSize = 18.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//
//                Row(
//                    horizontalArrangement = Arrangement.spacedBy(12.dp)
//                ) {
//                    Box(
//                        modifier = Modifier
//                            .size(48.dp)
//                            .clip(CircleShape)
//                            .background(Color(0xFFFFE5E5)),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Icon(
//                            imageVector = Icons.Default.Notifications,
//                            contentDescription = "Notifications",
//                            tint = Color.Black,
//                            modifier = Modifier.size(24.dp)
//                        )
//                    }
//
//                    Box(
//                        modifier = Modifier
//                            .size(48.dp)
//                            .clip(CircleShape)
//                            .background(Color.White)
//                            .border(1.dp, Color(0xFFE0E0E0), CircleShape),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Icon(
//                            imageVector = Icons.Default.Settings,
//                            contentDescription = "Settings",
//                            tint = Color.Black,
//                            modifier = Modifier.size(24.dp)
//                        )
//                    }
//                }
//            }
//            Spacer(modifier = Modifier.height(26.dp))
//
//            val scrollState = rememberScrollState()
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(start = 6.dp)
//                    .height(156.dp)
//                    .horizontalScroll(scrollState),
//
//                horizontalArrangement = Arrangement.spacedBy(12.dp)
//            ) {
//                FlatCard()
//                FlatCard()
//                FlatCard()
//            }
//            Spacer(modifier = Modifier.height(31.dp))
//
//            ActionButton()
//
//            Spacer(modifier = Modifier.height(28.dp))
//
//            GroupSection()
//
//            Spacer(modifier = Modifier.height(40.dp))
//
//            RecentTransactionSection()
//
//            Spacer(modifier = Modifier.height(40.dp))
//
//            History()
//        }
//    }
//}
//
//@Composable
//fun FlatCard() {
//    Column(
//        modifier = Modifier
//            .height(156.dp)
//            .background(Color(0x79BEBEBF), RoundedCornerShape(24.dp))
//            .padding(start = 14.dp, bottom = 11.dp, top = 16.dp, end = 14.dp),
//        verticalArrangement = Arrangement.SpaceBetween
//    ) {
//        Row(
//            Modifier.width(300.dp),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Row(
//                horizontalArrangement = Arrangement.spacedBy(7.dp)
//            ) {
//                Box(
//                    modifier = Modifier
//                        .size(41.dp)
//                        .clip(CircleShape)
//                        .background(Color(0xFF313234)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "UD",
//                        fontSize = 13.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.White
//                    )
//                }
////                Spacer(modifier = Modifier.width(12.dp)) /
//                Column {
//                    Text(
//                        text = "Udaipur Trip",
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.Black
//                    )
//                    Text(
//                        text = "Rajeev Jadugar",
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Gray
//                    )
//                }
//            }
//            Text(
//                text = "2,000",
//                fontSize = 26.sp,
//                fontWeight = FontWeight.Bold,
//                color = Color.Black
//            )
//        }
//
//        Box(
//            Modifier
//                .height(70.dp)
//                .width(305.dp)
//                .background(color = Color.Transparent)
//        ) {
//            Image(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .clip(RoundedCornerShape(18.dp)),
//                contentDescription = "api_img",
//                painter = painterResource(R.drawable.silversmiths),
//                contentScale = ContentScale.Crop
//            )
//        }
//    }
//}
//
//@Composable
//fun GroupSection() {
//    Column(Modifier.padding(5.dp)) {
//        Row(
//            Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 10.dp),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Text(
//                text = "Group",
//                fontSize = 28.sp,
//                fontWeight = FontWeight.SemiBold,
//                color = Color.Black
//            )
//            Image(
//                contentDescription = "more_button",
//                painter = painterResource(R.drawable.more)
//            )
//        }
//        Spacer(modifier = Modifier.height(14.dp))
//
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 15.dp),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                Box(
//                    modifier = Modifier
//                        .size(66.dp)
//                        .clip(CircleShape)
//                        .background(Color(0xFF313234)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "UD",
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.White
//                    )
//                }
//                Box(
//                    Modifier
//                        .height(36.dp)
//                        .width(60.dp)
//                ) {
//                    Text(
//                        text = "Udaipur Trip",
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier.align(Alignment.TopCenter)
//                    )
//                }
//            }
//            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                Box(
//                    modifier = Modifier
//                        .size(66.dp)
//                        .clip(CircleShape)
//                        .background(Color(0xFF313234)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "JP",
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.White
//                    )
//                }
//                Box(
//                    Modifier
//                        .height(36.dp)
//                        .width(60.dp)
//                ) {
//                    Text(
//                        text = "Jaipur Trip",
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier.align(Alignment.TopCenter)
//                    )
//                }
//            }
//            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                Box(
//                    modifier = Modifier
//                        .size(66.dp)
//                        .clip(CircleShape)
//                        .background(Color(0xFF313234)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "RE",
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.White
//                    )
//                }
//                Box(
//                    Modifier
//                        .height(36.dp)
//                        .width(60.dp)
//                ) {
//                    Text(
//                        text = "Rent",
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier.align(Alignment.TopCenter)
//                    )
//                }
//            }
//            Box(
//                modifier = Modifier
//                    .size(66.dp)
//                    .clip(CircleShape)
//                    .border(
//                        width = 1.dp,
//                        color = Color.Black,
//                        shape = CircleShape
//                    ),
//                contentAlignment = Alignment.Center
//            ) {
//                Text(
//                    text = "+",
//                    fontSize = 26.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.Gray
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun RecentTransactionSection() {
//    Column(Modifier.padding(5.dp)) {
//        Row(
//            Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 10.dp),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Text(
//                text = "Recent transaction",
//                fontSize = 28.sp,
//                fontWeight = FontWeight.SemiBold,
//                color = Color.Black
//            )
//            Image(
//                contentDescription = "more_button",
//                painter = painterResource(R.drawable.more)
//            )
//        }
//        Spacer(modifier = Modifier.height(14.dp))
//
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
////                .height(66.dp)
//                .padding(horizontal = 15.dp),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//
//            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                Box(
//                    modifier = Modifier
//                        .size(66.dp)
//                        .clip(CircleShape)
//                        .background(Color(0xFF313234)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "Nc",
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.White
//                    )
//                }
//                Box(
//                    Modifier
//                        .height(36.dp)
//                        .width(60.dp)
//                ) {
//                    Text(
//                        text = "Nikhli Chaursiya",
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier.align(Alignment.TopCenter)
//                    )
//                }
//            }
//            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                Box(
//                    modifier = Modifier
//                        .size(66.dp)
//                        .clip(CircleShape)
//                        .background(Color(0xFF313234)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "Rj",
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.White
//                    )
//                }
//                Box(
//                    Modifier
//                        .height(36.dp)
//                        .width(60.dp)
//                ) {
//                    Text(
//                        text = "Rajeev Jadugar",
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier.align(Alignment.TopCenter)
//                    )
//                }
//            }
//            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                Box(
//                    modifier = Modifier
//                        .size(66.dp)
//                        .clip(CircleShape)
//                        .background(Color(0xFF313234)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "Yd",
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.White
//                    )
//                }
//                Box(
//                    Modifier
//                        .height(36.dp)
//                        .width(60.dp)
//                ) {
//                    Text(
//                        text = "Yogesh Dangi",
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier.align(Alignment.TopCenter)
//                    )
//                }
//            }
//            Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                Box(
//                    modifier = Modifier
//                        .size(66.dp)
//                        .clip(CircleShape)
//                        .background(Color(0xFF313234)),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = "Ys",
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.White
//                    )
//                }
//                Box(
//                    Modifier
//                        .height(36.dp)
//                        .width(60.dp)
//                ) {
//                    Text(
//                        text = "Vivek Sutar",
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.Black,
//                        textAlign = TextAlign.Center,
//                        modifier = Modifier.align(Alignment.TopCenter)
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun History() {
//    Column(Modifier.padding(5.dp)) {
//        Row(
//            Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 10.dp),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Text(
//                text = "History",
//                fontSize = 28.sp,
//                fontWeight = FontWeight.SemiBold,
//                color = Color.Black
//            )
//            Image(
//                contentDescription = "more_button",
//                painter = painterResource(R.drawable.more)
//            )
//        }
//    }
//    Spacer(modifier = Modifier.height(14.dp))
//}
//
//
//@Preview(showBackground = true)
//@Composable
//fun SpliPalApp() {
//    Image(
//        painter = painterResource(R.drawable.dasvec),
//        contentDescription = "bg_vector",
//        contentScale = ContentScale.None
//
//    )
//    Demo()
//}
