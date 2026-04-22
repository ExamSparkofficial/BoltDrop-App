package com.example.boltdrop.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boltdrop.models.FileMetadata
import com.example.boltdrop.utils.FileUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(4) } // Default to Apps
    var selectedSubTab by remember { mutableStateOf(0) } // Installed
    val selectedFiles = remember { mutableStateListOf<FileMetadata>() }

    val deepBlue = Color(0xFF0D47A1)
    val lightBlue = Color(0xFFE3F2FD)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select items", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Search */ }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            BottomSelectionBar(selectedCount = selectedFiles.size, onSendClick = {
                // Navigate to discovery or start transfer
            }, primaryColor = Color(0xFF4FC3F7))
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA))
        ) {
            // Category Row
            CategoryRow(selectedTab) { selectedTab = it }

            // Sub Tabs (Installed / Packages)
            if (selectedTab == 4) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SubTab("Installed", selectedSubTab == 0) { selectedSubTab = 0 }
                    SubTab("Packages", selectedSubTab == 1) { selectedSubTab = 1 }
                }
            }

            // App List Section
            Surface(
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Installed apps (95)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(mockApps) { app ->
                            AppItem(app, isSelected = selectedFiles.any { it.name == app.name }) {
                                if (selectedFiles.any { it.name == app.name }) {
                                    selectedFiles.removeAll { it.name == app.name }
                                } else {
                                    // FIXED: Removed the extra "" argument at the end
                                    selectedFiles.add(FileMetadata(app.name, app.size, "", "apk"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryRow(selectedIdx: Int, onSelect: (Int) -> Unit) {
    val categories = listOf(
        Icons.Default.AccessTime,
        Icons.Default.Folder,
        Icons.Default.PlayCircle,
        Icons.Default.Image,
        Icons.Default.Apps,
        Icons.Default.MusicNote
    )

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        categories.forEachIndexed { index, icon ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSelect(index) }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selectedIdx == index) Color(0xFF4FC3F7) else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
                if (selectedIdx == index) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(Modifier.size(20.dp, 3.dp).background(Color(0xFF4FC3F7)))
                }
            }
        }
    }
}

@Composable
fun SubTab(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        modifier = Modifier.clickable { onClick() }.padding(8.dp),
        color = if (isSelected) Color(0xFF4FC3F7) else Color.Gray,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
        fontSize = 16.sp
    )
}

@Composable
fun AppItem(app: MockApp, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF5F5F5)
            ) {
                Icon(
                    imageVector = app.icon,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp),
                    tint = app.color
                )
            }
            if (isSelected) {
                Box(
                    modifier = Modifier.size(20.dp).background(Color(0xFF4FC3F7), CircleShape).padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = app.name,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = app.sizeStr,
            fontSize = 10.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun BottomSelectionBar(selectedCount: Int, onSendClick: () -> Unit, primaryColor: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(primaryColor.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "$selectedCount", color = primaryColor, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = onSendClick,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("SEND", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

data class MockApp(val name: String, val sizeStr: String, val size: Long, val icon: ImageVector, val color: Color)

val mockApps = listOf(
    MockApp("Age Calculator", "32.97 MB", 32000000, Icons.Default.Calculate, Color.Blue),
    MockApp("APK Installer", "3.43 MB", 3400000, Icons.Default.Android, Color.Green),
    // FIXED: Changed Color.Orange to Hex code kyunki Compose default me Orange nahi hota
    MockApp("Avast Mobile", "132.12 MB", 132000000, Icons.Default.Security, Color(0xFFFFA500)),
    MockApp("Bee Network", "95.33 MB", 95000000, Icons.Default.GeneratingTokens, Color.Yellow),
    MockApp("Bewakoof", "45.58 MB", 45000000, Icons.Default.ShoppingBag, Color.Red),
    MockApp("Binance", "390.20 MB", 390000000, Icons.Default.CurrencyBitcoin, Color.Yellow),
    MockApp("BoltDrop", "85.45 MB", 85000000, Icons.Default.Bolt, Color(0xFF0D47A1)),
    MockApp("Bonkers", "76.59 MB", 76000000, Icons.Default.Games, Color.Magenta)
)