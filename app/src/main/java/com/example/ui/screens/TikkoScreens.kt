package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.*
import com.example.ui.TikkoViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.PasswordVisualTransformation

// Custom Theme Colors (Premium High-Contrast Clean White Theme)
val CosmicDarkBg = Color(0xFFFFFFFF)         // pristine white background
val CardSurface = Color(0xFFF3F4F6)          // clean light gray card/container background
val AccentNeonBlue = Color(0xFF0066CC)       // premium deep accent blue
val AccentNeonPink = Color(0xFFD0104C)       // premium deep accent pink/magenta
val AccentGold = Color(0xFFB58000)           // warm readable dark gold
val SoftGreyText = Color(0xFF55555C)         // dark slate for secondary subtitles/text
val GrassGreen = Color(0xFF0B8A46)           // rich emerald green highlights

@Composable
fun TikkoMainContainer(
    viewModel: TikkoViewModel,
    modifier: Modifier = Modifier
) {
    val currentRoomId by viewModel.currentRoomId.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val chatUserId by viewModel.selectedChatUserId.collectAsStateWithLifecycle()

    // 5 main bottom tabs: "explore", "live", "rooms", "messages", "profile"
    var activeTab by remember { mutableStateOf("live") }
    // Subscreen states: null, "wallet", "level", "agent", "invite", "settings", "admin"
    var activeSubScreen by remember { mutableStateOf<String?>(null) }
    var showStartStreamDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
    ) {
        if (currentUser == null) {
            GmailLoginScreen(viewModel = viewModel)
        } else if (currentUser?.isSuspended == true) {
            SuspendedScreen(user = currentUser!!)
        } else if (currentRoomId != null) {
            // Inside active stream/room (Video/Audio/Voice room)
            RoomScreen(
                viewModel = viewModel,
                roomId = currentRoomId!!,
                onLeaveRoom = { viewModel.leaveRoom() }
            )
        } else if (activeSubScreen != null) {
            // Display slide-in subscreen based on active selection
            when (activeSubScreen) {
                "wallet" -> WalletSubScreen(viewModel = viewModel, onBack = { activeSubScreen = null })
                "level" -> LevelSubScreen(viewModel = viewModel, onBack = { activeSubScreen = null })
                "agent" -> AgentSubScreen(onBack = { activeSubScreen = null })
                "invite" -> InviteSubScreen(onBack = { activeSubScreen = null })
                "settings" -> SettingsSubScreen(viewModel = viewModel, onBack = { activeSubScreen = null }, onOpenSubScreen = { activeSubScreen = it })
                "photos" -> MyPhotosScreen(viewModel = viewModel, onBack = { activeSubScreen = "settings" })
                "room_photo" -> RoomPhotoScreen(onBack = { activeSubScreen = "settings" })
                "store" -> StoreSubScreen(viewModel = viewModel, onBack = { activeSubScreen = null })
                "face_verification" -> FaceVerificationSubScreen(onBack = { activeSubScreen = "settings" })
                "start_live_preview" -> StartLivePreviewScreen(viewModel = viewModel, onClose = { activeSubScreen = null }, onCreated = { roomId ->
                    activeSubScreen = null
                    viewModel.joinRoom(roomId)
                })
            }
        } else {
            // Standard App Container Scaffolding
            Scaffold(
                containerColor = CosmicDarkBg,
                topBar = {
                    TikkoTopAppBar(
                        currentUser = currentUser,
                        activeTabLabel = activeTab,
                        onOpenWallet = { activeSubScreen = "wallet" },
                        onOpenProfile = { activeSubScreen = "settings" }
                    )
                },
                bottomBar = {
                    TikkoBottomNavBar(
                        selectedTab = activeTab,
                        onTabSelected = { activeTab = it }
                    )
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    when (activeTab) {
                        "explore" -> ExploreFeedScreen()
                        "live" -> LiveScreen(
                            viewModel = viewModel,
                            onJoinRoom = { roomId -> viewModel.joinRoom(roomId) },
                            onStartStreamClick = { activeSubScreen = "start_live_preview" }
                        )
                        "rooms" -> RoomsTabScreen(
                            viewModel = viewModel,
                            onJoinRoom = { roomId -> viewModel.joinRoom(roomId) },
                            onCreateRoomClick = { activeSubScreen = "start_live_preview" }
                        )
                        "messages" -> {
                            if (chatUserId != null) {
                                PrivateChatScreen(
                                    viewModel = viewModel,
                                    chatUserId = chatUserId!!,
                                    onBack = { viewModel.selectChatUser(null) }
                                )
                            } else {
                                MessageListScreen(
                                    viewModel = viewModel,
                                    onSelectUser = { viewModel.selectChatUser(it) }
                                )
                            }
                        }
                        "profile" -> ProfileScreen(
                            viewModel = viewModel,
                            onOpenWallet = { activeSubScreen = "wallet" },
                            onOpenSubScreen = { screen -> activeSubScreen = screen }
                        )
                    }
                }
            }
        }

        // Host Streaming Form Dialog
        if (showStartStreamDialog) {
            StartStreamDialog(
                viewModel = viewModel,
                onDismiss = { showStartStreamDialog = false },
                onCreated = { roomId ->
                    showStartStreamDialog = false
                    viewModel.joinRoom(roomId)
                }
            )
        }
    }
}

// ==========================================
// SCREEN FOR SUSPENDED ACCOUNTS
// ==========================================
@Composable
fun SuspendedScreen(user: User) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Block,
            contentDescription = "Banned",
            tint = AccentNeonPink,
            modifier = Modifier.size(96.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "আকাউন্ট সাসপেন্ড করা হয়েছে!",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Dear ${user.name}, your account (UID: ${user.id}) has been temporarily suspended due to community guidelines violations detected by content moderators.",
            color = SoftGreyText,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { /* Contact Support */ },
            colors = ButtonDefaults.buttonColors(containerColor = AccentNeonPink)
        ) {
            Text("Contact Tikko BD Safety Center", color = Color(0xFF0F0B20))
        }
    }
}

// ==========================================
// TOP APP HEADER
// ==========================================
@Composable
fun TikkoTopAppBar(
    currentUser: User?,
    activeTabLabel: String,
    onOpenWallet: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(CosmicDarkBg)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Tikko BD",
                color = Color(0xFF0F0B20),
                fontWeight = FontWeight.Black,
                fontSize = 24.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(AccentNeonPink)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = activeTabLabel.uppercase(),
                    color = Color(0xFF0F0B20),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Coins Balance Rubies Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .clickable { onOpenWallet() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💎", fontSize = 12.sp) // Gems representation
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${currentUser?.coins ?: 405}",
                    color = AccentGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            // Quick profile circle
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(AccentNeonBlue)
                    .clickable { onOpenProfile() }
            ) {
                Text(
                    "O",
                    color = CosmicDarkBg,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// ==========================================
// FIVE TAB NAVIGATION BAR (MATCHES SCREENSHOTS)
// ==========================================
@Composable
fun TikkoBottomNavBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        color = CardSurface,
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Explore Card Icon (Tab 1)
            NavIcon(
                label = "Explore",
                iconSelected = Icons.Filled.Style,
                iconUnselected = Icons.Outlined.Style,
                isSelected = selectedTab == "explore",
                onClick = { onTabSelected("explore") },
                modifier = Modifier.weight(1f)
            )

            // Live Cam Playing (Tab 2)
            NavIcon(
                label = "Live",
                iconSelected = Icons.Filled.LiveTv,
                iconUnselected = Icons.Outlined.LiveTv,
                isSelected = selectedTab == "live",
                onClick = { onTabSelected("live") },
                modifier = Modifier.weight(1f)
            )

            // Voice Rooms (Tab 3)
            NavIcon(
                label = "Room",
                iconSelected = Icons.Filled.People,
                iconUnselected = Icons.Outlined.People,
                isSelected = selectedTab == "rooms",
                onClick = { onTabSelected("rooms") },
                modifier = Modifier.weight(1f)
            )

            // Messages chat unread status (Tab 4)
            Box(modifier = Modifier.weight(1f)) {
                NavIcon(
                    label = "Chats",
                    iconSelected = Icons.Filled.Chat,
                    iconUnselected = Icons.Outlined.Chat,
                    isSelected = selectedTab == "messages",
                    onClick = { onTabSelected("messages") },
                    modifier = Modifier.fillMaxWidth()
                )
                // Overlaid red notification count "2" badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 16.dp, top = 2.dp)
                        .size(16.dp)
                        .background(AccentNeonPink, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("2", color = Color(0xFF0F0B20), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Account Me page (Tab 5)
            NavIcon(
                label = "Me",
                iconSelected = Icons.Filled.AccountCircle,
                iconUnselected = Icons.Outlined.AccountCircle,
                isSelected = selectedTab == "profile",
                onClick = { onTabSelected("profile") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun NavIcon(
    label: String,
    iconSelected: ImageVector,
    iconUnselected: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (isSelected) AccentNeonPink else SoftGreyText
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (isSelected) iconSelected else iconUnselected,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// ==========================================
// TAB 1: EXPLORE / MOMENTS FEED
// ==========================================
@Composable
fun ExploreFeedScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Banner Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(AccentNeonPink, CardSurface)
                    )
                )
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Box(
                    modifier = Modifier
                        .background(AccentGold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("HOT PICKS", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Explore Live Talents 🌟", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 20.sp)
                Text("Watch authentic streams and match with friends globally.", color = SoftGreyText, fontSize = 11.sp)
            }
        }

        Text("Trending Moments", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 18.sp)

        // Moments mock list
        listOf(
            Triple("GentleOrchid", "Singing live for the next 2 hours! Support my ruby goals 💎", "https://picsum.photos/400/300"),
            Triple("SingerBaishakhi", "Thank you, fans, for sending beautiful stars and roses!", "https://picsum.photos/401/301"),
            Triple("PrettyPrincess", "A fantastic session today! PK starts at 9 PM BST.", "https://picsum.photos/402/302")
        ).forEach { moment ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AccentNeonPink)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(moment.first, color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Just now", color = SoftGreyText, fontSize = 10.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(moment.second, color = Color(0xFF0F0B20), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CosmicDarkBg)
                    ) {
                        Text(
                            "Moments Preview Asset",
                            color = SoftGreyText,
                            fontSize = 11.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 2: LIVE STREAM GRID VIEW (MATCHES SCREENSHOT 7)
// ==========================================
@Composable
fun LiveScreen(
    viewModel: TikkoViewModel,
    onJoinRoom: (String) -> Unit,
    onStartStreamClick: () -> Unit
) {
    val rooms by viewModel.activeRooms.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf("Live") } // "Live", "Follow"

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Sub-Tab Switcher Row: "Live", "Follow"
            Row(
                modifier = Modifier
                    .width(160.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardSurface)
                    .padding(3.dp)
            ) {
                listOf("Live", "Follow").forEach { tab ->
                    val isTabSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isTabSelected) Color(0xFF0F0B20) else Color.Transparent)
                            .clickable { selectedTab = tab }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            color = if (isTabSelected) Color.Black else SoftGreyText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == "Follow") {
                // Empty state matching Screenshot 9
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(CardSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💚", fontSize = 42.sp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("No Users Followed Yet", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Follow streamers during live chat to get alerts instantly.", color = SoftGreyText, fontSize = 11.sp)
                }
            } else {
                // Top Gamers Row (Matches Light Green Header representation in screenshot 7)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F261D)),
                    border = BorderStroke(1.dp, Color(0xFF1E5136)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("👑 ", fontSize = 14.sp)
                            Text("Top Gamers Today", color = Color(0xFF26D07C), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                Pair("R", Color.Magenta),
                                Pair("S", Color.Yellow),
                                Pair("G", Color.Cyan)
                            ).forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(tag.second, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(tag.first, color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Purple Recho Queen Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF5E17EB), Color(0xFFFF258F))
                            )
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("👑 ", fontSize = 20.sp)
                        Column {
                            Text("Recho Queen Championship 🏆", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Win over 1,000,000 rubies rewards every 3 days!", color = SoftGreyText, fontSize = 9.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Grid lists
                val videoRooms = rooms.filter { it.type == "Video Live" }
                if (videoRooms.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No Video Live Streams Active\nClick below to launch yours!", color = SoftGreyText, textAlign = TextAlign.Center)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(videoRooms, key = { it.id }) { room ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clickable { onJoinRoom(room.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = CardSurface)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    // Colored gradient mock live background
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(Color(0xFF4C2A75), CardSurface)
                                                )
                                            )
                                    )

                                    // Content
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(AccentNeonPink, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text("Live", color = Color(0xFF0F0B20), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text("📍 ${room.tag}", color = SoftGreyText, fontSize = 9.sp)
                                        }

                                        Column {
                                            Text(room.ownerName, color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 13.sp)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .background(GrassGreen, CircleShape)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("${room.viewerCount} Viewers", color = SoftGreyText, fontSize = 9.sp)
                                            }
                                        }
                                    }
                                    // Golden chest model watermark if PK active
                                    if (room.pkStreamerId != null) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp)
                                                .background(AccentGold, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("⚔️ PK", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Go Live action bar at bottom middle
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            Button(
                onClick = onStartStreamClick,
                colors = ButtonDefaults.buttonColors(containerColor = GrassGreen),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .height(48.dp)
                    .width(180.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AddCircle,
                        contentDescription = null,
                        tint = Color(0xFF0F0B20),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Live Now", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        }
    }
}

// ==========================================
// TAB 3: ROOMS LIST TAB (MATCHES SCREENSHOT 10)
// ==========================================
@Composable
fun RoomsTabScreen(
    viewModel: TikkoViewModel,
    onJoinRoom: (String) -> Unit,
    onCreateRoomClick: () -> Unit
) {
    val rooms by viewModel.activeRooms.collectAsStateWithLifecycle()
    val chatRooms = rooms.filter { it.type != "Video Live" }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Sub tabs top bar matches screenshot 10
            Row(
                modifier = Modifier
                    .width(160.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardSurface)
                    .align(Alignment.CenterHorizontally)
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0F0B20))
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Room", color = CosmicDarkBg, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Follow", color = Color(0xFF0F0B20), fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Top Stars Banner panel
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF33091F)),
                border = BorderStroke(1.dp, Color(0xFF6C123E)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐ ", fontSize = 14.sp)
                        Text("Top Stars Rooms", color = AccentNeonPink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("A", "K", "D").forEach { initial ->
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .background(AccentGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initial, color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Recho Queen Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF8E05C2), Color(0xFF3E065F))
                        )
                    )
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👑 ", fontSize = 20.sp)
                    Column {
                        Text("Top Voice Host Guild Stream", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Hosts sharing positive vibes win gold multipliers!", color = SoftGreyText, fontSize = 9.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Room item listings
            if (chatRooms.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No Party/Voice Rooms are Active.\nClick below to create yours!", color = SoftGreyText, textAlign = TextAlign.Center)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(chatRooms) { room ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onJoinRoom(room.id) },
                            colors = CardDefaults.cardColors(containerColor = CardSurface),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF0F0B20).copy(alpha = 0.05f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Room Profile Icon Left
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AccentNeonBlue.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🎙️", fontSize = 24.sp)
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Middle detail Text
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = room.title,
                                            color = Color(0xFF0F0B20),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("🇧🇩", fontSize = 12.sp) // Bangladesh flag
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .background(AccentNeonPinKWithAlpha(), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(room.type, color = Color(0xFF0F0B20), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Host: ${room.ownerName}", color = SoftGreyText, fontSize = 10.sp)
                                    }
                                }

                                // Signal metrics on right
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(".|| ${room.viewerCount * 3 + 12}", color = GrassGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Active", color = SoftGreyText, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Create Room + Tooltip bubble prompt matches Screenshot 10
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tooltip bubble
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AccentGold)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    "Time-limited Offer 47:39",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onCreateRoomClick,
                colors = ButtonDefaults.buttonColors(containerColor = GrassGreen),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .height(48.dp)
                    .width(180.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = Color(0xFF0F0B20)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create Room", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        }
    }
}

private fun AccentNeonPinKWithAlpha() = AccentNeonPink.copy(alpha = 0.3f)

// ==========================================
// TAB 4: MESSAGE LISTS SCREEN (MATCHES SCREENSHOT 13)
// ==========================================
@Composable
fun MessageListScreen(
    viewModel: TikkoViewModel,
    onSelectUser: (String) -> Unit
) {
    val users by viewModel.allUsers.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Header panel matches screenshot 13
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Messages",
                    color = Color(0xFF0F0B20),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Filled.SupportAgent, contentDescription = "Operator Support", tint = Color(0xFF0F0B20))
                    }
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Filled.NotificationsNone, contentDescription = "Bell", tint = Color(0xFF0F0B20))
                    }
                }
            }

            // Message Items matching Screenshot 13
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Pre-populated realistic chats matching the pictures
                item {
                    MessageRowItem(
                        senderName = "HonestHills 🌭🍵",
                        lastMsg = "Hope u r having a good day",
                        time = "23:09",
                        unreadCount = 1,
                        isOnline = false,
                        onClick = {
                            val target = users.find { it.name.contains("Honest", ignoreCase = true) } ?: users.firstOrNull()
                            if (target != null) onSelectUser(target.id)
                        }
                    )
                }
                item {
                    MessageRowItem(
                        senderName = "Reecha",
                        lastMsg = "[Picture]",
                        time = "23:09",
                        unreadCount = 1,
                        isOnline = true,
                        onClick = {
                            val target = users.find { it.name.contains("Reecha", ignoreCase = true) } ?: users.firstOrNull()
                            if (target != null) onSelectUser(target.id)
                        }
                    )
                }
                item {
                    MessageRowItem(
                        senderName = "Tikko BD Official Moderator",
                        lastMsg = "Welcome! Stay safe, buy certified rubies only.",
                        time = "21:40",
                        unreadCount = 0,
                        isOnline = true,
                        onClick = {
                            val target = users.firstOrNull()
                            if (target != null) onSelectUser(target.id)
                        }
                    )
                }
            }
        }

        // Floating Gold treasure chest with countdown overlay
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, top = 100.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(0.7f)),
                border = BorderStroke(1.dp, AccentGold),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🎁", fontSize = 24.sp)
                    Text("02:34", color = AccentGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MessageRowItem(
    senderName: String,
    lastMsg: String,
    time: String,
    unreadCount: Int,
    isOnline: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(AccentNeonPink.copy(0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(senderName.take(1).uppercase(), color = AccentNeonPink, fontWeight = FontWeight.Bold)
                }
                if (isOnline) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(GrassGreen, CircleShape)
                            .border(1.5.dp, CosmicDarkBg, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = senderName,
                    color = Color(0xFF0F0B20),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lastMsg,
                    color = if (unreadCount > 0) Color(0xFF0F0B20) else SoftGreyText,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(text = time, color = SoftGreyText, fontSize = 10.sp)
                if (unreadCount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(AccentNeonPink, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$unreadCount",
                            color = Color(0xFF0F0B20),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 5: ME PROFILE & INTERACTION SCREEN (MATCHES SCREENSHOTS 11 & 12)
// ==========================================
@Composable
fun ProfileScreen(
    viewModel: TikkoViewModel,
    onOpenWallet: () -> Unit,
    onOpenSubScreen: (String) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (currentUser == null) return

        // Upper section matches screenshot 12
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Live Space >",
                color = AccentNeonBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onOpenSubScreen("level") }
            )
        }

        // User info Card with edit options
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    // Profile custom light green/mint box container
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F9F2)) // Light Mint Green
                            .border(2.dp, AccentNeonPink, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🐪", fontSize = 32.sp) // Camel avatar from Screenshot 12
                    }
                    // Corner Pencil edit icon
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(AccentNeonPink, CircleShape)
                            .border(1.dp, Color(0xFF0F0B20), CircleShape)
                            .align(Alignment.TopEnd)
                            .clickable { onOpenSubScreen("settings") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Filled.Edit, contentDescription = null, tint = Color(0xFF0F0B20), modifier = Modifier.size(10.dp))
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentUser!!.name.ifBlank { "GentleOrchid" },
                            color = Color(0xFF0F0B20),
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Male symbol age badge indicator
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(AccentNeonBlue)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("♂ 26", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "ID: ${currentUser!!.id}", color = SoftGreyText, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF420D1A), RoundedCornerShape(4.dp))
                                .border(1.dp, AccentNeonPink, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🇧🇩", fontSize = 8.sp)
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("BGD", color = Color(0xFF0F0B20), fontSize = 8.sp)
                            }
                        }
                    }
                }
            }
        }

        // Two Rubies vs Coins balance cards (Screenshot 12)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: My Ruby
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD4AF37)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onOpenWallet() },
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("My Ruby", color = CosmicDarkBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("💎 ", fontSize = 14.sp)
                            Text("${currentUser!!.coins}", color = CosmicDarkBg, fontWeight = FontWeight.Black, fontSize = 22.sp)
                        }
                    }
                    // Top Offer Tag
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(AccentNeonPink, RoundedCornerShape(bottomStart = 8.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("+40% Offer", color = Color(0xFF0F0B20), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            // Card 2: My Coin
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E5136)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onOpenWallet() },
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("My Coin", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐ ", fontSize = 14.sp)
                        Text("${currentUser!!.diamonds}", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 22.sp)
                    }
                }
            }
        }

        // MY REWARDS - Check-in & Tasks Matches Screenshot 11 & 12
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header with countdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Check in Rewards", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("23:47:33", color = AccentNeonPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Days checklist
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(
                        Pair("Day 1", true),
                        Pair("Day 2", false),
                        Pair("Day 3", false),
                        Pair("Day 4", false),
                        Pair("Day 5", false)
                    ).forEach { day ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (day.second) GrassGreen else CosmicDarkBg)
                                    .border(1.dp, AccentGold.copy(0.3f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day.second) {
                                    Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = Color(0xFF0F0B20))
                                } else {
                                    Text("+3", color = AccentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(day.first, color = SoftGreyText, fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        // Task rewards panel matches pictures 11 & 12
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Task Rewards", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("89d 23:47:29", color = SoftGreyText, fontSize = 10.sp)
                    }

                    Text(
                        text = "$0/$108 >",
                        color = GrassGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable { onOpenSubScreen("invite") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Task 1
                TaskRowItem(
                    title = "Make 1 video call",
                    reward = "Get $0.1",
                    progress = "Pending",
                    onAction = {}
                )
                Spacer(modifier = Modifier.height(10.dp))
                // Task 2
                TaskRowItem(
                    title = "Watch Live for 10 mins",
                    reward = "Get $0.1",
                    progress = "0/10",
                    onAction = {}
                )
                Spacer(modifier = Modifier.height(10.dp))
                // Task 3
                TaskRowItem(
                    title = "Check in on Day 2",
                    reward = "Get $0.1",
                    progress = "Locked",
                    onAction = {}
                )
            }
        }

        // Main Navigation rows matches Screenshot 11
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                ListItem(
                    headlineContent = { Text("Noble Level", color = Color(0xFF0F0B20), fontSize = 14.sp) },
                    supportingContent = { Text("Claim rewards & Noble badges", color = SoftGreyText, fontSize = 11.sp) },
                    leadingContent = { Icon(imageVector = Icons.Filled.MilitaryTech, contentDescription = null, tint = AccentGold) },
                    trailingContent = { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onOpenSubScreen("level") }
                )
                Divider(color = Color(0xFF0F0B20).copy(0.05f))

                ListItem(
                    headlineContent = { Text("Tikko Agent Community", color = Color(0xFF0F0B20), fontSize = 14.sp) },
                    supportingContent = { Text("Bind now to get host income commissions", color = SoftGreyText, fontSize = 11.sp) },
                    leadingContent = { Icon(imageVector = Icons.Filled.BusinessCenter, contentDescription = null, tint = AccentNeonBlue) },
                    trailingContent = { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onOpenSubScreen("agent") }
                )
                Divider(color = Color(0xFF0F0B20).copy(0.05f))

                ListItem(
                    headlineContent = { Text("Invite, Get $108", color = Color(0xFF0F0B20), fontSize = 14.sp, fontWeight = FontWeight.Bold) },
                    supportingContent = { Text("Refer active members to secure bonus cash", color = AccentGold, fontSize = 11.sp) },
                    leadingContent = { Icon(imageVector = Icons.Filled.CardGiftcard, contentDescription = null, tint = AccentNeonPink) },
                    trailingContent = { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onOpenSubScreen("invite") }
                )
                Divider(color = Color(0xFF0F0B20).copy(0.05f))

                ListItem(
                    headlineContent = { Text("Settings & Languages", color = Color(0xFF0F0B20), fontSize = 14.sp) },
                    leadingContent = { Icon(imageVector = Icons.Filled.Settings, contentDescription = null, tint = SoftGreyText) },
                    trailingContent = { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onOpenSubScreen("settings") }
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun TaskRowItem(
    title: String,
    reward: String,
    progress: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color(0xFF0F0B20), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            if (progress.contains("/")) {
                // Progress slider bar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { 0f },
                        color = GrassGreen,
                        trackColor = CosmicDarkBg,
                        modifier = Modifier
                            .width(80.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(progress, color = SoftGreyText, fontSize = 9.sp)
                }
            } else {
                Text( "Status: $progress", color = SoftGreyText, fontSize = 10.sp)
            }
        }

        Button(
            onClick = onAction,
            colors = ButtonDefaults.buttonColors(containerColor = if (progress == "Locked") CardSurface else GrassGreen),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
            modifier = Modifier.height(30.dp)
        ) {
            Text(reward, color = Color(0xFF0F0B20), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================================
// SUB-SCREEN 1: WALLET RECHARGE RUBY (MATCHES SCREENSHOTS 24, 25, 26)
// ==========================================================
@Composable
fun WalletSubScreen(
    viewModel: TikkoViewModel,
    onBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    var walletTab by remember { mutableStateOf("Google") } // "Google", "More", "Seller"
    var acceptTerms by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
    ) {
        // App bar top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F0B20))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Recho Ruby Top-up", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        // Sub categories selectors matches Screenshot 25/26
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(CardSurface)
                .padding(3.dp)
        ) {
            listOf("Google", "More", "Seller").forEach { tab ->
                val tabActive = walletTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (tabActive) AccentNeonPink else Color.Transparent)
                        .clickable { walletTab = tab }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = Color(0xFF0F0B20),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Timer badge Matches Image 25/26
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Your Balance: ${currentUser?.coins ?: 405} Rubies 💎", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Box(
                modifier = Modifier
                    .background(AccentNeonPink, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text("Special Offer! 23:46:28", color = Color(0xFF0F0B20), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Content layout matching active tabs
        Box(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            when (walletTab) {
                "Google" -> {
                    // Google in-app purchases in BDT (Bangladesh Taka) Matches Image 26
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val packages = listOf(
                            Pair(4500, "BDT 150.00"),
                            Pair(16200, "BDT 420.00"),
                            Pair(58500, "BDT 1,400.00"),
                            Pair(182250, "BDT 4,300.00"),
                            Pair(630000, "BDT 14,000.00")
                        )
                        items(packages) { pack ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSurface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.rechargeCoins(pack.first, 150.0, "Google Play Store")
                                    },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("💎 ${pack.first} Rubies", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("+15% Extra Star Bonus", color = AccentGold, fontSize = 9.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(AccentNeonBlue, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(pack.second, color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                "More" -> {
                    // USDT/EPay prices in USD matches Image 25
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val packages = listOf(
                            Pair(159000, "$30.00"),
                            Pair(550000, "$100.00"),
                            Pair(1710000, "$300.00"),
                            Pair(3540000, "$600.00")
                        )
                        items(packages) { pack ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSurface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.rechargeCoins(pack.first, 30.0, "Crypto USDT")
                                    },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .background(AccentNeonPink, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text("+22% OFFER", color = Color(0xFF0F0B20), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("💎 ${pack.first}", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(GrassGreen, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(pack.second, color = Color(0xFF0F0B20), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                "Seller" -> {
                    // Certified Bangladesh Merchant list matches Image 24
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val sellers = listOf(
                            Triple("Trust Arman Shop", "Level 21", "Just Sold 🔥"),
                            Triple("ALONE OFFICIAL SELLER", "Level 34", "Just Sold 🔥"),
                            Triple("ALONE AGENT RECH", "Level 42", "Active 🟢"),
                            Triple("কয়েন রিচ স্টার", "Level 10", "Partner 🌟")
                        )
                        sellers.forEach { seller ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSurface),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(AccentGold.copy(0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("🤵", fontSize = 18.sp)
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(seller.first, color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("🇧🇩", fontSize = 12.sp)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(seller.second, color = AccentGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(seller.third, color = GrassGreen, fontSize = 10.sp)
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { /* Launch whatsapp/chat links */ },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentNeonPink),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Chat", color = Color(0xFF0F0B20), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "1. For secure transactions, please make sure you trade with certified sellers to get cheaper rubies.\n" +
                                    "2. Please ask the seller to initiate the transfer first, then complete payment.",
                            color = SoftGreyText,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }

        // Terms Checkbox matches images 24/25/26
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = acceptTerms,
                onCheckedChange = { acceptTerms = it },
                colors = CheckboxDefaults.colors(checkedColor = AccentNeonPink, uncheckedColor = SoftGreyText)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("I agree to the Terms of Service and Ruby Purchase Agreement", color = SoftGreyText, fontSize = 10.sp)
        }
    }
}


// ==========================================
// SUB-SCREEN 1.5: PREMIUM VEHICLE & COLLAR STORE (MATCHES IMAGES 19, 20)
// ==========================================
@Composable
fun StoreSubScreen(
    viewModel: TikkoViewModel,
    onBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("Coins Shop") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
    ) {
        // Custom header bar (Matches Screenshot 19)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF0F0B20)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "Tikko Noble Store",
                    color = Color(0xFF0F0B20),
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
                Text(
                    text = "Equip exclusive supercar rides & dynamic frames",
                    color = SoftGreyText,
                    fontSize = 10.sp
                )
            }
        }
        
        // Two-part tab header bar matches Screenshot 19 style structure
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CardSurface)
                .padding(3.dp)
        ) {
            listOf("Coins Shop", "SVIP Only").forEach { tab ->
                val isSelected = activeTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) AccentNeonPink else Color.Transparent)
                        .clickable { activeTab = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (isSelected) Color(0xFF0F0B20) else SoftGreyText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
        
        // Main items catalog pane
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            
            if (activeTab == "Coins Shop") {
                // Intro banner info (Matches item banner inside Screenshot 20)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16102A)),
                    border = BorderStroke(1.dp, Color(0xFFFF2D55).copy(0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🏎️", fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Supercar Noble Rides", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Show up with legendary entry animation effects in voice party rooms!", color = SoftGreyText, fontSize = 9.sp)
                        }
                    }
                }
                
                // Items grid representation
                val coinItems = listOf(
                    Triple("Fire Dragon Ride", "80,000 Coins / 1 Day", "🐉"),
                    Triple("Dark Cyber Supercar", "100,000 Coins / 1 Day", "🏎️"),
                    Triple("Gold Lamborghini", "120,000 Coins / 1 Day", "🚗"),
                    Triple("Gilded Diamond Throne", "150,000 Coins / 1 Day", "👑")
                )
                
                coinItems.forEach { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, Color(0xFF0F0B20).copy(0.06f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CosmicDarkBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.third, fontSize = 32.sp)
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.first, color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("💎", fontSize = 10.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(item.second, color = AccentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            Button(
                                onClick = {
                                    val cost = when (item.first) {
                                        "Fire Dragon Ride" -> 80000
                                        "Dark Cyber Supercar" -> 100000
                                        "Gold Lamborghini" -> 120000
                                        else -> 150000
                                    }
                                    if ((currentUser?.coins ?: 0) >= cost) {
                                        viewModel.spendCoins(cost)
                                        Toast.makeText(context, "${item.first} purchased & automatically equipped! 🚀🏎️", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "Insufficient Coins balance! Please recharge gems.", Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentNeonPink),
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Rent", color = Color(0xFF0F0B20), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // SVIP Exclusive Items matches screenshot 19
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF26191A)),
                    border = BorderStroke(1.dp, Color(0xFFE5A93B).copy(0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🛡️", fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SVIP Nobles & Dynamic Badges", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Claim high prestige status colors and customized voice bubbles!", color = SoftGreyText, fontSize = 9.sp)
                        }
                    }
                }
                
                val svipItems = listOf(
                    Triple("Elite ID '123XXXX'", "36,000 Diamonds / 15 Days", "🆔"),
                    Triple("Royal ID '7777777'", "50,000 Diamonds / 30 Days", "🆔"),
                    Triple("Blazing Halo Frame", "240 Diamonds / 1 Day", "😇"),
                    Triple("VIP Crimson Shield Status", "500 Diamonds / 7 Days", "🛡️")
                )
                
                svipItems.forEach { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, Color(0xFF0F0B20).copy(0.06f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CosmicDarkBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.third, fontSize = 32.sp)
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.first, color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("⭐", fontSize = 10.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(item.second, color = AccentNeonBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            Button(
                                onClick = {
                                    val cost = when (item.first) {
                                        "Elite ID '123XXXX'" -> 36000
                                        "Royal ID '7777777'" -> 50000
                                        "Blazing Halo Frame" -> 240
                                        else -> 500
                                    }
                                    if ((currentUser?.diamonds ?: 0) >= cost) {
                                        viewModel.spendDiamonds(cost)
                                        Toast.makeText(context, "${item.first} SVIP Badge Activated! 🛡️😇", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "Insufficient Diamonds/Coins balance! Go back and exchange/recharge.", Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCC8800)),
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Rent", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
        
        // Floating balance panel at bottom matches Screenshot 20
        Surface(
            color = CardSurface,
            border = BorderStroke(1.dp, Color(0xFF0F0B20).copy(0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("My Current Balance", color = SoftGreyText, fontSize = 11.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💎 ${currentUser?.coins ?: 405}", color = AccentGold, fontWeight = FontWeight.Black, fontSize = 15.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("⭐ ${currentUser?.diamonds ?: 230}", color = AccentNeonBlue, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                }
                
                Button(
                    onClick = {
                        onBack()
                        // Opens recharge wallet by simulating click or toast
                        Toast.makeText(context, "Recharge tab opened under top coins pill! 💎", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentNeonPink),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Get Coins", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

// ==========================================
// SUB-SCREEN 1.6: FACE PHOTO VERIFICATION SCANNER (MATCHES SCREENSHOT 13)
// ==========================================
@Composable
fun FaceVerificationSubScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isScanning by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }
    var resultText by remember { mutableStateOf<String?>(null) }
    
    // Scan animation block
    LaunchedEffect(isScanning) {
        if (isScanning) {
            scanProgress = 0f
            while (scanProgress < 1.0f) {
                delay(70)
                scanProgress += 0.05f
            }
            isScanning = false
            resultText = "Verified"
            Toast.makeText(context, "Face Verification approved! Verification Level Upgraded to Elite Host! 🛡️🥳", Toast.LENGTH_LONG).show()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
    ) {
        // Custom header bar (Matches Screenshot 13)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF0F0B20)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Face Verification Check",
                color = Color(0xFF0F0B20),
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }
        
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            
            // Scanner graphic camera box
            Box(
                modifier = Modifier
                    .size(170.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .border(2.dp, if (resultText == "Verified") GrassGreen else AccentNeonPink, RoundedCornerShape(30.dp))
                    .background(CardSurface),
                contentAlignment = Alignment.Center
            ) {
                if (isScanning) {
                    // Scanning line sweep animation representation
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📸", fontSize = 54.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Reading Facial Biometrics...", color = AccentNeonPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = scanProgress,
                            color = AccentNeonPink,
                            trackColor = Color(0xFF0F0B20).copy(0.2f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp, end = 24.dp, top = 8.dp)
                        )
                    }
                } else if (resultText == "Verified") {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("✅", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Elite Verification Passed!", color = GrassGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("👤", fontSize = 70.sp, color = SoftGreyText)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Scan Ready", color = SoftGreyText, fontSize = 11.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Description paragraph matches Screenshot 13 info
            Text(
                text = "To guarantee the safety & authenticity of our live streams, all hosts and VIP streamers are required to submit a real-time front facing verification match. This photo will not be shared publicly.",
                color = SoftGreyText,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Photo requirements specification matches photo grid inside Screenshot 13
            Text(
                text = "GUIDELINES & EXAMPLES",
                color = Color(0xFF0F0B20),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(10.dp))
            
            // Guidelines Grid (Matches layout in image 13)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Correct case
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSurface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(GrassGreen.copy(0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🟢", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Clear Front Photo", color = Color(0xFF0F0B20), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Head is centered, details are fully visible, good lighting.", color = SoftGreyText, fontSize = 10.sp)
                    }
                }
                
                // Dark background case
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSurface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.Red.copy(0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("❌", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Dark or Blurry Background", color = Color(0xFF0F0B20), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Fails checks if shadows completely cover eyes and neck.", color = SoftGreyText, fontSize = 10.sp)
                    }
                }
                
                // Side facial profile case
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSurface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.Red.copy(0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("❌", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Side Views are NOT Allowed", color = Color(0xFF0F0B20), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Ensure both ears and cheeks are in view directly of screen.", color = SoftGreyText, fontSize = 10.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(30.dp))
            
            // Scanner launch action buttons matches screenshot 13
            Button(
                onClick = { isScanning = true },
                colors = ButtonDefaults.buttonColors(containerColor = AccentNeonPink),
                shape = RoundedCornerShape(24.dp),
                enabled = !isScanning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (isScanning) "SCANNING CAMERA..." else "START FACIAL CAMERA SCAN",
                    color = Color(0xFF0F0B20),
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(10.dp))
            
            Button(
                onClick = {
                    Toast.makeText(context, "Opening secure system photo selector...", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CardSurface),
                shape = RoundedCornerShape(24.dp),
                enabled = !isScanning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Upload Photo from Gallery", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
@Composable
fun LevelSubScreen(
    viewModel: TikkoViewModel,
    onBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F0B20))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Vip Privileges / Noble Level", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        // Upper card showing progression slider matches image 19/20
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Ruby Level: Lv.${currentUser?.level ?: 0}",
                    color = Color(0xFF0F0B20),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Top up 1,000 more rubies to reach the next level",
                    color = AccentGold,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { 0.2f },
                    color = AccentNeonPink,
                    trackColor = CosmicDarkBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("0", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Last Month Top-up", color = SoftGreyText, fontSize = 10.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("0", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("This Month Top-up", color = SoftGreyText, fontSize = 10.sp)
                    }
                }
            }
        }

        // VIP Privileges description Row
        Text(
            text = "VIP Privileges & Badges",
            color = Color(0xFF0F0B20),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Privileges carousel/cards row matches Screenshot 21
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val privileges = listOf(
                Pair("Send gifts", "👑 Send stunning visual effects inside rooms"),
                Pair("Create party room", "🔒 Unlock multi-mic audio party rooms"),
                Pair("Open camera", "📹 Open webcam filters inside streaming")
            )
            items(privileges) { priv ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .width(180.dp)
                        .padding(bottom = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AccentNeonPink.copy(0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🛡️", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(priv.first, color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(priv.second, color = SoftGreyText, fontSize = 10.sp, lineHeight = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Level Requirements specifications table Matches Image 21
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Noble Level Requirements", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)

                listOf(
                    Pair("Lv.1", "1,000 Rubies Total Top-up"),
                    Pair("Lv.2", "2,000 Rubies Total Top-up"),
                    Pair("Lv.3", "5,000 Rubies Total Top-up"),
                    Pair("Lv.5", "10,000 Rubies Total Top-up"),
                    Pair("Lv.10", "100,000 Rubies Total Top-up")
                ).forEach { req ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(AccentNeonPink, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(req.first, color = Color(0xFF0F0B20), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(req.second, color = Color(0xFF0F0B20), fontSize = 12.sp)
                    }
                    Divider(color = Color(0xFF0F0B20).copy(0.04f))
                }
            }
        }
    }
}

// ==========================================
// SUB-SCREEN 3: AGENT REGISTRATION BINDING (MATCHES SCREENSHOT 22)
// ==========================================
@Composable
fun AgentSubScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F0B20))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("My Agent Portal", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        // Bind now green-yellow button matches Screenshot 22
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C241D)),
            border = BorderStroke(1.dp, Color(0xFF1E5C44)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Join Authorized Agency Network", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                // Hourglass countdown timer
                Text("⏳ Binding Window Closes in: 00:46:17", color = AccentGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { /* Bind dialog trigger */ },
                    colors = ButtonDefaults.buttonColors(containerColor = GrassGreen),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text("Bind Agency Now", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Stepped system flow illustration details matches Screenshot 22
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Agency Commission Benefits", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)

                Text(
                    text = "If any Host or Sub-Agent you invite earns social streaming ruby tips in rooms, you instantly acquire high percentage commission benefits directly to your withdrawable wallet.",
                    color = SoftGreyText,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )

                // Responsibilities
                Text("Agent Responsibilities", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = "You are strictly responsible for managing your hosts & sub-agents, providing guidance & 24/7 training to help them grow and succeed securely on the platform.",
                    color = SoftGreyText,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {},
            colors = ButtonDefaults.buttonColors(containerColor = AccentNeonPink),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(240.dp)
                .height(48.dp)
        ) {
            Text("Apply to be Authorized Agent", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==========================================
// SUB-SCREEN 4: INTVITE & GET COAL REWARDS (MATCHES IMAGE 16)
// ==========================================
@Composable
fun InviteSubScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F0B20))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Invite Friends & Earn", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        // Green Money stack poster banner matches Image 16
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF2E8B57), Color(0xFFEFD334))
                    )
                )
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column {
                Text("Invite a Friend, Get $108", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 20.sp)
                Text("Your referral link generates real withdrawable usd payouts!", color = CosmicDarkBg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Steps guideline list
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("How to Get Your Payouts", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)

                listOf(
                    Triple("1", "Tap Invite User to share invite code or link", "📲"),
                    Triple("2", "Invitees complete simple tasks in 90 days", "🤝"),
                    Triple("3", "Instantly receive up to $108 per referral", "💵")
                ).forEach { step ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(AccentNeonPink, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(step.first, color = Color(0xFF0F0B20), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(step.second, color = SoftGreyText, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Text(step.third, fontSize = 16.sp)
                    }
                    Divider(color = Color(0xFF0F0B20).copy(0.04f))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Task incentives matches Invitees Tasks Screenshot 16
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Invitee Game Task Rewards", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)

                listOf(
                    Pair("Win 1K rubies in Wild Rush game", "$0.10"),
                    Pair("Win 100K rubies in Wild Rush", "$1.80"),
                    Pair("Win 10,000K rubies in Wild Rush", "$15.60"),
                    Pair("Win 100K rubies in Wild Roulette", "$1.80")
                ).forEach { task ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎮 ", fontSize = 14.sp)
                            Text(task.first, color = Color(0xFF0F0B20), fontSize = 11.sp)
                        }
                        Text(task.second, color = GrassGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Divider(color = Color(0xFF0F0B20).copy(0.04f))
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {},
            colors = ButtonDefaults.buttonColors(containerColor = GrassGreen),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(220.dp)
                .height(48.dp)
        ) {
            Text("+ Invite User Now", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==========================================
// SUB-SCREEN 5: APP SETTINGS (MATCHES SCREENSHOT 17)
// ==========================================
@Composable
fun SettingsSubScreen(
    viewModel: TikkoViewModel,
    onBack: () -> Unit,
    onOpenSubScreen: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F0B20))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Settings", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        // Tikko Gallery settings Matches Screenshot 5 & Screenshot 3
        Text(
            text = "My Photo Profiles",
            color = SoftGreyText,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column {
                ListItem(
                    headlineContent = { Text("My Photos Gallery", color = Color(0xFF0F0B20), fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    supportingContent = { Text("Pick photos that show the true you", color = SoftGreyText, fontSize = 10.sp) },
                    leadingContent = { Icon(imageVector = Icons.Filled.PhotoLibrary, contentDescription = null, tint = AccentNeonPink) },
                    trailingContent = { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onOpenSubScreen("photos") }
                )
                Divider(color = Color(0xFF0F0B20).copy(0.08f))
                ListItem(
                    headlineContent = { Text("Room Topic Photo", color = Color(0xFF0F0B20), fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    supportingContent = { Text("Upload photos showing room topic (Screenshot 3)", color = SoftGreyText, fontSize = 10.sp) },
                    leadingContent = { Icon(imageVector = Icons.Filled.AddAPhoto, contentDescription = null, tint = AccentNeonBlue) },
                    trailingContent = { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onOpenSubScreen("room_photo") }
                )
                Divider(color = Color(0xFF0F0B20).copy(0.08f))
                ListItem(
                    headlineContent = { Text("Face Verification Check", color = Color(0xFF0F0B20), fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    supportingContent = { Text("Scan camera biometrics to pass host checks (Screenshot 13)", color = SoftGreyText, fontSize = 10.sp) },
                    leadingContent = { Icon(imageVector = Icons.Filled.Face, contentDescription = null, tint = AccentGold) },
                    trailingContent = { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.clickable { onOpenSubScreen("face_verification") }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Accounts settings row matches Image 18
        Text(
            text = "Linked Accounts",
            color = SoftGreyText,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column {
                ListItem(
                    headlineContent = { Text("Google Link", color = Color(0xFF0F0B20), fontSize = 13.sp) },
                    supportingContent = { Text("Linked successfully", color = GrassGreen, fontSize = 10.sp) },
                    leadingContent = { Text(" G ", fontWeight = FontWeight.Black, color = AccentNeonPink) },
                    trailingContent = { Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null, tint = GrassGreen) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
                Divider(color = Color(0xFF0F0B20).copy(0.08f))
                ListItem(
                    headlineContent = { Text("Phone Number Link", color = Color(0xFF0F0B20), fontSize = 13.sp) },
                    leadingContent = { Icon(imageVector = Icons.Filled.Phone, contentDescription = null, tint = SoftGreyText) },
                    trailingContent = { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
            }
        }

        // Other options matches Image 17
        Text(
            text = "Other Options",
            color = SoftGreyText,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column {
                val menus = listOf(
                    Pair("App Language", "English"),
                    Pair("Block List", "0 accounts"),
                    Pair("Privacy Policy", ""),
                    Pair("User Agreement", ""),
                    Pair("Version", "1.4.1"),
                    Pair("Rate Tikko Recho", "Excellent"),
                    Pair("Clear Cache", "25.5M")
                )
                menus.forEach { menu ->
                    ListItem(
                        headlineContent = { Text(menu.first, color = Color(0xFF0F0B20), fontSize = 13.sp) },
                        trailingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (menu.second.isNotEmpty()) {
                                    Text(menu.second, color = SoftGreyText, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText)
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable {}
                    )
                    Divider(color = Color(0xFF0F0B20).copy(0.08f))
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Log out button matches Image 17
        Button(
            onClick = {
                viewModel.logoutCurrentUser()
                onBack()
            },
            colors = ButtonDefaults.buttonColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, Color(0xFF0F0B20).copy(0.1f)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(48.dp)
        ) {
            Text("Log Out", color = AccentNeonPink, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==========================================
// SCREEN 2: ACTIVE LIVE STREAM & VOICE PARTY ROOM (MATCHES SCREENSHOTS 1, 4, 8)
// ==========================================
@Composable
fun RoomScreen(
    viewModel: TikkoViewModel,
    roomId: String,
    onLeaveRoom: () -> Unit
) {
    val room by viewModel.currentRoom.collectAsStateWithLifecycle()
    val guests by viewModel.currentRoomGuests.collectAsStateWithLifecycle()
    val messages by viewModel.currentRoomMessages.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var showGiftSheet by remember { mutableStateOf(false) }
    var chatText by remember { mutableStateOf("") }
    var activeGiftTypeAnimation by remember { mutableStateOf<String?>(null) }
    
    // Seat action bottom states matching Screenshots 1, 2, and 3
    var selectedRoomGuestPreview by remember { mutableStateOf<RoomGuest?>(null) }
    var showSeatActionsSheet by remember { mutableStateOf(false) }
    var showMiniChatDialog by remember { mutableStateOf(false) }
    var miniChatText by remember { mutableStateOf("") }

    LaunchedEffect(activeGiftTypeAnimation) {
        if (activeGiftTypeAnimation != null) {
            delay(3500)
            activeGiftTypeAnimation = null
        }
    }

    if (room == null) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
    ) {
        if (room!!.type == "Video Live") {
            // Simulated gorgeous video background feeds representing the girl from Screenshot 1 & 8
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF3B1E54), CosmicDarkBg)
                        )
                    )
                }

                // Abstract stylish silhouette representing streamed video
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.05f)
                        .background(Color(0xFF0F0B20))
                )

                Image(
                    imageVector = Icons.Filled.MovieCreation,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.08f)
                        .padding(48.dp)
                )

                // Bottom safety guidance warning overlay matches screens 1 & 8
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 220.dp, start = 16.dp, end = 60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(0.6f))
                        .border(1.dp, AccentGold.copy(0.4f), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Safety Notice: Vulgar, violent, pornographic and illegal actions are strictly prohibited 24/7. Accounts violating safety laws are banned immediately.",
                        color = AccentGold,
                        fontSize = 9.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Room content controls list
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 10.dp)
        ) {
            // Header Top Actions Area Matches Screenshot 1/4/8
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left avatar info card
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(0.5f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(AccentNeonPink, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(room!!.ownerName.take(1).uppercase(), color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(room!!.ownerName, color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(imageVector = Icons.Filled.Verified, contentDescription = null, tint = AccentNeonBlue, modifier = Modifier.size(10.dp))
                        }
                        Text("ID: ${room!!.ownerId.take(8)}", color = SoftGreyText, fontSize = 8.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    // Pink plus join button matches screenshot 1
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(AccentNeonPink, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = Color(0xFF0F0B20), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Right actions (Viewer avatars count + exit)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("👁️ ${room!!.viewerCount}", color = Color(0xFF0F0B20), fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    IconButton(
                        onClick = onLeaveRoom,
                        modifier = Modifier
                            .size(32.dp)
                            .background(AccentNeonPink, CircleShape)
                    ) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Exit Room", tint = Color(0xFF0F0B20), modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Purple Bengali Ribbon scrolling banner (Screenshot 4)
            if (room!!.type == "Voice Chat" || room!!.type == "Audio Live") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF5E17EB), Color(0xFFFF258F))
                            )
                        )
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "গিফটিং কয়েন কিনতে নিচে ওয়ালেটে যান! এজেন্টদের সাথে যোগাযোগ করুন 🌟",
                        color = Color(0xFF0F0B20),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Active Voice Seat multi boards matches Screenshot 4
            if (room!!.type == "Voice Chat" || room!!.type == "Audio Live") {
                Spacer(modifier = Modifier.height(10.dp))
                VoiceRoomMicBoard(
                    guests = guests,
                    onGuestClick = { slotIndex ->
                        val currentSeat = guests.find { it.slotIndex == slotIndex }
                        if (currentSeat?.userId == null) {
                            viewModel.claimGuestMicSeat(slotIndex)
                        } else {
                            selectedRoomGuestPreview = currentSeat
                        }
                    },
                    currentUserId = currentUser?.id ?: ""
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // OVERLAID RIGHT ACTIONS BAR matches images 1/4/8
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Chats listing content bottom left
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .height(140.dp)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .background(Color.Black.copy(0.3f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("GentleOrchid entered the room 💚", color = AccentNeonBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    items(messages) { msg ->
                        ChatMessageBubble(msg = msg)
                    }
                }

                // Sideways action pills matches screenshots (Chest, Coupon, Rush battle)
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Coupon button badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEA3A00))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text("Coupon +40%", color = Color(0xFF0F0B20), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }

                    // Countdown Chest timer
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(0.6f))
                            .border(1.dp, AccentGold, RoundedCornerShape(8.dp))
                            .padding(6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎁", fontSize = 16.sp)
                            Text("00:56", color = AccentGold, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Battle crown banner
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFEA3A00), Color(0xFFEF9800))
                                )
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Battle 1M 👑", color = CosmicDarkBg, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Controller Bottom Row inputs (Screen 1/4/8)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Chat input bar
                OutlinedTextField(
                    value = chatText,
                    onValueChange = { chatText = it },
                    placeholder = { Text("মন্তব্য করুন...", color = Color.Gray, fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentNeonPink,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color(0xFF0F0B20),
                        unfocusedTextColor = Color(0xFF0F0B20),
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("room_message_input"),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (chatText.isNotBlank()) {
                                    viewModel.sendRoomMessage(chatText)
                                    chatText = ""
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = AccentNeonPink)
                        }
                    }
                )

                Spacer(modifier = Modifier.width(10.dp))

                // Microphone state mute pill
                IconButton(
                    onClick = {},
                    modifier = Modifier
                        .size(42.dp)
                        .background(CardSurface, CircleShape)
                ) {
                    Icon(imageVector = Icons.Filled.Mic, contentDescription = null, tint = Color(0xFF0F0B20), modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Gifts bottom sheet launcher matches Screenshots
                IconButton(
                    onClick = { showGiftSheet = true },
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(AccentNeonPink, AccentGold)
                            ), CircleShape
                        )
                ) {
                    Icon(imageVector = Icons.Filled.CardGiftcard, contentDescription = "Gifting", tint = Color(0xFF0F0B20))
                }
            }
        }

        // DYNAMIC GIFT FLYING ANIMATIONS OVERLAY (Triggered on gifting!)
        if (activeGiftTypeAnimation != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Flying sparkling elements
                    Text("🌟 💕 ✨ 🎁 ✨ 💕 🌟", fontSize = 28.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Gift Celebration Active! 🎉",
                        color = AccentGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // VIRTUAL GIFTS BOTTOM SHEET DIALOG (PIXEL PERFECT SCREENSHOTS 2/3/5)
        if (showGiftSheet) {
            VirtualGiftsBottomSheet(
                currentUser = currentUser,
                onDismiss = { showGiftSheet = false },
                onSendGift = { giftId, price, name, icon ->
                    viewModel.sendGift(giftId, room!!.ownerId) { success ->
                        if (success) {
                            activeGiftTypeAnimation = "Sparkle"
                            showGiftSheet = false
                        }
                    }
                },
                onOpenRechargeTopup = {
                    showGiftSheet = false
                    // Triggers wallet subscreen recharge from within stream room
                }
            )
        }

        // ==========================================
        // OVERLAY 1: IN-ROOM GUEST PROFILE PREVIEW CARD (MATCHES SCREENSHOT 2)
        // ==========================================
        if (selectedRoomGuestPreview != null && !showSeatActionsSheet && !showMiniChatDialog) {
            val guest = selectedRoomGuestPreview!!
            val context = LocalContext.current
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(0.4f))
                    .clickable { selectedRoomGuestPreview = null },
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1530)),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    border = BorderStroke(1.dp, Color(0xFFCC8800).copy(0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {} // block click propagation
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Drag handle line
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .background(Color(0xFF0F0B20).copy(0.2f), RoundedCornerShape(2.dp))
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Avatar overlay layout with green pulsing dot and plus green badge
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF258F))
                                    .border(2.dp, Color(0xFFFFD700), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (guest.userName ?: "U").take(1).uppercase(),
                                    color = Color(0xFF0F0B20),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            // Active status badge
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(Color(0xFF26D07C), CircleShape)
                                    .border(1.5.dp, Color(0xFF1E1530), CircleShape)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // User name
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = guest.userName ?: "Tikko Guest",
                                color = Color(0xFF0F0B20),
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            // Level badge indicator
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFCC8800), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Lv.16", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Details row: Country / Gender age badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Gender Age pill
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF007AFF), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("♂ 22", color = Color(0xFF0F0B20), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            
                            // Country flag tag
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF0F0B20).copy(0.1f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("🇧🇩 BGD", color = Color(0xFF0F0B20), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            
                            // ID details tag
                            Text(
                                text = "ID: ${guest.userId?.take(8) ?: "5422895"}",
                                color = SoftGreyText,
                                fontSize = 11.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        // Action buttons row (Options, Gift, Message Chat)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Option three dots button
                            IconButton(
                                onClick = { showSeatActionsSheet = true },
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0xFF0F0B20).copy(0.08f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreHoriz,
                                    contentDescription = "Options",
                                    tint = Color(0xFF0F0B20)
                                )
                            }
                            
                            // Gift box shortcut button
                            Button(
                                onClick = {
                                    showGiftSheet = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2D55)),
                                shape = RoundedCornerShape(24.dp),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.CardGiftcard,
                                        contentDescription = "Gift",
                                        tint = Color(0xFF0F0B20),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Send Gift", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                            
                            // Direct Chat Bubble icon
                            IconButton(
                                onClick = { showMiniChatDialog = true },
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0xFF26D07C), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Chat,
                                    contentDescription = "Chat",
                                    tint = Color.Black
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Seat actions: Leave Seat button (if myself) or seat details
                        val currentU = currentUser
                        if (currentU != null && guest.userId == currentU.id) {
                            Button(
                                onClick = {
                                    viewModel.leaveGuestMicSeat(guest.slotIndex)
                                    selectedRoomGuestPreview = null
                                    android.widget.Toast.makeText(context, "You left the microphone seat!", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F0B20).copy(0.12f)),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                            ) {
                                Text("Leave Seat", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                text = "Currently sitting on Seat Slot ${guest.slotIndex}",
                                color = SoftGreyText,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // OVERLAY 2: SEAT ACTION SHEET DIALOG (MATCHES SCREENSHOT 1)
        // ==========================================
        if (showSeatActionsSheet && selectedRoomGuestPreview != null) {
            val guest = selectedRoomGuestPreview!!
            val context = LocalContext.current
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(0.6f))
                    .clickable { showSeatActionsSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0B20)), // White sheet matches screenshot 1
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Actions for ${guest.userName ?: "Guest"}",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp)
                        )
                        
                        // Options menu items matches Screenshot 1 list
                        ListItem(
                            headlineContent = { Text("Reply", color = Color.Black, fontWeight = FontWeight.Bold) },
                            leadingContent = { Icon(imageVector = Icons.Filled.Send, contentDescription = null, tint = Color.Gray) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                showSeatActionsSheet = false
                                showMiniChatDialog = true
                            }
                        )
                        Divider(color = Color.LightGray.copy(0.5f))
                        
                        ListItem(
                            headlineContent = { Text("Follow", color = Color.Black, fontWeight = FontWeight.Bold) },
                            leadingContent = { Icon(imageVector = Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFD700)) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                showSeatActionsSheet = false
                                android.widget.Toast.makeText(context, "You are now following ${guest.userName}!", android.widget.Toast.LENGTH_LONG).show()
                            }
                        )
                        Divider(color = Color.LightGray.copy(0.5f))
                        
                        ListItem(
                            headlineContent = { Text("Report User", color = Color.Black, fontWeight = FontWeight.Bold) },
                            leadingContent = { Icon(imageVector = Icons.Filled.Warning, contentDescription = null, tint = Color.Red) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                showSeatActionsSheet = false
                                android.widget.Toast.makeText(context, "Thank you! ${guest.userName} has been reported successfully.", android.widget.Toast.LENGTH_LONG).show()
                            }
                        )
                        Divider(color = Color.LightGray.copy(0.5f))
                        
                        ListItem(
                            headlineContent = { Text("Block", color = Color.Black, fontWeight = FontWeight.Bold) },
                            leadingContent = { Icon(imageVector = Icons.Filled.Block, contentDescription = null, tint = Color.Red) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                showSeatActionsSheet = false
                                selectedRoomGuestPreview = null
                                android.widget.Toast.makeText(context, "${guest.userName} has been blocked!", android.widget.Toast.LENGTH_LONG).show()
                            }
                        )
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Button(
                            onClick = { showSeatActionsSheet = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF2F2F7)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancel", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ==========================================
        // OVERLAY 3: DIRECT MINI-CHAT DIALOG POPUP (MATCHES SCREENSHOT 3)
        // ==========================================
        if (showMiniChatDialog && selectedRoomGuestPreview != null) {
            val guest = selectedRoomGuestPreview!!
            val context = LocalContext.current
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(0.5f))
                    .clickable { showMiniChatDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0B20)), // White dialogue card matches screenshot 3
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.LightGray),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(380.dp)
                        .clickable(enabled = false) {}
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Title header bar matches screenshot 3
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF2F2F7))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { showMiniChatDialog = false },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.Black
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(6.dp))
                            
                            // Avatar preview
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(Color(0xFFFF258F), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (guest.userName ?: "U").take(1).uppercase(),
                                    color = Color(0xFF0F0B20),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = guest.userName ?: "ONLY RED TIGER",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    // online status bullet
                                    Box(modifier = Modifier.size(6.dp).background(Color(0xFF26D07C), CircleShape))
                                }
                                Text("Online | BGD", color = Color.Gray, fontSize = 8.sp)
                            }
                        }
                        
                        // Message body chat content pane
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Friend default starter message matches Screenshot 3
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Start)
                                    .background(Color(0xFFF2F2F7), RoundedCornerShape(bottomEnd = 12.dp, topStart = 12.dp, topEnd = 12.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "Hey standard buddy! Nice meeting you in Tikko Recho group! Click below to send a special surprise 🌹",
                                    color = Color.Black,
                                    fontSize = 11.sp
                                )
                            }
                            
                            // My message state if we typed something
                            if (miniChatText.isNotEmpty() && miniChatText == "Sent!") {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .background(Color(0xFF26D07C).copy(0.25f), RoundedCornerShape(bottomStart = 12.dp, topStart = 12.dp, topEnd = 12.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "Hello! Let's follow each other and join voice chat! 🎙️🧡",
                                        color = Color.Black,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                        
                        Divider(color = Color.LightGray.copy(0.4f))
                        
                        // Bottom text input box (Matches screenshot 3 style)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = if (miniChatText == "Sent!") "" else miniChatText,
                                onValueChange = { miniChatText = it },
                                placeholder = { Text("Type something...", fontSize = 11.sp, color = Color.Gray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    focusedContainerColor = Color(0xFFF2F2F7),
                                    unfocusedContainerColor = Color(0xFFF2F2F7),
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            if (miniChatText.isNotBlank()) {
                                                miniChatText = "Sent!"
                                                android.widget.Toast.makeText(context, "Direct message sent!", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Send",
                                            tint = Color(0xFFFF258F),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            )
                        }
                        
                        // Attachment row matches icon list inside Chat (Screenshot 3 footer):
                        // contains option dots, image attachment, gift shortcut, video call
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF2F2F7))
                                .padding(vertical = 4.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                // Three dots option
                                Icon(imageVector = Icons.Filled.MoreVert, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp).clickable {})
                                // Photo attachment
                                Icon(imageVector = Icons.Filled.Image, contentDescription = "Gallery image", tint = Color.Gray, modifier = Modifier.size(18.dp).clickable {
                                    android.widget.Toast.makeText(context, "Gallery opened!", android.widget.Toast.LENGTH_SHORT).show()
                                })
                                // Gift launcher
                                Icon(imageVector = Icons.Filled.CardGiftcard, contentDescription = "Gifts store", tint = Color(0xFFFF2D55), modifier = Modifier.size(18.dp).clickable {
                                    showMiniChatDialog = false
                                    showGiftSheet = true
                                })
                            }
                            
                            // Video / Voice Call launcher badge button
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF26D07C))
                                    .clickable {
                                        android.widget.Toast.makeText(context, "Initiating Private Video Call...", android.widget.Toast.LENGTH_LONG).show()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Filled.Videocam, contentDescription = null, tint = Color.Black, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Call", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// VOICE CHAT PARTY ROOM MICROPHONE GRID (MATCHES SCREENSHOT 4)
// ==========================================
@Composable
fun VoiceRoomMicBoard(
    guests: List<RoomGuest>,
    onGuestClick: (Int) -> Unit,
    currentUserId: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AccordionGoldOutlineWithAlpha()),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header room details matches screenshot 4
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎙️ ", fontSize = 14.sp)
                    Text("Multi-Mic Seat Board (11422851)", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .background(AccentNeonPink, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("ONLINE", color = Color(0xFF0F0B20), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            // 15 user mic seats (3 rows of 5) matches Screenshot 4
            val columnCount = 5
            val totalSeatsCount = 15

            for (row in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (col in 0 until columnCount) {
                        val seatIndex = row * columnCount + col + 1
                        val activeGuest = guests.find { it.slotIndex == seatIndex }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onGuestClick(seatIndex) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (activeGuest != null) Color(0xFFC71585) else CosmicDarkBg)
                                    .border(
                                        width = if (activeGuest?.userId == currentUserId) 2.dp else 1.dp,
                                        color = if (activeGuest?.userId == currentUserId) AccentGold else Color(0xFF0F0B20).copy(0.12f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (activeGuest != null) {
                                    Text(
                                        text = (activeGuest.userName ?: "U").take(1).uppercase(),
                                        color = Color(0xFF0F0B20),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.MicNone,
                                        contentDescription = "Empty mic seat",
                                        tint = SoftGreyText.copy(0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = activeGuest?.userName ?: "Seat $seatIndex",
                                color = if (activeGuest != null) Color(0xFF0F0B20) else SoftGreyText,
                                fontSize = 8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun AccordionGoldOutlineWithAlpha() = AccentGold.copy(0.2f)

@Composable
fun ChatMessageBubble(msg: ChatMessage) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.0.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(0.40f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${msg.senderName}: ",
                    color = AccentNeonPink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = msg.message,
                    color = Color(0xFF0F0B20),
                    fontSize = 11.sp
                )
            }
        }
    }
}

// ==========================================
// VIRTUAL GIFTS BOTTOM SHEET (PIXEL PERFECT SCREENSHOTS 2/3/5)
// ==========================================
@Composable
fun VirtualGiftsBottomSheet(
    currentUser: User?,
    onDismiss: () -> Unit,
    onSendGift: (String, Int, String, String) -> Unit,
    onOpenRechargeTopup: () -> Unit
) {
    var selectedGiftIdx by remember { mutableStateOf(0) }
    var selectedQtyPill by remember { mutableStateOf("1") } // "1", "9", "19", "99"

    val giftList = listOf(
        GiftPack("gift_lucky_flower", "Lucky Flower", 77, "🌸"),
        GiftPack("gift_lucky_star", "Lucky Star", 177, "⭐"),
        GiftPack("gift_lucky_r", "Lucky R", 777, "🛍️"),
        GiftPack("gift_lucky_love", "Lucky Love", 1777, "💖"),
        GiftPack("gift_kiss", "Kiss", 1999, "💋"),
        GiftPack("gift_heart", "Heart", 5999, "💘"),
        GiftPack("gift_rose", "Rose", 19999, "🌹"),
        GiftPack("gift_love_lock", "Love Lock", 199999, "🔒")
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
            .background(CardSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 12.dp)
        ) {
            // Upper prize banner Matches Screenshot 2/3/5
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2C1E12))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Win 1K rubies in total from lucky gifts... 🏆",
                    color = AccentGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("0/1,000", color = Color(0xFF0F0B20), fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Grid of gifts
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                items(giftList.size) { index ->
                    val isSelected = selectedGiftIdx == index
                    val item = giftList[index]
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFF330D26) else CosmicDarkBg),
                        border = BorderStroke(1.5.dp, if (isSelected) AccentNeonPink else Color.Transparent),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedGiftIdx = index }
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(item.icon, fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.name,
                                color = Color(0xFF0F0B20),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${item.rubies} Rubies",
                                color = AccentGold,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom action row matches Screenshot 2/5
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ruby Balance
                Row(
                    modifier = Modifier.clickable { onOpenRechargeTopup() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💎 ", fontSize = 12.sp)
                    Text("251 Rubies", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SoftGreyText, modifier = Modifier.size(14.dp))
                }

                // Quantity pills
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("1", "9", "19", "99").forEach { qty ->
                        val qtyActive = selectedQtyPill == qty
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (qtyActive) AccentNeonPink else CosmicDarkBg)
                                .clickable { selectedQtyPill = qty }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(qty, color = Color(0xFF0F0B20), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Send Button
                Button(
                    onClick = {
                        val activeGift = giftList[selectedGiftIdx]
                        onSendGift("gift_crown", activeGift.rubies, activeGift.name, activeGift.icon)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GrassGreen),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Send", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.Filled.Send, contentDescription = null, tint = Color(0xFF0F0B20), modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
    }
}

data class GiftPack(
    val id: String,
    val name: String,
    val rubies: Int,
    val icon: String
)

// ==========================================
// PRIVATE MESSAGE CHAT ROOM LAYOUT (MATCHES SCREENSHOT 13/14)
// ==========================================
@Composable
fun PrivateChatScreen(
    viewModel: TikkoViewModel,
    chatUserId: String,
    onBack: () -> Unit
) {
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val receiver = users.find { it.id == chatUserId } ?: users.firstOrNull()
    val chatMessages by viewModel.privateMessages.collectAsStateWithLifecycle()
    var textInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
    ) {
        // Chat Header with profile target details Matches Screenshot 14
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .background(CardSurface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F0B20))
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(AccentNeonPink)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(receiver?.name ?: "Reecha", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Bangladesh (UID: ${receiver?.id?.take(8) ?: "12114388"})", color = SoftGreyText, fontSize = 10.sp)
            }
        }

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chatMessages) { msg ->
                val isMe = msg.senderId == "user_me"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMe) AccentNeonPink else CardSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.widthIn(max = 240.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(msg.message, color = Color(0xFF0F0B20), fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Message Input bottom matches Screenshot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("বার্তা পাঠান...", color = Color.Gray, fontSize = 13.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentNeonPink,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color(0xFF0F0B20),
                    unfocusedTextColor = Color(0xFF0F0B20)
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (textInput.isNotBlank()) {
                        viewModel.sendPrivateMessage(chatUserId, textInput)
                        textInput = ""
                    }
                },
                modifier = Modifier
                    .size(40.dp)
                    .background(AccentNeonPink, CircleShape)
            ) {
                Icon(imageVector = Icons.Filled.Send, contentDescription = "Send", tint = Color(0xFF0F0B20))
            }
        }
    }
}

// ==========================================
// FORM DIALOG: CREATE ROOM (AUDIO / VIDEO)
// ==========================================
@Composable
fun StartStreamDialog(
    viewModel: TikkoViewModel,
    onDismiss: () -> Unit,
    onCreated: (String) -> Unit
) {
    var title by remember { mutableStateOf("Welcome to My Social Room! 🌟") }
    var selectedType by remember { mutableStateOf("Voice Chat") } // "Video Live", "Voice Chat", "Audio Live"
    var selectedTag by remember { mutableStateOf("Chat") } // "Chat", "Music", "PK", "Trending"
    var passwordInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Stream Setup Portal", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Room/Stream Title") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color(0xFF0F0B20), unfocusedTextColor = Color(0xFF0F0B20)),
                    modifier = Modifier.fillMaxWidth()
                )

                // Select Type Box
                Text("Select Stream Type", color = SoftGreyText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Voice Chat", "Video Live").forEach { type ->
                        val isSel = selectedType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) AccentNeonPink else CardSurface)
                                .clickable { selectedType = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(type, color = Color(0xFF0F0B20), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Password Lock box
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Passcode PIN (Leave blank for public)") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color(0xFF0F0B20), unfocusedTextColor = Color(0xFF0F0B20)),
                    placeholder = { Text("e.g., 1234") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.startNewStream(title, selectedType, passwordInput) { roomId ->
                        onCreated(roomId)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GrassGreen)
            ) {
                Text("Go Live NOW 🚀")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AccentNeonPink)
            }
        },
        containerColor = CardSurface
    )
}

// ==========================================
// SCREEN 5: MY PHOTOS (MATCHES SCREENSHOT 5)
// ==========================================
@Composable
fun MyPhotosScreen(
    viewModel: TikkoViewModel,
    onBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    
    val photoOptions = listOf(
        Pair("https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&q=80&w=200", true), // Passed
        Pair("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&q=80&w=200", true), // Passed
        Pair("https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&q=80&w=200", false) // Failed
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("My Photos", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 20.sp)
        }

        // Subtitle Tip box matches Screenshot 5
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            border = BorderStroke(1.dp, Color(0xFFFEF3C7)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💡", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pick one that shows the true you",
                    color = Color(0xFFD97706),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Dashed Upload Placeholder Box matches Screenshot 5
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color.Gray.copy(0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clickable {
                    // Simulate uploading a new phot
                }
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color.Gray.copy(0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = Color.Gray, fontSize = 32.sp, fontWeight = FontWeight.Normal)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Upload photo", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Photo Verification Status", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(10.dp))

        // Grid of 3 boys/men photos with status verification badges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            photoOptions.forEach { option ->
                val imageUrl = option.first
                val isApproved = option.second
                val isSelected = currentUser?.avatar == imageUrl

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            if (isApproved) {
                                viewModel.updateProfile(
                                    name = currentUser?.name ?: "Md Ridhoy",
                                    bio = currentUser?.bio ?: "Live streamer in Tikko BD! 🇧🇩",
                                    gender = currentUser?.gender ?: "Male"
                                )
                                // Save avatar via coroutine launch
                                scope.launch {
                                    val user = viewModel.currentUser.value
                                    if (user != null) {
                                        viewModel.updateProfileAvatar(imageUrl)
                                    }
                                }
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) AccentNeonPink else Color.Gray.copy(0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Status Badge aligned bottom right matches Screenshot 5
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .size(20.dp)
                                .background(
                                    color = if (isApproved) Color(0xFF34C759) else Color(0xFFFF3B30),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isApproved) Icons.Filled.Check else Icons.Filled.Close,
                                contentDescription = null,
                                tint = Color(0xFF0F0B20),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isApproved) "Passed" else "Violated",
                        color = if (isApproved) Color(0xFF34C759) else Color(0xFFFF3B30),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// SCREEN 6: ROOM PHOTO (MATCHES SCREENSHOT 3)
// ==========================================
@Composable
fun RoomPhotoScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Room Photo", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 20.sp)
        }

        // Bulb Tips Box matches Screenshot 3
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            border = BorderStroke(1.dp, Color(0xFFFEF3C7)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("💡", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Please upload a photo showing room topic",
                    color = Color(0xFFD97706),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Big dashed upload region representing Screenshot 3
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color.Gray.copy(0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clickable {
                    // Simulate upload success
                }
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color.Gray.copy(0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = Color.Gray, fontSize = 36.sp, fontWeight = FontWeight.Normal)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Upload Room Topic Illustration", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
    }
}

// ==========================================
// START LIVE PREVIEW WITH COVER (MATCHES SCREENSHOT 6)
// ==========================================
@Composable
fun StartLivePreviewScreen(
    viewModel: TikkoViewModel,
    onClose: () -> Unit,
    onCreated: (String) -> Unit
) {
    var title by remember { mutableStateOf("Welcome to My Voice Lounge! 🇧🇩🎙️") }
    var selectedType by remember { mutableStateOf("Voice Chat") } // "Voice Chat", "Video Live", "Audio Live"
    var passcodePIN by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicDarkBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Setup Live Broadcast", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 18.sp)
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(32.dp)
                    .background(Color.Black.copy(0.1f), CircleShape)
            ) {
                Icon(imageVector = Icons.Filled.Close, contentDescription = "Close", tint = Color.Black, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Horizontal visual elements representing Screenshot 6
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left side cover placeholder matches Screenshot 6
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .height(130.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray.copy(0.1f))
                    .border(1.dp, Color.Gray.copy(0.3f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("+", color = Color.Gray, fontSize = 28.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Please upload a live photo first",
                            color = Color(0xFF0F0B20),
                            fontSize = 7.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Right side properties
            Column(
                modifier = Modifier.weight(2f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("My Broadcast Topic ✎") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color.Black,
                        unfocusedLabelColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = passcodePIN,
                    onValueChange = { passcodePIN = it },
                    label = { Text("Lobby Mode Passcode (Optional)") },
                    placeholder = { Text("Blank for public lobby") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color.Black,
                        unfocusedLabelColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Select broadcaster format
        Text("Select Live Format Channel", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Voice Chat", "Video Live", "Audio Live").forEach { type ->
                val isSel = selectedType == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) AccentNeonPink else CardSurface)
                        .clickable { selectedType = type }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type,
                        color = if (isSel) Color(0xFF0F0B20) else Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Wish Gift trigger card matches Screenshot 6
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0))
                    )
                )
                .padding(vertical = 12.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🎁 Live & Call Wish Gift Mode Enabled", color = Color(0xFF0F0B20), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("Setup Wish >", color = AccentGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Big launch shiny green Start Live button matches Screenshot 6
        Button(
            onClick = {
                viewModel.startNewStream(title, selectedType, passcodePIN) { newId ->
                    onCreated(newId)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = GrassGreen),
            shape = RoundedCornerShape(30.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.VideoCameraFront, contentDescription = null, tint = Color(0xFF0F0B20))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start Live Broadcast", color = Color(0xFF0F0B20), fontWeight = FontWeight.Black, fontSize = 15.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun GmailLoginScreen(
    viewModel: TikkoViewModel,
    modifier: Modifier = Modifier
) {
    var isSignUpMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var passwordVisible by remember { mutableStateOf(false) }
    
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        // Google "G" logo simulation
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(Color(0xFFF3F4F6), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "G",
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = Color(0xFF4285F4)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = if (isSignUpMode) "Create your Tikko Account" else "Sign in",
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF202124),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(6.dp))
        
        Text(
            text = "to continue to Tikko BD Live Platform",
            fontSize = 14.sp,
            color = Color(0xFF5F6368),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Alerts
        if (errorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2F2)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Error,
                        contentDescription = null,
                        tint = Color(0xFFE02424),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFF9B1C1C),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        
        if (successMessage != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEDFDF5)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF057A55),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = successMessage!!,
                        color = Color(0xFF03543F),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        if (isSignUpMode) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Person, contentDescription = null, tint = Color(0xFF5F6368))
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = Color(0xFF1A73E8),
                    unfocusedBorderColor = Color(0xFFDADCE0),
                    focusedLabelColor = Color(0xFF1A73E8)
                )
            )
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Select Gender",
                    fontSize = 12.sp,
                    color = Color(0xFF5F6368),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("Male", "Female", "Other").forEach { option ->
                        val isSelected = gender == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .background(
                                    color = if (isSelected) Color(0xFFE8F0FE) else Color.White,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFF1A73E8) else Color(0xFFDADCE0),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { gender = option },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) Color(0xFF1A73E8) else Color(0xFF3C4043)
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = email,
            onValueChange = { 
                email = it 
                errorMessage = null
            },
            label = { Text("Gmail or Phone") },
            placeholder = { Text("username@gmail.com") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Email, contentDescription = null, tint = Color(0xFF5F6368))
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = Color(0xFF1A73E8),
                unfocusedBorderColor = Color(0xFFDADCE0),
                focusedLabelColor = Color(0xFF1A73E8)
            )
        )

        OutlinedTextField(
            value = password,
            onValueChange = { 
                password = it 
                errorMessage = null
            },
            label = { Text("Enter your password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF5F6368))
            },
            trailingIcon = {
                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = "Toggle password visibility", tint = Color(0xFF5F6368))
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedBorderColor = Color(0xFF1A73E8),
                unfocusedBorderColor = Color(0xFFDADCE0),
                focusedLabelColor = Color(0xFF1A73E8)
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { 
                    isSignUpMode = !isSignUpMode
                    errorMessage = null
                    successMessage = null
                }
            ) {
                Text(
                    text = if (isSignUpMode) "Already have account? Sign in" else "Create account",
                    color = Color(0xFF1A73E8),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Button(
                onClick = {
                    val emailStr = email.trim()
                    val pwdStr = password.trim()
                    
                    if (emailStr.isEmpty()) {
                        errorMessage = "Email address cannot be empty!"
                        return@Button
                    }
                    if (!emailStr.contains("@")) {
                        errorMessage = "Please enter a valid Gmail address!"
                        return@Button
                    }
                    if (pwdStr.isEmpty()) {
                        errorMessage = "Password cannot be empty!"
                        return@Button
                    }
                    if (pwdStr.length < 5) {
                        errorMessage = "Password must be at least 5 characters!"
                        return@Button
                    }
                    
                    if (isSignUpMode) {
                        if (name.trim().isEmpty()) {
                            errorMessage = "Full Name is required for registration!"
                            return@Button
                        }
                        viewModel.registerUser(
                            email = emailStr,
                            passwordKey = pwdStr,
                            name = name,
                            gender = gender,
                            onResult = { success, msg ->
                                if (success) {
                                    successMessage = msg
                                    errorMessage = null
                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                                } else {
                                    errorMessage = msg
                                    successMessage = null
                                }
                            }
                        )
                    } else {
                        viewModel.loginWithEmail(
                            email = emailStr,
                            passwordKey = pwdStr,
                            onResult = { success, msg ->
                                if (success) {
                                    successMessage = msg
                                    errorMessage = null
                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                                } else {
                                    errorMessage = msg
                                    successMessage = null
                                }
                            }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8)),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .width(100.dp)
                    .height(38.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = if (isSignUpMode) "Register" else "Next",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Divider(color = Color(0xFFE0DADF).copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
            border = BorderStroke(1.dp, Color(0xFFE0DADF)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Demo Seed Accounts (Click to Pre-fill):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3C4043),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            email = "mdridhoy938@gmail.com"
                            password = "123456"
                            isSignUpMode = false
                        }
                        .background(Color.White, RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFE8F0FE), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("MR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A73E8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Md Ridhoy (Host Administrator)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF202124))
                        Text("Email: mdridhoy938@gmail.com  |  Pass: 123456", fontSize = 10.sp, color = Color(0xFF5F6368))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            email = "rifa@gmail.com"
                            password = "rifa123"
                            isSignUpMode = false
                        }
                        .background(Color.White, RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFFCE8E6), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("R", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC5221F))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Rifa (Verified Streamer)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF202124))
                        Text("Email: rifa@gmail.com  |  Pass: rifa123", fontSize = 10.sp, color = Color(0xFF5F6368))
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}
