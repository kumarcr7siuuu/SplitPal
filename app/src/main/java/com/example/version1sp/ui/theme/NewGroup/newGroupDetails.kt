package com.example.version1sp.ui.theme.NewGroup

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.ui.theme.landing.StartButton
import com.example.version1sp.ui.theme.LocalScale

@Composable
fun NewGroupDetailsHeader(onBackClick: () -> Unit) {
    val s = LocalScale.current
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp)
    ) {
        Image(
            contentDescription = "back-button",
            painter = painterResource(R.drawable.backbutton),
            modifier = Modifier.align(Alignment.CenterStart).clickable { onBackClick() },
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.compose.material3.MaterialTheme.colorScheme.onBackground)
        )
        Text(
            text = "New group",
            fontSize = (27 * s).sp,
            fontWeight = FontWeight.SemiBold,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun NameTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Name"
) {
    val s = LocalScale.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height((56 * s).dp)
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape((18 * s).dp))
            .padding(horizontal = (19 * s).dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(text = placeholder, fontSize = (16 * s).sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(fontSize = (16 * s).sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground),
            cursorBrush = SolidColor(Color(0xFF1F80FF)),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun DescriptionTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Description"
) {
    val s = LocalScale.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height((140 * s).dp)
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape((18 * s).dp))
            .padding(horizontal = (19 * s).dp, vertical = (16 * s).dp),
        contentAlignment = Alignment.TopStart
    ) {
        if (value.isEmpty()) {
            Text(text = placeholder, fontSize = (16 * s).sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(fontSize = (16 * s).sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground),
            cursorBrush = SolidColor(Color(0xFF1F80FF)),
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun NewGroupDetailsScreen(
    selectedMembers: MutableList<member>,
    onBackClick: () -> Unit,
    onCreateClick: (name: String, description: String, members: List<member>) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    var groupDescription by remember { mutableStateOf("") }


    Column(
        Modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
            .padding(26.dp)
    ) {
        Spacer(modifier = Modifier.height(22.dp))

        NewGroupDetailsHeader(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(40.dp))

        NameTextField(
            value = groupName,
            onValueChange = { groupName = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        DescriptionTextField(
            value = groupDescription,
            onValueChange = { groupDescription = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        MemberHolder(members = selectedMembers)

        Spacer(modifier = Modifier.weight(1f))

        StartButton(
            text = "Create",
            onClick = {
                onCreateClick(groupName, groupDescription, selectedMembers.toList())
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NewGroupDetailsPreview() {
    val demoMembers = remember {
        mutableListOf(
            member("Yash", "1"),
            member("Rahul", "2")
        )
    }

    NewGroupDetailsScreen(
        selectedMembers = demoMembers,
        onBackClick = {},
        onCreateClick = { _, _, _ -> }
    )
}
