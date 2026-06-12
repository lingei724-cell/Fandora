package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.roundToInt
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isLightMode by remember { mutableStateOf(false) }
            MyApplicationTheme(darkTheme = !isLightMode) {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_scaffold"),
                    containerColor = if (isLightMode) Color(0xFFFAF8FD) else Color(0xFF0D071C)
                ) { innerPadding ->
                    // Render app content full-screen directly so it is completely clear on screen
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        FandoraAppContent(
                            isLightMode = isLightMode,
                            onThemeToggle = { isLightMode = !isLightMode }
                        )
                    }
                }
            }
        }
    }
}

// Data Classes Representative of K-POP Support and Activities
data class RewardTier(
    val amount: String,
    val reward: String
)

data class SupportProject(
    val id: Int,
    val title: String,
    val artist: String,
    val organizer: String,
    val currentAmount: Int,
    val targetAmount: Int,
    val daysLeft: String,
    val category: String,
    val categoryEmoji: String,
    val progress: Float, // Calculated dynamic state
    val rewards: List<RewardTier> = emptyList()
)

data class ChatBotMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val citation: String? = null
)

data class LiveEventMarker(
    val id: Int,
    val title: String,
    val emoji: String,
    val organizer: String,
    val locationName: String,
    val crowdStatus: String, // "Highly Crowded", "Moderate Queue", "Calm & Clear"
    val crowdColor: Color,
    val currentStock: Int,
    val totalStock: Int,
    val countdownText: String,
    val mapX: Float, // Simulated local map coordinate
    val mapY: Float,
    val details: String,
    val category: String // "Freebie", "Cupholder", "Ad"
)

// Confetti Particle Engine Model
data class ConfettiParticle(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val rotation: Float,
    val vr: Float,
    val alpha: Float = 1f
)

// Main Device Bezel and Setup Wrapper
@Composable
fun SmartphoneFrameWrapper(
    isLightMode: Boolean,
    onThemeToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val widthDp = maxWidth
        val heightDp = maxHeight

        // Physical mockup dimensions matching 375dp width & 720dp height requested
        val phoneWidth = 375.dp
        val phoneHeight = 750.dp

        // If screen is smaller than the phone dimensions, we scale it down proportionally
        val scaleFactor = remember(widthDp, heightDp) {
            val scaleX = widthDp / phoneWidth
            val scaleY = heightDp / phoneHeight
            minOf(scaleX, scaleY, 1f) * 0.95f
        }

        Box(
            modifier = Modifier
                .graphicsLayer(
                    scaleX = scaleFactor,
                    scaleY = scaleFactor,
                    transformOrigin = TransformOrigin.Center
                )
                .width(phoneWidth)
                .height(phoneHeight)
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(36.dp),
                    clip = false,
                    ambientColor = if (isLightMode) Color(0x3FFF007F) else NeonPurple,
                    spotColor = if (isLightMode) Color(0x3FF0007F) else NeonPurple
                )
                .border(
                    width = 6.dp,
                    color = if (isLightMode) Color(0xFFD5CCE3) else Color(0xFF26213A),
                    shape = RoundedCornerShape(36.dp)
                )
                .background(
                    color = if (isLightMode) Color(0xFFFAF8FD) else DarkPurpleBg,
                    shape = RoundedCornerShape(36.dp)
                )
                .clip(RoundedCornerShape(36.dp))
        ) {
            // Actual Interactive Screen content inside the bezel
            FandoraAppContent(
                isLightMode = isLightMode,
                onThemeToggle = onThemeToggle
            )

            // Realistic Device Overlays:
            // 1. Sleek Notch (Dynamic Island)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
                    .width(100.dp)
                    .height(24.dp)
                    .background(color = Color.Black, shape = RoundedCornerShape(12.dp))
                    .border(width = 1.dp, color = if (isLightMode) Color(0x334A148C) else Color(0x33A594C5), shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Small speaker slit
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(3.dp)
                            .background(Color(0xFF333333), shape = RoundedCornerShape(2.dp))
                    )
                    // Center: brand badge
                    Text(
                        text = "FANDORA+",
                        color = NeonPink,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    // Right: Small pulsing green active sensor
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(Color(0xFF00FF66), shape = CircleShape)
                    )
                }
            }

            // 2. Interactive Status Bar Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .padding(horizontal = 24.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Simulated Time
                Text(
                    text = "18:38",
                    color = if (isLightMode) Color(0xFF1E0D3D) else Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                // Right: Signal icons, Wifi, Battery
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Network Signal",
                        tint = if (isLightMode) Color(0xFF1E0D3D) else Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Wifi Active",
                        tint = if (isLightMode) Color(0xFF0096C7) else NeonCyan,
                        modifier = Modifier.size(11.dp)
                    )
                    // Battery Bar layout icon
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(9.dp)
                            .border(width = 1.dp, color = if (isLightMode) Color(0xFF1E0D3D) else Color.White, shape = RoundedCornerShape(2.dp))
                            .padding(1.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.9f)
                                .background(Color(0xFF00FF66), shape = RoundedCornerShape(1.dp))
                        )
                    }
                    Text(
                        text = "98%",
                        color = if (isLightMode) Color(0xFF1E0D3D) else Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Bottom Center Swipe Pill Indicator
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
                    .width(120.dp)
                    .height(4.dp)
                    .background(if (isLightMode) Color(0x401E0D3D) else Color(0x7FFFFFFF), shape = RoundedCornerShape(2.dp))
            )
        }
    }
}

// Active Tab categories
enum class AppTab {
    Crowdfunding, LiveMap, Chatbot
}

// Central UI Logic of Fandora+ K-POP Hub
@Composable
fun FandoraAppContent(
    isLightMode: Boolean,
    onThemeToggle: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(AppTab.Crowdfunding) }
    var currentPoints by remember { mutableIntStateOf(2500) } // User Star Points index

    // Dynamic Color system
    val appBg = if (isLightMode) Color(0xFFF7F5FC) else Color(0xFF0D071C)
    val cardBg = if (isLightMode) Color(0xFFFFFFFF) else Color(0xE6140E23)
    val textPrimary = if (isLightMode) Color(0xFF1C132E) else Color(0xFFFFFFFF)
    val textSecondary = if (isLightMode) Color(0xFF5E507E) else Color(0xFFA594C5)
    val borderCol = if (isLightMode) Color(0x1F4A148C) else Color(0x2AA594C5)
    val dividerColor = if (isLightMode) Color(0x119E00FF) else Color(0x1F9E00FF)
    val navBg = if (isLightMode) Color(0xF2F5F2F9) else Color(0xEC090514)

    // Confetti Engine Trigger items
    var confettiParticles by remember { mutableStateOf<List<ConfettiParticle>>(emptyList()) }

    // Active screen support items database
    var projectsList by remember {
        mutableStateOf(
            listOf(
                SupportProject(
                    id = 1,
                    title = "NCT 127 台北演唱會聯應集資",
                    artist = "NCT 127",
                    organizer = "NCT127_TW_UNION",
                    currentAmount = 144000,
                    targetAmount = 200000,
                    daysLeft = "剩餘 15 天",
                    category = "聯應集資",
                    categoryEmoji = "💚",
                    progress = 0.72f,
                    rewards = listOf(
                        RewardTier("$300", "獲得限量鐳射貼紙 (Limited Holographic Sticker)"),
                        RewardTier("$600", "獲得成員壓克力吊飾 (Acrylic Keyring)"),
                        RewardTier("$1200", "獲得聯應限定帆布袋 (Custom Canvas Bag) + 全套前述特典")
                    )
                ),
                SupportProject(
                    id = 2,
                    title = "在玹飯控台北場聯應",
                    artist = "NCT 127",
                    organizer = "JAEHYUN_BAR_TW",
                    currentAmount = 81900,
                    targetAmount = 90000,
                    daysLeft = "剩餘 5 天",
                    category = "生日聯應",
                    categoryEmoji = "🎂",
                    progress = 0.91f,
                    rewards = listOf(
                        RewardTier("$200", "獲得 專屬 Selfie 小卡 + 手幅組 (Photocard & Slogan)"),
                        RewardTier("$500", "獲得 設計款手機掛繩組 & 吊飾 (Phone Strap & Charm)")
                    )
                ),
                SupportProject(
                    id = 3,
                    title = "NCT 127 全員出道十週年捷運燈箱廣告",
                    artist = "NCT 127",
                    organizer = "NCT127_MEMBERS_AD",
                    currentAmount = 2500,
                    targetAmount = 5000,
                    daysLeft = "剩餘 20 天",
                    category = "捷運應援",
                    categoryEmoji = "🚇",
                    progress = 0.50f,
                    rewards = listOf(
                        RewardTier("$100", "獲得 十週年紀念信封明信片組 (Postcard Group)"),
                        RewardTier("$300", "獲得 成員限定悠遊卡貼 (Transit Card Sticker)")
                    )
                )
            )
        )
    }

    // Interactive Map markers list database
    var mapMarkers by remember {
        mutableStateOf(
            listOf(
                LiveEventMarker(
                    id = 1,
                    title = "RIIZE 元彬生日生咖 🟢",
                    emoji = "🎸",
                    organizer = "WONBIN_GLOBAL_UNION",
                    locationName = "小巨蛋周邊 網美咖啡廳",
                    crowdStatus = "擁擠中 (排隊約15分鐘)",
                    crowdColor = Color(0xFFFF3366),
                    currentStock = 120,
                    totalStock = 300,
                    countdownText = "應援中",
                    mapX = -30f,
                    mapY = 20f,
                    details = "【RIIZE 元彬生日咖啡廳 - 🎸生日特展】\n📍 地點：小巨蛋周邊 網美咖啡廳\n✨ 應援亮點：全店佈置元彬照片牆、拍貼機限定外框、點獨家特調送杯套小卡！",
                    category = "Full Cafe"
                ),
                LiveEventMarker(
                    id = 2,
                    title = "RIIZE 恩奭生日生咖 🟢",
                    emoji = "☕",
                    organizer = "EUNSEOK_BAR_TW",
                    locationName = "捷運南京復興站 5號出口",
                    crowdStatus = "人流舒適",
                    crowdColor = Color(0xFF00FF99),
                    currentStock = 180,
                    totalStock = 200,
                    countdownText = "進行中",
                    mapX = 140f,
                    mapY = -120f,
                    details = "【RIIZE 恩奭生日咖啡廳 - 🪨主題生咖】\n📍 地點：捷運南京復興站 5號出口\n✨ 應援亮點：生日佈置、獨家設計恩奭生日杯套、當日限定特製甜點。",
                    category = "Full Cafe"
                ),
                LiveEventMarker(
                    id = 3,
                    title = "元彬 & 恩奭 雙人生日應援 🔵",
                    emoji = "🎁",
                    organizer = "RIIZE_TW_UNION",
                    locationName = "小巨蛋南大門廣場（聯應攤位旁）",
                    crowdStatus = "發放中 (剩餘數量有限)",
                    crowdColor = Color(0xFFFFBB00),
                    currentStock = 50,
                    totalStock = 150,
                    countdownText = "發放中",
                    mapX = 50f,
                    mapY = 80f,
                    details = "【特別發放：紀念明信片】\n📍 地點：小巨蛋南大門廣場（聯應攤位旁）\n🎁 剩餘數量：50份\n⚠️ 領取條件：出示APP內預約條碼，一人限領一份。",
                    category = "Freebie"
                )
            )
        )
    }

    // Support Modal dialog variables
    var activeSupportProject by remember { mutableStateOf<SupportProject?>(null) }
    var activeMarkerPin by remember { mutableStateOf<LiveEventMarker?>(null) }

    // Map configuration filters
    var selectedMapCategory by remember { mutableStateOf("All") }
    var showInteractiveDirectionsToMarkerId by remember { mutableStateOf<Int?>(null) }

    // Chatbot state stream
    val chatMessages = remember {
        mutableStateListOf(
            ChatBotMessage(
                text = "您好！我是 Fandora⁺ 應援 AI 助手 🤖\n\n我已經成功加載並深度學習了官方的《NCT 127 應援手冊》與《三月 RIIZE 生日生咖公告》！\n\n您可以隨時向我提問關於聯應集資、回饋禮詳情（例如：帆布袋）、或 RIIZE 各成員（例如：元彬、恩奭）的生日咖啡廳活動與特別發放詳情。請問今天想查詢哪方面的應援資訊呢？",
                isUser = false
            )
        )
    }

    // Interactive Confetti Animation Tick loop
    LaunchedEffect(confettiParticles) {
        if (confettiParticles.isNotEmpty()) {
            while (true) {
                kotlinx.coroutines.delay(16)
                confettiParticles = confettiParticles.map { p ->
                    val nextVy = p.vy + 0.35f
                    p.copy(
                        x = p.x + p.vx,
                        y = p.y + nextVy,
                        vy = nextVy,
                        rotation = p.rotation + p.vr,
                        alpha = (p.alpha - 0.016f).coerceAtLeast(0f)
                    )
                }.filter { p -> p.alpha > 0.05f && p.y < 750f }
                if (confettiParticles.isEmpty()) break
            }
        }
    }

    // Function to trigger confetti rain
    val triggerConfettiBonus: () -> Unit = {
        val count = 45
        val newParticles = List(count) { i ->
            ConfettiParticle(
                id = Random.nextInt(),
                x = Random.nextFloat() * 375f,
                y = 50f,
                vx = (Random.nextFloat() * 6f) - 3f,
                vy = (Random.nextFloat() * -5f) - 2f,
                color = when (Random.nextInt(4)) {
                    0 -> NeonPurple
                    1 -> NeonPink
                    2 -> NeonCyan
                    else -> GlowPurple
                },
                size = (Random.nextFloat() * 10f) + 8f,
                rotation = Random.nextFloat() * 360f,
                vr = (Random.nextFloat() * 12f) - 6f
            )
        }
        confettiParticles = confettiParticles + newParticles
    }

    // Primary Container styled in Neon theme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = appBg)
            .padding(top = 8.dp, bottom = 8.dp)
    ) {
        // App top header
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                brush = Brush.linearGradient(listOf(NeonPurple, NeonPink)),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("F+", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = "Fandora+ 應援地圖",
                            color = textPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🌟 個人能量點數：", color = textSecondary, fontSize = 11.sp)
                            Text(
                                text = "${currentPoints} SP",
                                color = if (isLightMode) NeonPurple else NeonCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // Clean clickable Mode Switcher Icon on the right
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(if (isLightMode) Color(0x0C9E00FF) else Color(0x1F9E00FF), shape = CircleShape)
                        .clickable(onClick = onThemeToggle),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (isLightMode) "🌙" else "☀️", fontSize = 18.sp)
                }
            }

            HorizontalDivider(color = dividerColor, thickness = 1.dp)

            // Switch Screen area using AnimatedContent or standard tabs switching
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedTab) {
                    AppTab.Crowdfunding -> {
                        CrowdfundingScreen(
                            projects = projectsList,
                            onSupportClick = { activeSupportProject = it },
                            isLightMode = isLightMode
                        )
                    }
                    AppTab.LiveMap -> {
                        LiveMapScreen(
                            markers = mapMarkers,
                            selectedCategory = selectedMapCategory,
                            onCategoryChange = { selectedMapCategory = it },
                            onMarkerSelected = { 
                                activeMarkerPin = it 
                                showInteractiveDirectionsToMarkerId = null // Reset route
                            },
                            showRouteToId = showInteractiveDirectionsToMarkerId,
                            isLightMode = isLightMode
                        )
                    }
                    AppTab.Chatbot -> {
                        ChatScreen(
                            messages = chatMessages,
                            onSendMessage = { userText ->
                                chatMessages.add(ChatBotMessage(text = userText, isUser = true))
                                
                                val responseText: String
                                val citationText: String?
                                
                                if (userText.contains("帆布袋") || userText.contains("集資")) {
                                    responseText = "關於 NCT 127 台北演唱會聯應集資與回饋禮：\n\n如果您投入 $1200 方案（或點數等級），您將可以獲得「聯應限定帆布袋 (Custom Canvas Bag)」！\n\n此外，該方案還會贈送所有先前的回饋禮，包括：\n- $300 方案：獲得限量鐳射貼紙 (Limited Holographic Sticker)\n- $600 方案：獲得成員壓克力吊飾 (Acrylic Keyring)\n\n這是一個支持 NCT 127 台北演唱會的絕佳機會，歡迎在「熱度群募」中點擊綠色大愛心或「立即投入」來貢獻您的 SP 點數！"
                                    citationText = "🔍 資料來源：《NCT 127 台北場聯應手冊第 6 頁 - 集資回饋細則》"
                                } else if (userText.contains("元彬") || userText.contains("生日")) {
                                    responseText = "關於 RIIZE 元彬 3/2 的生日應援與生咖活動：\n\n【RIIZE 元彬生日咖啡廳 - 🎸生日特展】\n📍 地點：小巨蛋周邊 網美咖啡廳\n✨ 應援亮點：\n1. 全店佈置元彬照片牆，展示滿滿帥氣吉他手舞台瞬間！\n2. 拍貼機限定外框，讓您可以與元彬同框合影紀念。\n3. 現場點獨家特調飲品就送精美設計的生日杯套與特典小卡！\n\n此外，南大門廣場（聯應攤位旁）也有元彬 & 恩奭的雙人特別發放點，領取限量紀念明信片。建議提早前往打卡以獲取 SP 點數喔！"
                                    citationText = "🔍 資料來源：《RIIZE元彬 台北生咖公告》"
                                } else {
                                    responseText = "您好！我已成功索引《NCT 127 應援手冊》與《三月 RIIZE 生日生咖公告》。\n\n目前支持關鍵字檢索！建議您輸入「集資」、「帆布袋」或「元彬生日」來進行 RAG 查詢以重現最準確的聯應細節。"
                                    citationText = null
                                }
                                
                                chatMessages.add(
                                    ChatBotMessage(
                                        text = responseText,
                                        isUser = false,
                                        citation = citationText
                                    )
                                )
                            },
                            isLightMode = isLightMode
                        )
                    }
                }
            }

            HorizontalDivider(color = dividerColor, thickness = 1.dp)

            // Bottom Navigation tabs area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(color = navBg)
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Crowdfunding Tab Item
                Column(
                    modifier = Modifier
                        .testTag("tab_crowdfunding")
                        .clickable { selectedTab = AppTab.Crowdfunding }
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "🔥",
                        fontSize = 26.sp,
                        color = if (selectedTab == AppTab.Crowdfunding) NeonPink else Color.Gray,
                        modifier = Modifier.scaleAnimate(selectedTab == AppTab.Crowdfunding)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "熱度群募",
                        fontSize = 14.sp,
                        fontWeight = if (selectedTab == AppTab.Crowdfunding) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == AppTab.Crowdfunding) textPrimary else Color.Gray
                    )
                }

                // Live Map Tab Item
                Column(
                    modifier = Modifier
                        .testTag("tab_livemap")
                        .clickable { selectedTab = AppTab.LiveMap }
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "📍",
                        fontSize = 26.sp,
                        color = if (selectedTab == AppTab.LiveMap) NeonPurple else Color.Gray,
                        modifier = Modifier.scaleAnimate(selectedTab == AppTab.LiveMap)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "應援地圖",
                        fontSize = 14.sp,
                        fontWeight = if (selectedTab == AppTab.LiveMap) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == AppTab.LiveMap) textPrimary else Color.Gray
                    )
                }

                // AI Chatbot Tab Item
                Column(
                    modifier = Modifier
                        .testTag("tab_chatbot")
                        .clickable { selectedTab = AppTab.Chatbot }
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "🤖",
                        fontSize = 26.sp,
                        color = if (selectedTab == AppTab.Chatbot) NeonCyan else Color.Gray,
                        modifier = Modifier.scaleAnimate(selectedTab == AppTab.Chatbot)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "AI 助手",
                        fontSize = 14.sp,
                        fontWeight = if (selectedTab == AppTab.Chatbot) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == AppTab.Chatbot) textPrimary else Color.Gray
                    )
                }
            }
        }

        // Floating Support Overlay sheet
        AnimatedVisibility(
            visible = activeSupportProject != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val project = activeSupportProject
            if (project != null) {
                var supportPointsInput by remember { mutableStateOf("500") }
                var choiceSelected by remember { mutableIntStateOf(500) }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .background(
                            color = cardBg,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = borderCol,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "粉絲應援支持",
                                color = textPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { activeSupportProject = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close Panel", tint = textSecondary)
                            }
                        }

                        Text(
                            text = "${project.categoryEmoji} ${project.title}",
                            color = textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "聯合主辦：@${project.organizer} • 目標金額：$${project.targetAmount} USD",
                            color = textSecondary,
                            fontSize = 12.sp
                        )

                        // Input options grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(100, 500, 1000).forEach { amt ->
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            choiceSelected = amt
                                            supportPointsInput = amt.toString()
                                        }
                                        .border(
                                            width = 1.5.dp,
                                            color = if (choiceSelected == amt) NeonPink else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (choiceSelected == amt) {
                                            if (isLightMode) Color(0x1AFF007F) else Color(0x33FF007F)
                                        } else {
                                            if (isLightMode) Color(0xFFF7F5FC) else Color(0x11FFFFFF)
                                        }
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "${amt} 🌟",
                                            color = if (choiceSelected == amt) NeonPink else textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Custom Field
                        OutlinedTextField(
                            value = supportPointsInput,
                            onValueChange = { string ->
                                val cleanNum = string.filter { it.isDigit() }
                                supportPointsInput = cleanNum
                                choiceSelected = cleanNum.toIntOrNull() ?: 0
                            },
                            label = { Text("自定義應援點數 (SP)", color = textSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonPurple,
                                unfocusedBorderColor = borderCol,
                                cursorColor = NeonPink
                            )
                        )

                        // Confirmation Support Action
                        Button(
                            onClick = {
                                val spAmount = supportPointsInput.toIntOrNull() ?: 0
                                if (spAmount > 0) {
                                    // Deduct points safely
                                    currentPoints = (currentPoints - spAmount).coerceAtLeast(0)

                                    // Update visual database progress
                                    projectsList = projectsList.map { p ->
                                        if (p.id == project.id) {
                                            val extraPercent = (spAmount.toFloat() / (project.targetAmount * 10))
                                            val nextProg = (p.progress + extraPercent).coerceIn(0f, 1f)
                                            val nextAmount = (p.currentAmount + (spAmount / 10)).coerceAtMost(project.targetAmount)
                                            p.copy(progress = nextProg, currentAmount = nextAmount)
                                        } else p
                                    }

                                    // Close modal and invoke glorious sparkles!
                                    activeSupportProject = null
                                    triggerConfettiBonus()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_support_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonPurple
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "確認送出應援 🔥",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }

        // Floating Map Marker info pop-up Overlay card
        AnimatedVisibility(
            visible = activeMarkerPin != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val marker = activeMarkerPin
            if (marker != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .background(
                            color = cardBg,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = borderCol,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(if (isLightMode) Color(0xFFFAF7FC) else Color(0x2200E5FF), shape = CircleShape)
                                        .border(width = 1.dp, color = borderCol, shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(marker.emoji, fontSize = 22.sp)
                                }
                                Column {
                                    Text(
                                        marker.title,
                                        color = textPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "主辦單位：@${marker.organizer} (已認證)",
                                        color = textSecondary,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                            IconButton(onClick = { activeMarkerPin = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close Board", tint = textSecondary)
                            }
                        }

                        Text(
                            text = "📍活動地點：${marker.locationName}",
                            color = textSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )

                        // Crowd Indicators status Meter
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isLightMode) Color(0xFFFAF7FC) else Color(0x0AFFFFFF), shape = RoundedCornerShape(10.dp))
                                .border(width = 0.5.dp, color = borderCol.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp))
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("實時現場人潮：", color = textSecondary, fontSize = 13.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(marker.crowdColor, shape = CircleShape)
                                        .blur(1f.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    marker.crowdStatus,
                                    color = marker.crowdColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        // Stock meter representation
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("應援物剩餘數量：", color = textSecondary, fontSize = 13.sp)
                                Text("${marker.currentStock} / ${marker.totalStock}", color = textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = marker.currentStock.toFloat() / marker.totalStock,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = if (isLightMode) NeonPurple else NeonCyan,
                                trackColor = if (isLightMode) Color(0xFFF0EBF8) else Color(0x3300E5FF)
                            )
                        }

                        Text(
                            text = marker.details,
                            color = textSecondary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        // Fast Trigger action buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Directions toggler
                            val directionsColor = if (isLightMode) NeonPurple else NeonCyan
                            Button(
                                onClick = {
                                    showInteractiveDirectionsToMarkerId = marker.id
                                    activeMarkerPin = null // Minimize detail bar to focus on map routes!
                                },
                                modifier = Modifier
                                    .weight(1.1f)
                                    .height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isLightMode) Color(0x129E00FF) else Color(0x2200E5FF)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, directionsColor.copy(alpha = 0.3f))
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = "Route Go", tint = directionsColor, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("導航路線", color = directionsColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }

                            // Check In action increments and adds points!
                            var isCheckedIn by remember(marker.id) { mutableStateOf(false) }
                            Button(
                                onClick = {
                                    if (!isCheckedIn) {
                                        isCheckedIn = true
                                        currentPoints += 50 // Added point rewards!

                                        // Update marker stock
                                        mapMarkers = mapMarkers.map { m ->
                                            if (m.id == marker.id && m.currentStock > 0) {
                                                m.copy(currentStock = m.currentStock - 1)
                                            } else m
                                        }
                                        triggerConfettiBonus()
                                    }
                                },
                                enabled = !isCheckedIn,
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("check_in_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCheckedIn) Color(0xFF1E88E5) else NeonPink
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (isCheckedIn) "打卡成功！+50 SP" else "我已到現場 📍 (+50 SP)",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        // Confetti Canvas Overlays over everything!
        ConfettiOverlay(particles = confettiParticles)
    }
}

// Crowdfunding Scrollable view Layout
@Composable
fun CrowdfundingScreen(
    projects: List<SupportProject>,
    onSupportClick: (SupportProject) -> Unit,
    isLightMode: Boolean
) {
    val textPrimary = if (isLightMode) Color(0xFF1C132E) else Color(0xFFFFFFFF)
    val textSecondary = if (isLightMode) Color(0xFF5E507E) else Color(0xFFA594C5)
    val cardBg = if (isLightMode) Color(0xFFFFFFFF) else Color(0xE6140E23)
    val borderCol = if (isLightMode) Color(0x1F4A148C) else Color(0x2AA594C5)
    val softCardBg = if (isLightMode) Color(0xFFFAF7FC) else Color(0xFF1B0F2B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Explanatory tagline
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = softCardBg),
            border = BorderStroke(1.dp, if (isLightMode) Color(0x22FF007F) else Color(0x33FF007F))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔥", fontSize = 28.sp)
                Column {
                    Text(
                        "Fandora+ 粉絲聯合集資",
                        color = NeonPink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "投入明星能量點數 (SP) 即可支持已被官方認證的粉絲聯合應援活動，在小巨蛋附近投放 LED 電子屏幕、生日公車車身與捷運燈箱廣告！",
                        color = textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "進行中的集資應援項目",
            color = textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("crowdfunding_list")
        ) {
            items(projects) { project ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(0.8.dp, borderCol)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(if (isLightMode) Color(0xFFFAF7FC) else Color(0xFF23163A), shape = CircleShape)
                                        .border(width = 0.5.dp, color = borderCol, shape = CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(project.categoryEmoji, fontSize = 14.sp)
                                }
                                Text(
                                    project.artist,
                                    color = if (isLightMode) NeonPurple else NeonCyan,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                            }

                            // Days left tag
                            Box(
                                modifier = Modifier
                                    .background(if (isLightMode) Color(0x129E00FF) else Color(0x339E00FF), shape = RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                             ) {
                                Text(
                                    project.daysLeft,
                                    color = if (isLightMode) NeonPurple else Purple80,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Project Title
                        Text(
                            project.title,
                            color = textPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        )

                        // Funded indicators with elegant slider
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val percentText = (project.progress * 100).roundToInt()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "集資目標：$${project.currentAmount} / $${project.targetAmount} USD",
                                    color = textSecondary,
                                    fontSize = 13.sp
                                )
                                Text(
                                    "已達 ${percentText}%",
                                    color = if (percentText >= 80) NeonPink else NeonPurple,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            // Glowing custom progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .background(if (isLightMode) Color(0x12000000) else Color(0x1Affffff), shape = RoundedCornerShape(5.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(project.progress)
                                        .background(
                                            brush = Brush.horizontalGradient(
                                                listOf(NeonPurple, NeonPink)
                                            ),
                                            shape = RoundedCornerShape(5.dp)
                                        )
                                )
                            }
                        }

                        // Beautiful Reward Tiers Mini-List
                        if (project.rewards.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isLightMode) Color(0xFFFAF7FC) else Color(0x1A23163A), shape = RoundedCornerShape(10.dp))
                                    .border(width = 0.5.dp, color = borderCol.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("🎁", fontSize = 14.sp)
                                    Text(
                                        text = "支持回饋禮 (Reward Tiers)",
                                        color = textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                project.rewards.forEach { tier ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    brush = Brush.horizontalGradient(listOf(NeonPurple, NeonPink)),
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = tier.amount,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                        Text(
                                            text = tier.reward,
                                            color = textSecondary,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "主辦單位：@${project.organizer}",
                                color = textSecondary.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )

                            Button(
                                onClick = { onSupportClick(project) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonPurple
                                ),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("support_button_${project.id}")
                            ) {
                                Text("立即投入 🌟", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Chatbot Screen Layout
@Composable
fun ChatScreen(
    messages: List<ChatBotMessage>,
    onSendMessage: (String) -> Unit,
    isLightMode: Boolean
) {
    val textPrimary = if (isLightMode) Color(0xFF1C132E) else Color(0xFFFFFFFF)
    val textSecondary = if (isLightMode) Color(0xFF5E507E) else Color(0xFFA594C5)
    val cardBg = if (isLightMode) Color(0xFFFFFFFF) else Color(0xE6140E23)
    val borderCol = if (isLightMode) Color(0x1F4A148C) else Color(0x2AA594C5)
    val softCardBg = if (isLightMode) Color(0xFFFAF7FC) else Color(0xFF1B0F2B)

    var inputState by remember { mutableStateOf("") }
    var isKeyboardVisible by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    // Scroll to the latest message automatically when a new message is added
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Scroll down when virtual keyboard opens to ensure conversation visibility
    LaunchedEffect(isKeyboardVisible) {
        if (isKeyboardVisible && messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Explanatory AI Welcome Manual Banner
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = softCardBg),
            border = BorderStroke(0.8.dp, borderCol)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🤖", fontSize = 28.sp)
                Column {
                    Text(
                        "Fandora⁺ Fan Support AI Assistant",
                        color = textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "應援專屬雙重知識庫：NCT 127 應援手冊、March RIIZE 生日生咖公告。搭載 RAG 向量檢索技術，為您即時答疑！",
                        color = textSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chats history bubble stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val bubbleAlign = if (msg.isUser) Alignment.End else Alignment.Start
                val bubbleBg = if (msg.isUser) {
                    if (isLightMode) Color(0xFFF0EBF8) else Color(0xFF23163A)
                } else {
                    cardBg
                }
                val bubbleBorder = if (msg.isUser) {
                    BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f))
                } else {
                    BorderStroke(0.8.dp, borderCol)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = bubbleAlign
                ) {
                    Row(
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start,
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        if (!msg.isUser) {
                            Text(
                                "🤖",
                                fontSize = 20.sp,
                                modifier = Modifier.padding(end = 6.dp, top = 2.dp)
                            )
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = bubbleBg),
                            border = bubbleBorder,
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (msg.isUser) 16.dp else 2.dp,
                                bottomEnd = if (msg.isUser) 2.dp else 16.dp
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    color = textPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                                if (msg.citation != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = msg.citation,
                                        color = if (isLightMode) NeonPurple else NeonCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        if (msg.isUser) {
                            Text(
                                "🌟",
                                fontSize = 18.sp,
                                modifier = Modifier.padding(start = 6.dp, top = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sending messaging Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                OutlinedTextField(
                    value = inputState,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("點擊啟用注音鍵盤...", color = textSecondary.copy(alpha = 0.8f), fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_input_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = borderCol,
                        cursorColor = NeonPink
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                // Overlaid transparent tap-intercepting shield
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { isKeyboardVisible = !isKeyboardVisible }
                )
            }

            Button(
                onClick = {
                    if (inputState.trim().isNotEmpty()) {
                        onSendMessage(inputState)
                        inputState = ""
                    }
                    isKeyboardVisible = false
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("chat_send_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPurple
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // BopoMofo Custom Virtual Keyboard with responsive animations
        AnimatedVisibility(
            visible = isKeyboardVisible,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.fillMaxWidth()
        ) {
            BopoMofoKeyboard(
                onKeyClick = { char -> inputState += char },
                onBackspace = {
                    if (inputState.isNotEmpty()) {
                        inputState = inputState.dropLast(1)
                    }
                },
                onClear = { inputState = "" },
                onSpace = { inputState += " " },
                onSend = {
                    if (inputState.trim().isNotEmpty()) {
                        onSendMessage(inputState)
                        inputState = ""
                    }
                    isKeyboardVisible = false
                },
                onClose = { isKeyboardVisible = false },
                onWordSelect = { selectedWord ->
                    inputState = selectedWord
                },
                isLightMode = isLightMode
            )
        }
    }
}

// Custom Premium Taiwan BopoMofo Zhuyin Keyboard
@Composable
fun BopoMofoKeyboard(
    onKeyClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSpace: () -> Unit,
    onSend: () -> Unit,
    onClose: () -> Unit,
    onWordSelect: (String) -> Unit,
    isLightMode: Boolean
) {
    val keyboardBg = if (isLightMode) Color(0xFFE5E0EB) else Color(0xFF15121B)
    val keyBg = if (isLightMode) Color(0xFFFFFFFF) else Color(0xFF272132)
    val keyTextCol = if (isLightMode) Color(0xFF1C132E) else Color(0xFFFFFFFF)
    val controlKeyBg = if (isLightMode) Color(0xFFD6CEDE) else Color(0xFF382F48)
    val accentKeyBg = NeonPurple
    val borderCol = if (isLightMode) Color(0x334A148C) else Color(0x33A594C5)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(keyboardBg, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .border(width = 0.8.dp, color = borderCol, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Keyboard Header: Status indicator + Close Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("🇹🇼", fontSize = 14.sp)
                Text(
                    text = "注音鍵盤 (Taiwan BopoMofo Virtual Input)",
                    color = keyTextCol,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "收起 ✕",
                color = NeonPink,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onClose() }
                    .padding(4.dp)
            )
        }

        // Smart Fandom Predictive Candidate Bar (智能選字/聯想詞列)
        val candidates = listOf("帆布袋", "元彬生咖", "恩奭生咖", "集資方案", "NCT聯應")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isLightMode) Color(0xFFFAF7FC) else Color(0xFF231A33), shape = RoundedCornerShape(8.dp))
                .border(width = 0.5.dp, color = borderCol.copy(alpha = 0.5f), shape = RoundedCornerShape(8.dp))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "✨ 智能選字：",
                color = if (isLightMode) NeonPurple else NeonCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            candidates.forEach { word ->
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isLightMode) Color(0xFFEFE8F5) else Color(0xFF2E243F),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .border(
                            width = 0.5.dp,
                            color = borderCol.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { onWordSelect(word) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = word,
                        color = keyTextCol,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // BopoMofo Letters Setup
        val row1 = listOf("ㄅ", "ㄆ", "ㄇ", "ㄈ", "ㄉ", "ㄊ", "ㄋ", "ㄌ", "ㄍ", "ㄎ")
        val row2 = listOf("ㄏ", "ㄐ", "ㄑ", "ㄒ", "ㄓ", "ㄔ", "ㄕ", "ㄖ", "ㄗ", "ㄘ")
        val row3 = listOf("ㄙ", "ㄧ", "ㄨ", "ㄩ", "ㄚ", "ㄛ", "ㄜ", "ㄝ", "ㄞ", "ㄟ")
        val row4 = listOf("ㄠ", "ㄡ", "ㄢ", "ㄣ", "ㄤ", "ㄥ", "ㄦ", "˙", "ˊ", "ˇ", "ˋ")

        listOf(row1, row2, row3, row4).forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowKeys.forEach { char ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .background(keyBg, shape = RoundedCornerShape(6.dp))
                            .border(0.5.dp, borderCol.copy(alpha = 0.5f), shape = RoundedCornerShape(6.dp))
                            .clickable { onKeyClick(char) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            color = keyTextCol,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Controls: Clear, Backspace, Space, Send/Go
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Clear Key
            Box(
                modifier = Modifier
                    .weight(1.5f)
                    .height(38.dp)
                    .background(controlKeyBg, shape = RoundedCornerShape(6.dp))
                    .clickable { onClear() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "清除",
                    color = keyTextCol,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Backspace Key
            Box(
                 modifier = Modifier
                    .weight(1.5f)
                    .height(38.dp)
                    .background(controlKeyBg, shape = RoundedCornerShape(6.dp))
                    .clickable { onBackspace() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⌫",
                    color = keyTextCol,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Space key
            Box(
                modifier = Modifier
                    .weight(4.0f)
                    .height(38.dp)
                    .background(keyBg, shape = RoundedCornerShape(6.dp))
                    .border(0.5.dp, borderCol.copy(alpha = 0.5f), shape = RoundedCornerShape(6.dp))
                    .clickable { onSpace() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "空格",
                    color = keyTextCol,
                    fontSize = 12.sp
                )
            }

            // Send/Go Key
            Box(
                modifier = Modifier
                    .weight(3.0f)
                    .height(38.dp)
                    .background(accentKeyBg, shape = RoundedCornerShape(6.dp))
                    .clickable { onSend() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "送出 🚀",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

// Live Interactive Map layout
@Composable
fun LiveMapScreen(
    markers: List<LiveEventMarker>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    onMarkerSelected: (LiveEventMarker) -> Unit,
    showRouteToId: Int?,
    isLightMode: Boolean
) {
    // Map zooming and panning gesture offsets
    var mapOffset by remember { mutableStateOf(Offset.Zero) }
    var mapScale by remember { mutableFloatStateOf(1f) }

    // Map filters index setup
    val categories = listOf("All", "Full Cafe", "Freebie")

    val textPrimary = if (isLightMode) Color(0xFF1C132E) else Color(0xFFFFFFFF)
    val textSecondary = if (isLightMode) Color(0xFF5E507E) else Color(0xFFA594C5)
    val borderCol = if (isLightMode) Color(0x1F4A148C) else Color(0x2AA594C5)
    val mapScaleBoxBg = if (isLightMode) Color(0xE6FAF8FD) else Color(0xD906030A)

    Column(modifier = Modifier.fillMaxSize()) {
        // Segmented filter chips row at the top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            categories.forEach { category ->
                val isActive = selectedCategory == category
                val activeColor = if (isLightMode) NeonPurple else NeonCyan
                val inactiveBg = if (isLightMode) Color(0xFFEFEBF6) else Color(0x22130B25)
                val chipTextCol = if (isActive) Color.White else textPrimary

                Box(
                    modifier = Modifier
                        .background(
                            color = if (isActive) activeColor else inactiveBg,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isActive) activeColor else borderCol,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { onCategoryChange(category) }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (category == "All") "🌍 全部應援" else if (category == "Full Cafe") "🟢 生日生咖" else "🔵 應援發放",
                        color = chipTextCol,
                        fontSize = 14.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Map interactive container viewport box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(color = if (isLightMode) Color(0xFFFAF9FD) else Color(0xFF06030A))
                .border(width = 0.8.dp, color = borderCol, shape = RoundedCornerShape(16.dp))
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        mapOffset = (mapOffset + pan).coerceIn2D(-500f, 500f)
                        mapScale = (mapScale * zoom).coerceIn(0.7f, 2.5f)
                    }
                }
        ) {
            val routeMarker = markers.find { it.id == showRouteToId }

            // Actual stylized Taipei Arena Vector drawing layer
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("taipei_arena_map_canvas")
            ) {
                val cx = size.width / 2f + mapOffset.x
                val cy = size.height / 2f + mapOffset.y
                val scale = mapScale

                // Draw retro grids
                val gridSize = 50f * scale
                val startX = (mapOffset.x % gridSize)
                val startY = (mapOffset.y % gridSize)

                for (x in 0..(size.width / gridSize).toInt() + 1) {
                    drawLine(
                        color = Color(0x109E00FF),
                        start = Offset(startX + x * gridSize, 0f),
                        end = Offset(startX + x * gridSize, size.height),
                        strokeWidth = 1.2f
                    )
                }
                for (y in 0..(size.height / gridSize).toInt() + 1) {
                    drawLine(
                        color = Color(0x109E00FF),
                        start = Offset(0f, startY + y * gridSize),
                        end = Offset(size.width, startY + y * gridSize),
                        strokeWidth = 1.2f
                    )
                }

                // Nanjing East Road Main Horizontal street coordinates layout
                val nanjingY = cy + (-90f * scale)
                drawRect(
                    color = Color(0x151E132D),
                    topLeft = Offset(0f, nanjingY - (16f * scale)),
                    size = Size(size.width, 32f * scale)
                )
                drawLine(
                    color = Color(0x2AA594C5),
                    start = Offset(0f, nanjingY),
                    end = Offset(size.width, nanjingY),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                )

                // Dunhua North Road Main Vertical street coordinates layout
                val dunhuaX = cx + (-150f * scale)
                drawRect(
                    color = Color(0x151E132D),
                    topLeft = Offset(dunhuaX - (16f * scale), 0f),
                    size = Size(32f * scale, size.height)
                )
                drawLine(
                    color = Color(0x2AA594C5),
                    start = Offset(dunhuaX, 0f),
                    end = Offset(dunhuaX, size.height),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                )

                // Label Streets
                // Use simple native canvas text routines to keep layout incredibly high fidelity
                translate(left = 10f, top = nanjingY + (-18f * scale)) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "南京東路四段 (Nanjing E. Rd Sec 4)",
                        0f,
                        0f,
                        android.graphics.Paint().apply {
                            color = if (isLightMode) android.graphics.Color.argb(160, 74, 20, 140) else android.graphics.Color.argb(160, 165, 148, 197)
                            textSize = 36f * scale
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                    )
                }

                translate(left = dunhuaX + (12f * scale), top = size.height - 40f) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "敦化北路",
                        0f,
                        0f,
                        android.graphics.Paint().apply {
                            color = if (isLightMode) android.graphics.Color.argb(160, 74, 20, 140) else android.graphics.Color.argb(160, 165, 148, 197)
                            textSize = 36f * scale
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                    )
                }

                // Taipei Arena Main Stadium Architecture Shape
                val arenaRadius = 70f * scale
                val arenaCenterX = cx
                val arenaCenterY = cy + (15f * scale)

                // Outer Stadium border ring pulsing glow
                drawCircle(
                    color = NeonPink.copy(alpha = 0.2f),
                    radius = arenaRadius + (12f * scale),
                    center = Offset(arenaCenterX, arenaCenterY)
                )
                drawCircle(
                    color = Color(0xFF130928),
                    radius = arenaRadius,
                    center = Offset(arenaCenterX, arenaCenterY)
                )
                drawCircle(
                    color = NeonPurple,
                    radius = arenaRadius,
                    center = Offset(arenaCenterX, arenaCenterY),
                    style = Stroke(width = 2.5f * scale)
                )

                // Draw Internal Concert stage grid outlines inside Taipei Arena dome
                val stageWidth = 45f * scale
                val stageHeight = 20f * scale
                drawRect(
                    color = NeonPink.copy(alpha = 0.35f),
                    topLeft = Offset(arenaCenterX - (stageWidth/2), arenaCenterY - (arenaRadius * 0.5f)),
                    size = Size(stageWidth, stageHeight),
                    style = Stroke(width = 1.5f * scale)
                )

                // Internal seating concentric lines
                drawArc(
                    color = NeonCyan.copy(alpha = 0.25f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(arenaCenterX - (arenaRadius * 0.7f), arenaCenterY - (arenaRadius * 0.7f)),
                    size = Size(arenaRadius * 1.4f, arenaRadius * 1.4f),
                    style = Stroke(width = 1.2f * scale)
                )

                // Draw Taipei Arena MRT Exit markings
                val exitX = cx + (60f * scale)
                val exitY = cy + (-90f * scale)
                drawRect(
                    color = Color(0xFF00E5FF),
                    topLeft = Offset(exitX - (10f * scale), exitY - (10f * scale)),
                    size = Size(20f * scale, 20f * scale),
                    style = Stroke(width = 1.5f * scale)
                )

                translate(left = exitX + (12f * scale), top = exitY + (5f * scale)) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "捷運小巨蛋 2號出口 (Exit 2)",
                        0f,
                        0f,
                        android.graphics.Paint().apply {
                            color = if (isLightMode) android.graphics.Color.argb(230, 74, 20, 140) else android.graphics.Color.argb(230, 0, 229, 255)
                            textSize = 32f * scale
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                    )
                }

                // Seating dome text brand
                translate(left = arenaCenterX - (26f * scale), top = arenaCenterY + (5f * scale)) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "TAIPEI ARENA",
                        0f,
                        0f,
                        android.graphics.Paint().apply {
                            color = if (isLightMode) android.graphics.Color.argb(220, 30, 13, 61) else android.graphics.Color.WHITE
                            textSize = 30f * scale
                            isFakeBoldText = true
                        }
                    )
                }

                translate(left = arenaCenterX - (36f * scale), top = arenaCenterY - (arenaRadius * 0.6f)) {
                    drawContext.canvas.nativeCanvas.drawText(
                        "🎤 NCT 127 & RIIZE 應援現場",
                        0f,
                        0f,
                        android.graphics.Paint().apply {
                            color = if (isLightMode) android.graphics.Color.argb(255, 194, 0, 92) else android.graphics.Color.argb(255, 255, 0, 127)
                            textSize = 28f * scale
                            isFakeBoldText = true
                        }
                    )
                }

                // If directions path is activated, draw pulsing dotted route connected!
                if (routeMarker != null) {
                    val roadStartX = exitX
                    val roadStartY = exitY
                    val pinX = cx + (routeMarker.mapX * scale)
                    val pinY = cy + (routeMarker.mapY * scale)

                    // Draw neon routing line from Exit to Pin
                    val path = Path().apply {
                        moveTo(roadStartX, roadStartY)
                        // Simple bend to make it look like sidewalk pathing
                        lineTo(roadStartX, pinY)
                        lineTo(pinX, pinY)
                    }

                    drawPath(
                        path = path,
                        color = if (isLightMode) NeonPurple else Color(0xFF00E5FF),
                        alpha = 0.85f,
                        style = Stroke(
                            width = 4f * scale,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                        )
                    )
                }
            }

            // Overlay floating markers composables on top of map Canvas
            val mapAndOffsetMarkers = remember(markers, selectedCategory) {
                if (selectedCategory == "All") markers else markers.filter { it.category == selectedCategory }
            }

            mapAndOffsetMarkers.forEach { marker ->
                // Translate simulated marker coordinate coordinates map relative to viewport size
                val densityScope = LocalDensity.current
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val viewCX = constraints.maxWidth / 2f
                    val viewCY = constraints.maxHeight / 2f

                    // Final placement pixel coordinates of the pin based on scroll offset and zoom
                    val dX = viewCX + mapOffset.x + (marker.mapX * mapScale)
                    val dY = viewCY + mapOffset.y + (marker.mapY * mapScale)

                    // Convert raw offset pixels to layout dp
                    val pX = with(densityScope) { dX.toDp() }
                    val pY = with(densityScope) { dY.toDp() }

                    // Floating Marker container layout
                    Box(
                        modifier = Modifier
                            .offset(x = pX - 25.dp, y = pY - 44.dp)
                            .size(50.dp, 60.dp)
                            .clickable { onMarkerSelected(marker) },
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(
                                        brush = if (isLightMode) {
                                            Brush.radialGradient(
                                                listOf(Color(0xFFFBF9FD), Color(0xFFEBE6F3))
                                            )
                                        } else {
                                            Brush.radialGradient(
                                                listOf(Color(0xFF130928), Color(0xFF0A0315))
                                            )
                                        },
                                        shape = CircleShape
                                    )
                                    .shadow(8.dp, CircleShape, clip = false)
                                    .border(
                                        width = 2.5.dp,
                                        color = if (showRouteToId == marker.id) {
                                            if (isLightMode) NeonPurple else NeonCyan
                                        } else if (marker.category == "Full Cafe") {
                                            Color(0xFF00FF99) // Green
                                        } else {
                                            Color(0xFF00E5FF) // Blue
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(marker.emoji, fontSize = 22.sp)
                            }
                            // Glow arrow indicator
                            Canvas(modifier = Modifier.size(12.dp, 10.dp)) {
                                drawPath(
                                    path = Path().apply {
                                        moveTo(0f, 0f)
                                        lineTo(size.width, 0f)
                                        lineTo(size.width / 2, size.height)
                                        close()
                                    },
                                    color = if (showRouteToId == marker.id) {
                                        if (isLightMode) NeonPurple else NeonCyan
                                    } else if (marker.category == "Full Cafe") {
                                        Color(0xFF00FF99) // Green
                                    } else {
                                        Color(0xFF00E5FF) // Blue
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Floating map scale labels & details
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(mapScaleBoxBg, shape = RoundedCornerShape(12.dp))
                    .border(width = 1.dp, color = borderCol, shape = RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        "📍 實時現場應援地圖",
                        color = NeonPink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "應援熱點：台北小巨蛋周邊",
                        color = textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "手勢操作：拖動平移 • 雙指縮放",
                        color = textSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Map action helpers (Reset, Zoom control)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Focus locator reset button
                FloatingActionControl(
                    emoji = "🎯",
                    onClick = {
                        mapOffset = Offset.Zero
                        mapScale = 1f
                    }
                )
                // Zoom-in helper button
                FloatingActionControl(
                    emoji = "➕",
                    onClick = { mapScale = (mapScale + 0.25f).coerceAtMost(2.5f) }
                )
                // Zoom-out helper button
                FloatingActionControl(
                    emoji = "➖",
                    onClick = { mapScale = (mapScale - 0.25f).coerceAtLeast(0.7f) }
                )
            }
        }

        // Overlay banner telling user route direction is active
        if (showRouteToId != null) {
            val routeMarker = markers.find { it.id == showRouteToId }
            if (routeMarker != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isLightMode) Color(0xFFFAF7FC) else Color(0xFF130B25)),
                    border = BorderStroke(1.2.dp, if (isLightMode) NeonPurple else NeonCyan)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("🧭", fontSize = 24.sp)
                            Column {
                                Text(
                                    "正在導航至 ${routeMarker.emoji} 應援點",
                                    color = textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "地圖已亮起從捷運出口步行的路線圖",
                                    color = textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Text(
                            "關閉 ✖",
                            color = if (isLightMode) NeonPurple else NeonCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clickable { onMarkerSelected(routeMarker) } // Reset view back to marker details!
                                .padding(8.dp)
                        )
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// Custom map controllers
@Composable
fun FloatingActionControl(
    emoji: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .background(Color(0xCC130928), shape = RoundedCornerShape(12.dp))
            .border(width = 1.dp, color = GlassBorder, shape = RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = 22.sp)
    }
}

// Confetti Overlay Layer renderer
@Composable
fun ConfettiOverlay(particles: List<ConfettiParticle>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { p ->
            val sizePx = p.size
            rotate(p.rotation, Offset(p.x, p.y)) {
                drawRect(
                    color = p.color.copy(alpha = p.alpha),
                    topLeft = Offset(p.x - sizePx / 2f, p.y - sizePx / 2f),
                    size = Size(sizePx, sizePx)
                )
            }
        }
    }
}

// State Scale animation modifier helper
@Composable
fun Modifier.scaleAnimate(selected: Boolean): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.25f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "tab_scale"
    )
    return this.graphicsLayer(scaleX = scale, scaleY = scale)
}

// Linear float coordinate boundary checks helper
fun Offset.coerceIn2D(min: Float, max: Float): Offset {
    val rx = this.x.coerceIn(min, max)
    val ry = this.y.coerceIn(min, max)
    return Offset(rx, ry)
}
