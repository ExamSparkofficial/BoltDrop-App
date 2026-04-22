package com.example.boltdrop.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    onSendClick: () -> Unit,
    onReceiveClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }

    val deepBlue = Color(0xFF0D47A1)
    val accentYellow = Color(0xFFFBC02D)
    val receiveGreen = Color(0xFF00C853)

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.Start) {
                TabItem("SHARE", selectedTab == 0, deepBlue) { selectedTab = 0 }
                Spacer(modifier = Modifier.width(24.dp))
                TabItem("HISTORY", selectedTab == 1, deepBlue) { selectedTab = 1 }
            }
            
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.Black)
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    DropdownMenuItem(text = { Text("Share to PC") }, onClick = { showMenu = false })
                    DropdownMenuItem(text = { Text("Webshare") }, onClick = { showMenu = false })
                    Divider()
                    DropdownMenuItem(text = { Text("Personal info") }, onClick = { showMenu = false })
                    DropdownMenuItem(text = { Text("Invite") }, onClick = { showMenu = false })
                    DropdownMenuItem(text = { Text("About") }, onClick = { showMenu = false })
                }
            }
        }

        if (selectedTab == 0) {
            ShareTabContent(onSendClick, onReceiveClick, deepBlue, receiveGreen)
        } else {
            HistoryTabContent()
        }

        // Banner Ad Space
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            Text("Monetization Space", color = Color.LightGray, fontSize = 10.sp)
        }
    }
}

@Composable
fun TabItem(text: String, isSelected: Boolean, activeColor: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = if (isSelected) Color.Black else Color.LightGray
        )
        if (isSelected) {
            Box(Modifier.width(24.dp).height(3.dp).background(activeColor))
        }
    }
}

@Composable
fun ShareTabContent(onSendClick: () -> Unit, onReceiveClick: () -> Unit, sendColor: Color, receiveColor: Color) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BigActionButton("Send", Icons.Default.ArrowUpward, sendColor, onSendClick)
                BigActionButton("Receive", Icons.Default.ArrowDownward, receiveColor, onReceiveClick)
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                "Recent",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Mocking the Recent items from your screenshot
        item {
            RecentSection("2026-04-21")
        }
        item {
            RecentSection("2026-04-19")
        }
    }
}

@Composable
fun BigActionButton(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(120.dp).clickable { onClick() },
            shape = CircleShape,
            color = color.copy(alpha = 0.15f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    modifier = Modifier.size(90.dp),
                    shape = CircleShape,
                    color = color,
                    shadowElevation = 6.dp
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = Color.White,
                        modifier = Modifier.padding(24.dp).size(40.dp)
                    )
                }
            }
        }
        Text(
            label,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
fun RecentSection(date: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        Text(
            date,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fontSize = 14.sp,
            color = Color.Gray
        )
        
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.LightGray),
            shape = RoundedCornerShape(4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Images", fontSize = 14.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(12.dp))
                
                // Image Grid (Thumbnail placeholders)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(4) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(Color(0xFFEEEEEE))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryTabContent() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No history available", color = Color.Gray)
    }
}
