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
import com.example.version1sp.ui.theme.landing.StartButton


@Composable
fun Header() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Image(
            contentDescription = "back-button",
            painter = painterResource(R.drawable.backbutton),
            modifier = Modifier.clickable { }
        )

        Text(
            text = "New Group",
            fontSize = 27.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterVertically)
        )
    }
}

data class member(val name: String, val id: String)

@Composable
fun MemberCard(body: member, onRemove: (member) -> Unit) {
    Box(
        Modifier
            .height(60.dp)
            .width(60.dp),
        contentAlignment = Alignment.TopEnd
    ) {

        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(Color(0xFF1F80FF)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = body.name.take(2),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Image(
            contentDescription = "back-button",
            painter = painterResource(R.drawable.cross),
            modifier = Modifier
                .clickable { onRemove(body) }
                .size(20.dp),
        )
    }
}

@Composable
fun MemberHolder(members: MutableList<member>) {
    val scrollState = rememberScrollState()
    Row(
        Modifier
            .fillMaxWidth()
            .height(92.dp)
            .background(Color(0xFFEBEBEB), shape = RoundedCornerShape(18.dp))
            .horizontalScroll(scrollState)
            .padding(horizontal = 19.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        members.forEach { card ->
            MemberCard(
                body = card,
                onRemove = { memberToRemove ->
                    members.remove(memberToRemove)
                }
            )
        }
    }
}


    @Composable
    fun MemberlistItems(body: member, isChecked: Boolean, onClick: (member) -> Unit) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(60.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .then(
                            if (isChecked) {
                                Modifier.background(Color(0xFF1F80FF))
                            } else {
                                Modifier.background(Color(0xFF313234))
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = body.name.take(2),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = body.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            IconToggleButton(
                checked = isChecked,
                onCheckedChange = {
                    onClick(body)
                }
            ) {
                if (isChecked) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Checked",
                        tint = Color.Blue
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = "Unchecked",
                        tint = Color.Gray
                    )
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
            Header()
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
