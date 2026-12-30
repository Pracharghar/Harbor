package com.harbor.social

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.style.TextOverflow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HarborHome()
        }
    }
}

@Composable
fun HarborHome() {
    var selectedTab by remember { mutableStateOf("Home") }

    val stories = listOf(
        "Your Story", "Rahul", "Priya",
        "Aman", "Neha", "Rohit"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Harbor",
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Text("♡", fontSize = 29.sp, color = Color.Black)
                Text("✉", fontSize = 25.sp, color = Color.Black)
            }
        }

        HorizontalDivider(color = Color(0xFFEEEEEE))

        // Stories
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            stories.forEachIndexed { index, name ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(start = if (index == 0) 10.dp else 0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .border(
                                2.dp,
                                if (index == 0) Color.LightGray
                                else Color(0xFFE1306C),
                                CircleShape
                            )
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFECEFF4)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (index == 0) "+" else name.take(1),
                            fontSize = 23.sp,
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(name, fontSize = 11.sp, color = Color.Black)
                }
            }
        }

        HorizontalDivider(color = Color(0xFFEEEEEE))

        // Home Feed
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            repeat(5) { index ->
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8EAF0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("H", fontWeight = FontWeight.Bold)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 10.dp)
                        ) {
                            Text(
                                listOf("harbor_official", "rahul_01",
                                    "priya_07", "aman_creates",
                                    "neha_daily")[index],
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text("India", fontSize = 11.sp, color = Color.Gray)
                        }

                        Text("•••", fontSize = 22.sp)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .background(Color(0xFFF0F1F4)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "PHOTO POST",
                            color = Color.Gray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(17.dp)) {
                            Text("♡", fontSize = 27.sp)
                            Text("♧", fontSize = 24.sp)
                            Text("➤", fontSize = 24.sp)
                        }
                        Text("♡", fontSize = 27.sp)
                    }

                    Text(
                        "1,245 likes",
                        modifier = Modifier.padding(horizontal = 14.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Text(
                        "harbor_official Welcome to Harbor!",
                        modifier = Modifier.padding(14.dp),
                        fontSize = 13.sp
                    )

                    HorizontalDivider(color = Color(0xFFF1F1F1))
                }
            }
        }

        // Bottom Navigation
        HorizontalDivider(color = Color(0xFFEEEEEE))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                "Home" to "⌂",
                "Search" to "⌕",
                "Create" to "+",
                "Messages" to "✉",
                "Profile" to "●"
            ).forEach { (name, symbol) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        selectedTab = name
                    }
                ) {
                    Text(
                        symbol,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == name)
                            Color.Black else Color.Gray
                    )
                    Text(name, fontSize = 9.sp, color = Color.Gray)
                }
            }
        }
    }
}
