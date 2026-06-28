package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: QuranViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Local state to toggle theme
            var darkThemeState by remember { mutableStateOf(false) }
            val systemDark = isSystemInDarkTheme()
            LaunchedEffect(systemDark) {
                darkThemeState = systemDark
            }

            MyApplicationTheme(darkTheme = darkThemeState, dynamicColor = false) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AppContent(
                        viewModel = viewModel,
                        isDark = darkThemeState,
                        onToggleTheme = { darkThemeState = !darkThemeState }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent(
    viewModel: QuranViewModel,
    isDark: Boolean,
    onToggleTheme: () -> Unit
) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_1782658444668),
                            contentDescription = "Quran Icon",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                "حافظ القرآن",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "لوحة المتابعة الشاملة",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == "main_page",
                    onClick = { viewModel.setActiveTab("main_page") },
                    icon = { Icon(Icons.Default.Home, contentDescription = "الرئيسية") },
                    label = { Text("الرئيسية", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "edit_page",
                    onClick = { viewModel.setActiveTab("edit_page") },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "الورد اليومي") },
                    label = { Text("تخصيص الورد", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "calendar_page",
                    onClick = { viewModel.setActiveTab("calendar_page") },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "التقويم") },
                    label = { Text("تقويم المتابعة", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                "main_page" -> MainTabScreen(viewModel = viewModel)
                "edit_page" -> EditTabScreen(viewModel = viewModel)
                "calendar_page" -> CalendarTabScreen(viewModel = viewModel)
            }
        }
    }
}

// --- TAB 1: MAIN PAGE (WEEKLY PLAN) ---
@Composable
fun MainTabScreen(viewModel: QuranViewModel) {
    val weekDates by viewModel.currentWeekDates.collectAsStateWithLifecycle()
    val selectedIndex by viewModel.selectedDayIndex.collectAsStateWithLifecycle()
    val baseSchedule by viewModel.baseSchedule.collectAsStateWithLifecycle()
    val historyTracking by viewModel.allHistory.collectAsStateWithLifecycle()

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Section with generated Image Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_quran_banner_1782658461471),
                        contentDescription = "Quran Illustration Banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.7f)
                                    )
                                )
                            )
                    )
                    Text(
                        text = "خيركم من تعلم القرآن وعلمه",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }
                Text(
                    text = "تابع وردك اليومي من الحفظ والمراجعة بانتظام لبلوغ غايتك وتثبيت حفظك في صدرك.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Text(
            "جدول الأسبوع الحالي بالتاريخ الفعلي",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Horizontal list of weekday cards
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(weekDates) { index, item ->
                val isSelected = index == selectedIndex
                val isToday = item.dateStr == todayStr
                val base = baseSchedule.getOrNull(index)
                
                // Determine completion / state
                val track = historyTracking.find { it.dateStr == item.dateStr }
                val isRest = track?.isRest ?: base?.isRest ?: false
                val isConfigured = track?.isConfigured ?: base?.isConfigured ?: false
                
                val isCompleted = if (track != null) {
                    track.isRest || (track.memDone && track.nearDone && track.farDone)
                } else false

                val borderColor = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.outlineVariant
                }

                val cardBg = when {
                    isSelected -> if (isSystemInDarkTheme()) QuranGreenDark else QuranGreenLight
                    else -> MaterialTheme.colorScheme.surface
                }

                Card(
                    modifier = Modifier
                        .width(100.dp)
                        .clickable { viewModel.selectDay(index) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(if (isSelected || isToday) 2.dp else 1.dp, borderColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            item.dayName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (isSelected) {
                                if (isSystemInDarkTheme()) Color.White else QuranGreen
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            item.displayDate,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Status Indicator Badge
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = when {
                                isRest -> if (isSystemInDarkTheme()) QuranGold.copy(alpha = 0.25f) else QuranGoldLight
                                isCompleted && isConfigured -> if (isSystemInDarkTheme()) QuranGreen.copy(alpha = 0.25f) else QuranGreenLight
                                isConfigured -> if (isSystemInDarkTheme()) Color(0xFFE65100).copy(alpha = 0.2f) else Color(0xFFFFF3E0)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = when {
                                    isRest -> "راحة ☕"
                                    isCompleted && isConfigured -> "مكتمل ✓"
                                    isConfigured -> "متبقي"
                                    else -> "فارغ ➕"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = when {
                                    isRest -> if (isSystemInDarkTheme()) QuranGoldLight else QuranGold
                                    isCompleted && isConfigured -> if (isSystemInDarkTheme()) QuranGreenLight else QuranGreen
                                    isConfigured -> if (isSystemInDarkTheme()) Color(0xFFFFB74D) else Color(0xFFE65100)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }

        // Active Day Details
        val activeDay = weekDates.getOrNull(selectedIndex)
        if (activeDay != null) {
            val base = baseSchedule.getOrNull(selectedIndex)
            val track = historyTracking.find { it.dateStr == activeDay.dateStr }

            val isConfigured = track?.isConfigured ?: base?.isConfigured ?: false
            val isRest = track?.isRest ?: base?.isRest ?: false

            val memText = track?.memSurah ?: base?.memSurah ?: ""
            val memRange = track?.memRange ?: base?.memRange ?: ""
            val memDone = track?.memDone ?: false

            val nearText = track?.nearSurah ?: base?.nearSurah ?: ""
            val nearRange = track?.nearRange ?: base?.nearRange ?: ""
            val nearDone = track?.nearDone ?: false

            val farText = track?.farSurah ?: base?.farSurah ?: ""
            val farRange = track?.farRange ?: base?.farRange ?: ""
            val farDone = track?.farDone ?: false

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header inside card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "خطة يوم ${activeDay.dayName}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                activeDay.dateStr,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }

                        // Edit / Delete Buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = { viewModel.setActiveTab("edit_page") },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(QuranGoldLight, CircleShape)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "تعديل",
                                    tint = QuranGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteDayPlan(selectedIndex) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFFFEBEE), CircleShape)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "حذف وتصفير",
                                    tint = Color(0xFFC62828),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    if (!isConfigured && !isRest) {
                        // Prompt to configure plan
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "لا توجد خطة مدخلة لهذا اليوم بعد.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { viewModel.setActiveTab("edit_page") },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "تخصيص", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تخصيص ورد اليوم", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        if (isRest) {
                            Surface(
                                color = QuranGoldLight,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "اليوم هو يوم راحة معتمد ومكرر ☕",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = QuranGold,
                                    modifier = Modifier.padding(12.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Task List
                        TaskSectionRow(
                            title = "الحفظ الجديد",
                            surah = memText,
                            range = memRange,
                            completed = memDone,
                            onCheckedChange = { viewModel.toggleTask("mem", it) },
                            accentColor = if (isSystemInDarkTheme()) QuranGreenLight else QuranGreen,
                            bgColor = if (isSystemInDarkTheme()) QuranGreen.copy(alpha = 0.25f) else QuranGreenLight
                        )

                        TaskSectionRow(
                            title = "المراجعة القريبة",
                            surah = nearText,
                            range = nearRange,
                            completed = nearDone,
                            onCheckedChange = { viewModel.toggleTask("near", it) },
                            accentColor = if (isSystemInDarkTheme()) QuranGoldLight else QuranGold,
                            bgColor = if (isSystemInDarkTheme()) QuranGold.copy(alpha = 0.25f) else QuranGoldLight
                        )

                        TaskSectionRow(
                            title = "المراجعة البعيدة",
                            surah = farText,
                            range = farRange,
                            completed = farDone,
                            onCheckedChange = { viewModel.toggleTask("far", it) },
                            accentColor = if (isSystemInDarkTheme()) QuranBlueLight else QuranBlue,
                            bgColor = if (isSystemInDarkTheme()) QuranBlue.copy(alpha = 0.25f) else QuranBlueLight
                        )
                    }

                    // Rest Day Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isRest,
                            onCheckedChange = { viewModel.toggleRestDay(it) },
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                        )
                        Text(
                            "تعيين هذا اليوم كيوم راحة أسبوعي مكرر",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

data class ParsedRevisionState(
    val type: String, // "جزء" or "سورة"
    val juzNum: Int, // 1 to 30
    val startQuarter: Int, // 1 to 8
    val endQuarter: Int, // 1 to 8
    val surahName: String, // e.g. "البقرة"
    val surahScope: String, // "كاملة" or "أرباع"
    val startQuarterInSurah: Int,
    val endQuarterInSurah: Int
)

fun parseSavedRevisionState(surah: String, range: String): ParsedRevisionState {
    val isJuz = surah.startsWith("الجزء")
    val defaultJuzNum = if (isJuz) {
        surah.filter { it.isDigit() }.toIntOrNull() ?: 1
    } else 1

    var startQ = 1
    var endQ = 8

    val foundNumbers = mutableListOf<Int>()
    var currentNum = ""
    for (char in range) {
        if (char.isDigit()) {
            currentNum += char
        } else {
            if (currentNum.isNotEmpty()) {
                currentNum.toIntOrNull()?.let { foundNumbers.add(it) }
                currentNum = ""
            }
        }
    }
    if (currentNum.isNotEmpty()) {
        currentNum.toIntOrNull()?.let { foundNumbers.add(it) }
    }

    if (isJuz) {
        val validQuarters = foundNumbers.filter { it in 1..8 }
        if (validQuarters.size >= 2) {
            startQ = validQuarters[0]
            endQ = validQuarters[1]
        } else if (validQuarters.size == 1) {
            startQ = validQuarters[0]
            endQ = validQuarters[0]
        }
    } else {
        if (foundNumbers.size >= 2) {
            startQ = foundNumbers[0]
            endQ = foundNumbers[1]
        } else if (foundNumbers.size == 1) {
            startQ = foundNumbers[0]
            endQ = foundNumbers[0]
        }
    }

    val isFullSurah = range.contains("كاملة") || range.isEmpty()

    return ParsedRevisionState(
        type = if (isJuz) "جزء" else "سورة",
        juzNum = defaultJuzNum,
        startQuarter = startQ,
        endQuarter = endQ,
        surahName = if (!isJuz) surah.ifEmpty { "البقرة" } else "البقرة",
        surahScope = if (isFullSurah) "كاملة" else "أرباع",
        startQuarterInSurah = startQ,
        endQuarterInSurah = endQ
    )
}

fun getQuartersForDisplay(surah: String, range: String): List<QuarterMetadata> {
    if (surah.isEmpty()) return emptyList()
    val isJuz = surah.startsWith("الجزء")
    if (isJuz) {
        val juzNum = surah.filter { it.isDigit() }.toIntOrNull() ?: return emptyList()
        val juzQuarters = QuranMetadata.quarters.filter { it.juzIndex == juzNum }
        val parsed = parseSavedRevisionState(surah, range)
        val minQ = minOf(parsed.startQuarter, parsed.endQuarter)
        val maxQ = maxOf(parsed.startQuarter, parsed.endQuarter)
        return juzQuarters.filter { it.quarterIndexInJuz in minQ..maxQ }
    } else {
        val surahQuarters = QuranMetadata.quarters.filter { it.surahName == surah }
        if (surahQuarters.isEmpty()) return emptyList()
        val parsed = parseSavedRevisionState(surah, range)
        if (parsed.surahScope == "كاملة") {
            return surahQuarters
        } else {
            val startIdx = parsed.startQuarterInSurah.coerceIn(1, surahQuarters.size)
            val endIdx = parsed.endQuarterInSurah.coerceIn(1, surahQuarters.size)
            val minIdx = minOf(startIdx, endIdx)
            val maxIdx = maxOf(startIdx, endIdx)
            return surahQuarters.subList(minIdx - 1, maxIdx)
        }
    }
}

@Composable
fun QuranQuartersListPreview(
    title: String,
    quarters: List<QuarterMetadata>,
    colorAccent: Color
) {
    if (quarters.isEmpty()) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "📋 $title:",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colorAccent,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, colorAccent.copy(alpha = 0.15f))
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quarters.forEach { quarter ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(colorAccent.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                    val size = this.size
                                    drawCircle(
                                        color = colorAccent.copy(alpha = 0.05f),
                                        radius = size.width / 2
                                    )
                                    drawArc(
                                        color = colorAccent.copy(alpha = 0.7f),
                                        startAngle = -90f,
                                        sweepAngle = (quarter.quarterIndexInJuz / 8f) * 360f,
                                        useCenter = true
                                    )
                                }
                                Text(
                                    text = quarter.quarterIndexInJuz.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column {
                                Text(
                                    text = quarter.openingText + "...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "سورة ${quarter.surahName}، آية ${quarter.verseNumber}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(start = 4.dp)
                        ) {
                            Text(
                                text = "صفحة",
                                fontSize = 8.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Text(
                                text = quarter.pageNumber.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskSectionRow(
    title: String,
    surah: String,
    range: String,
    completed: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color,
    bgColor: Color
) {
    val quarters = remember(surah, range) { getQuartersForDisplay(surah, range) }
    var expanded by remember { mutableStateOf(false) }
    val hasQuarters = quarters.isNotEmpty()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, accentColor.copy(alpha = 0.2f)), RoundedCornerShape(10.dp))
            .clickable(enabled = hasQuarters) { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = bgColor.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        if (hasQuarters) {
                            Icon(
                                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "تفاصيل الأرباع",
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (surah.isNotEmpty()) "$surah - $range" else "فارغ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "تم",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Checkbox(
                        checked = completed,
                        onCheckedChange = onCheckedChange,
                        colors = CheckboxDefaults.colors(checkedColor = accentColor),
                        modifier = Modifier.testTag(title + "_checkbox")
                    )
                }
            }

            if (hasQuarters && expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                QuranQuartersListPreview(
                    title = "الأرباع المطلوبة للمراجعة",
                    quarters = quarters,
                    colorAccent = accentColor
                )
            }
        }
    }
}

// --- TAB 2: EDIT PLAN SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDropdownSelector(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                Icon(
                    imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                    contentDescription = "عرض الخيارات",
                    modifier = Modifier.clickable { expanded = !expanded }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            enabled = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = !expanded }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 280.dp)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 14.sp) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun EditTabScreen(viewModel: QuranViewModel) {
    val selectedIndex by viewModel.selectedDayIndex.collectAsStateWithLifecycle()
    val baseSchedule by viewModel.baseSchedule.collectAsStateWithLifecycle()

    val surahsList = remember { QuranMetadata.surahs }

    var memSurah by remember { mutableStateOf("البقرة") }
    var memPagesCount by remember { mutableStateOf("1") }

    // Near Revision States
    var nearRevType by remember { mutableStateOf("جزء") } // "جزء" or "سورة"
    var nearSelectedJuz by remember { mutableStateOf(1) } // 1 to 30
    var nearStartQuarter by remember { mutableStateOf(1) } // 1 to 8
    var nearEndQuarter by remember { mutableStateOf(8) } // 1 to 8

    var nearSelectedSurah by remember { mutableStateOf(surahsList.first()) }
    var nearSurahScope by remember { mutableStateOf("كاملة") } // "كاملة" or "أرباع"
    var nearStartQuarterInSurah by remember { mutableStateOf(1) }
    var nearEndQuarterInSurah by remember { mutableStateOf(1) }

    // Far Revision States
    var farRevType by remember { mutableStateOf("جزء") } // "جزء" or "سورة"
    var farSelectedJuz by remember { mutableStateOf(1) } // 1 to 30
    var farStartQuarter by remember { mutableStateOf(1) } // 1 to 8
    var farEndQuarter by remember { mutableStateOf(8) } // 1 to 8

    var farSelectedSurah by remember { mutableStateOf(surahsList.first()) }
    var farSurahScope by remember { mutableStateOf("كاملة") } // "كاملة" or "أرباع"
    var farStartQuarterInSurah by remember { mutableStateOf(1) }
    var farEndQuarterInSurah by remember { mutableStateOf(1) }

    // Load active day details when tab changes or selection changes
    LaunchedEffect(selectedIndex, baseSchedule) {
        val current = baseSchedule.getOrNull(selectedIndex)
        if (current != null) {
            memSurah = current.memSurah.ifEmpty { "البقرة" }
            memPagesCount = current.memRange.filter { it.isDigit() }.ifEmpty { "1" }

            // Parse near revision
            val parsedNear = parseSavedRevisionState(current.nearSurah, current.nearRange)
            nearRevType = parsedNear.type
            nearSelectedJuz = parsedNear.juzNum
            nearStartQuarter = parsedNear.startQuarter
            nearEndQuarter = parsedNear.endQuarter
            nearSelectedSurah = surahsList.find { it.name == parsedNear.surahName } ?: surahsList.first()
            nearSurahScope = parsedNear.surahScope
            nearStartQuarterInSurah = parsedNear.startQuarterInSurah
            nearEndQuarterInSurah = parsedNear.endQuarterInSurah

            // Parse far revision
            val parsedFar = parseSavedRevisionState(current.farSurah, current.farRange)
            farRevType = parsedFar.type
            farSelectedJuz = parsedFar.juzNum
            farStartQuarter = parsedFar.startQuarter
            farEndQuarter = parsedFar.endQuarter
            farSelectedSurah = surahsList.find { it.name == parsedFar.surahName } ?: surahsList.first()
            farSurahScope = parsedFar.surahScope
            farStartQuarterInSurah = parsedFar.startQuarterInSurah
            farEndQuarterInSurah = parsedFar.endQuarterInSurah
        }
    }

    // Dynamic quarter lists for live preview
    val nearJuzQuarters = remember(nearSelectedJuz) {
        QuranMetadata.quarters.filter { it.juzIndex == nearSelectedJuz }
    }
    val nearSelectedJuzQuartersList = remember(nearJuzQuarters, nearStartQuarter, nearEndQuarter) {
        val min = minOf(nearStartQuarter, nearEndQuarter)
        val max = maxOf(nearStartQuarter, nearEndQuarter)
        nearJuzQuarters.filter { it.quarterIndexInJuz in min..max }
    }

    val nearSurahQuarters = remember(nearSelectedSurah) {
        QuranMetadata.quarters.filter { it.surahName == nearSelectedSurah.name }
    }
    val nearSelectedSurahQuartersList = remember(nearSurahQuarters, nearSurahScope, nearStartQuarterInSurah, nearEndQuarterInSurah) {
        if (nearSurahScope == "كاملة") {
            nearSurahQuarters
        } else {
            if (nearSurahQuarters.isNotEmpty()) {
                val sIdx = nearStartQuarterInSurah.coerceIn(1, nearSurahQuarters.size)
                val eIdx = nearEndQuarterInSurah.coerceIn(1, nearSurahQuarters.size)
                val min = minOf(sIdx, eIdx)
                val max = maxOf(sIdx, eIdx)
                nearSurahQuarters.subList(min - 1, max)
            } else {
                emptyList()
            }
        }
    }

    val farJuzQuarters = remember(farSelectedJuz) {
        QuranMetadata.quarters.filter { it.juzIndex == farSelectedJuz }
    }
    val farSelectedJuzQuartersList = remember(farJuzQuarters, farStartQuarter, farEndQuarter) {
        val min = minOf(farStartQuarter, farEndQuarter)
        val max = maxOf(farStartQuarter, farEndQuarter)
        farJuzQuarters.filter { it.quarterIndexInJuz in min..max }
    }

    val farSurahQuarters = remember(farSelectedSurah) {
        QuranMetadata.quarters.filter { it.surahName == farSelectedSurah.name }
    }
    val farSelectedSurahQuartersList = remember(farSurahQuarters, farSurahScope, farStartQuarterInSurah, farEndQuarterInSurah) {
        if (farSurahScope == "كاملة") {
            farSurahQuarters
        } else {
            if (farSurahQuarters.isNotEmpty()) {
                val sIdx = farStartQuarterInSurah.coerceIn(1, farSurahQuarters.size)
                val eIdx = farEndQuarterInSurah.coerceIn(1, farSurahQuarters.size)
                val min = minOf(sIdx, eIdx)
                val max = maxOf(sIdx, eIdx)
                farSurahQuarters.subList(min - 1, max)
            } else {
                emptyList()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "تخصيص الأوراد الافتراضية لأيام الأسبوع",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            "اختر اليوم لتعديل ورده المتكرر:",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        // Day Selector Chips (Saturday to Friday)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            viewModel.daysArabic.forEachIndexed { idx, dayName ->
                val isSelected = idx == selectedIndex
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectDay(idx) },
                    label = { Text(dayName, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Divider(color = MaterialTheme.colorScheme.outlineVariant)

        // 1. Memorize Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "1. ورد الحفظ الجديد الافتراضي",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuranGreen
                )

                SimpleDropdownSelector(
                    label = "اختر السورة",
                    options = surahsList.map { it.name },
                    selectedOption = memSurah,
                    onOptionSelected = { memSurah = it }
                )

                OutlinedTextField(
                    value = memPagesCount,
                    onValueChange = { memPagesCount = it.filter { char -> char.isDigit() } },
                    label = { Text("عدد صفحات الحفظ الجديد") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )

                Surface(
                    color = if (isSystemInDarkTheme()) QuranGreen.copy(alpha = 0.25f) else QuranGreenLight.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "الورد المخطط: سورة $memSurah - $memPagesCount صفحات",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSystemInDarkTheme()) QuranGreenLight else QuranGreen,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // 2. Near Revision Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "2. ورد المراجعة القريبة الافتراضي",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuranGold
                )

                // Revision Type Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = nearRevType == "جزء",
                        onClick = { nearRevType = "جزء" },
                        label = { Text("مراجعة بالأجزاء", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuranGold,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = nearRevType == "سورة",
                        onClick = { nearRevType = "سورة" },
                        label = { Text("مراجعة بالسور", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuranGold,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (nearRevType == "جزء") {
                    SimpleDropdownSelector(
                        label = "اختر الجزء",
                        options = (1..30).map { "الجزء $it" },
                        selectedOption = "الجزء $nearSelectedJuz",
                        onOptionSelected = {
                            nearSelectedJuz = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 1
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SimpleDropdownSelector(
                            label = "من الربع",
                            options = (1..8).map { "الربع $it" },
                            selectedOption = "الربع $nearStartQuarter",
                            onOptionSelected = {
                                nearStartQuarter = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 1
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SimpleDropdownSelector(
                            label = "إلى الربع",
                            options = (1..8).map { "الربع $it" },
                            selectedOption = "الربع $nearEndQuarter",
                            onOptionSelected = {
                                nearEndQuarter = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 8
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Live Visual Preview
                    QuranQuartersListPreview(
                        title = "معاينة أرباع الجزء المحددة للمراجعة القريبة",
                        quarters = nearSelectedJuzQuartersList,
                        colorAccent = QuranGold
                    )
                } else {
                    SimpleDropdownSelector(
                        label = "اختر السورة",
                        options = surahsList.map { it.name },
                        selectedOption = nearSelectedSurah.name,
                        onOptionSelected = { name ->
                            nearSelectedSurah = surahsList.find { it.name == name } ?: surahsList.first()
                        }
                    )

                    SimpleDropdownSelector(
                        label = "نطاق المراجعة",
                        options = listOf("كاملة", "أرباع محددة من السورة"),
                        selectedOption = if (nearSurahScope == "كاملة") "كاملة" else "أرباع محددة من السورة",
                        onOptionSelected = {
                            nearSurahScope = if (it == "كاملة") "كاملة" else "أرباع"
                        }
                    )

                    if (nearSurahScope == "أرباع") {
                        if (nearSurahQuarters.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SimpleDropdownSelector(
                                    label = "من الربع",
                                    options = (1..nearSurahQuarters.size).map { "الربع $it" },
                                    selectedOption = "الربع $nearStartQuarterInSurah",
                                    onOptionSelected = {
                                        nearStartQuarterInSurah = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 1
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                SimpleDropdownSelector(
                                    label = "إلى الربع",
                                    options = (1..nearSurahQuarters.size).map { "الربع $it" },
                                    selectedOption = "الربع $nearEndQuarterInSurah",
                                    onOptionSelected = {
                                        nearEndQuarterInSurah = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 1
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            QuranQuartersListPreview(
                                title = "معاينة أرباع السورة المحددة للمراجعة القريبة",
                                quarters = nearSelectedSurahQuartersList,
                                colorAccent = QuranGold
                            )
                        } else {
                            Text(
                                text = "هذه السورة قصيرة ولا تحتوي على تقسيم أرباع، سيتم مراجعتها كاملة.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Far Revision Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "3. ورد المراجعة البعيدة الافتراضي",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = QuranBlue
                )

                // Revision Type Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = farRevType == "جزء",
                        onClick = { farRevType = "جزء" },
                        label = { Text("مراجعة بالأجزاء", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuranBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = farRevType == "سورة",
                        onClick = { farRevType = "سورة" },
                        label = { Text("مراجعة بالسور", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = QuranBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                if (farRevType == "جزء") {
                    SimpleDropdownSelector(
                        label = "اختر الجزء",
                        options = (1..30).map { "الجزء $it" },
                        selectedOption = "الجزء $farSelectedJuz",
                        onOptionSelected = {
                            farSelectedJuz = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 1
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SimpleDropdownSelector(
                            label = "من الربع",
                            options = (1..8).map { "الربع $it" },
                            selectedOption = "الربع $farStartQuarter",
                            onOptionSelected = {
                                farStartQuarter = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 1
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SimpleDropdownSelector(
                            label = "إلى الربع",
                            options = (1..8).map { "الربع $it" },
                            selectedOption = "الربع $farEndQuarter",
                            onOptionSelected = {
                                farEndQuarter = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 8
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Live Visual Preview
                    QuranQuartersListPreview(
                        title = "معاينة أرباع الجزء المحددة للمراجعة البعيدة",
                        quarters = farSelectedJuzQuartersList,
                        colorAccent = QuranBlue
                    )
                } else {
                    SimpleDropdownSelector(
                        label = "اختر السورة",
                        options = surahsList.map { it.name },
                        selectedOption = farSelectedSurah.name,
                        onOptionSelected = { name ->
                            farSelectedSurah = surahsList.find { it.name == name } ?: surahsList.first()
                        }
                    )

                    SimpleDropdownSelector(
                        label = "نطاق المراجعة",
                        options = listOf("كاملة", "أرباع محددة من السورة"),
                        selectedOption = if (farSurahScope == "كاملة") "كاملة" else "أرباع محددة من السورة",
                        onOptionSelected = {
                            farSurahScope = if (it == "كاملة") "كاملة" else "أرباع"
                        }
                    )

                    if (farSurahScope == "أرباع") {
                        if (farSurahQuarters.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SimpleDropdownSelector(
                                    label = "من الربع",
                                    options = (1..farSurahQuarters.size).map { "الربع $it" },
                                    selectedOption = "الربع $farStartQuarterInSurah",
                                    onOptionSelected = {
                                        farStartQuarterInSurah = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 1
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                SimpleDropdownSelector(
                                    label = "إلى الربع",
                                    options = (1..farSurahQuarters.size).map { "الربع $it" },
                                    selectedOption = "الربع $farEndQuarterInSurah",
                                    onOptionSelected = {
                                        farEndQuarterInSurah = it.filter { c -> c.isDigit() }.toIntOrNull() ?: 1
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            QuranQuartersListPreview(
                                title = "معاينة أرباع السورة المحددة للمراجعة البعيدة",
                                quarters = farSelectedSurahQuartersList,
                                colorAccent = QuranBlue
                            )
                        } else {
                            Text(
                                text = "هذه السورة قصيرة ولا تحتوي على تقسيم أرباع، سيتم مراجعتها كاملة.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Save Button
        Button(
            onClick = {
                val finalMemSurah = memSurah
                val finalMemRange = if (memPagesCount.isNotEmpty()) "$memPagesCount صفحات" else "1 صفحة"

                val finalNearSurah: String
                val finalNearRange: String
                if (nearRevType == "جزء") {
                    finalNearSurah = "الجزء $nearSelectedJuz"
                    val startQPage = nearJuzQuarters.find { it.quarterIndexInJuz == nearStartQuarter }?.pageNumber ?: 1
                    val endQPage = nearJuzQuarters.find { it.quarterIndexInJuz == nearEndQuarter }?.pageNumber ?: 1
                    val minPage = minOf(startQPage, endQPage)
                    val maxPage = maxOf(startQPage, endQPage)
                    finalNearRange = "أرباع $nearStartQuarter لـ $nearEndQuarter (ص $minPage لـ $maxPage)"
                } else {
                    finalNearSurah = nearSelectedSurah.name
                    if (nearSurahScope == "كاملة") {
                        finalNearRange = "كاملة (ص ${nearSelectedSurah.startPage} لـ ${nearSelectedSurah.endPage})"
                    } else {
                        val startQPage = nearSurahQuarters.getOrNull(nearStartQuarterInSurah - 1)?.pageNumber ?: nearSelectedSurah.startPage
                        val endQPage = nearSurahQuarters.getOrNull(nearEndQuarterInSurah - 1)?.pageNumber ?: nearSelectedSurah.endPage
                        val minPage = minOf(startQPage, endQPage)
                        val maxPage = maxOf(startQPage, endQPage)
                        finalNearRange = "أرباع $nearStartQuarterInSurah لـ $nearEndQuarterInSurah (ص $minPage لـ $maxPage)"
                    }
                }

                val finalFarSurah: String
                val finalFarRange: String
                if (farRevType == "جزء") {
                    finalFarSurah = "الجزء $farSelectedJuz"
                    val startQPage = farJuzQuarters.find { it.quarterIndexInJuz == farStartQuarter }?.pageNumber ?: 1
                    val endQPage = farJuzQuarters.find { it.quarterIndexInJuz == farEndQuarter }?.pageNumber ?: 1
                    val minPage = minOf(startQPage, endQPage)
                    val maxPage = maxOf(startQPage, endQPage)
                    finalFarRange = "أرباع $farStartQuarter لـ $farEndQuarter (ص $minPage لـ $maxPage)"
                } else {
                    finalFarSurah = farSelectedSurah.name
                    if (farSurahScope == "كاملة") {
                        finalFarRange = "كاملة (ص ${farSelectedSurah.startPage} لـ ${farSelectedSurah.endPage})"
                    } else {
                        val startQPage = farSurahQuarters.getOrNull(farStartQuarterInSurah - 1)?.pageNumber ?: farSelectedSurah.startPage
                        val endQPage = farSurahQuarters.getOrNull(farEndQuarterInSurah - 1)?.pageNumber ?: farSelectedSurah.endPage
                        val minPage = minOf(startQPage, endQPage)
                        val maxPage = maxOf(startQPage, endQPage)
                        finalFarRange = "أرباع $farStartQuarterInSurah لـ $farEndQuarterInSurah (ص $minPage لـ $maxPage)"
                    }
                }

                viewModel.saveCustomPlan(
                    selectedIndex,
                    finalMemSurah, finalMemRange,
                    finalNearSurah, finalNearRange,
                    finalFarSurah, finalFarRange
                )
                viewModel.setActiveTab("main_page")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_plan_button"),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Check, contentDescription = "حفظ")
            Spacer(modifier = Modifier.width(8.dp))
            Text("حفظ التعديلات والعودة للرئيسية", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}


// --- TAB 3: CALENDAR SCREEN ---
@Composable
fun CalendarTabScreen(viewModel: QuranViewModel) {
    val calendarVal by viewModel.calendarDate.collectAsStateWithLifecycle()
    val selectedDateStr by viewModel.selectedCalendarDateStr.collectAsStateWithLifecycle()
    val historyTracking by viewModel.allHistory.collectAsStateWithLifecycle()

    val year = calendarVal.get(Calendar.YEAR)
    val month = calendarVal.get(Calendar.MONTH)

    val monthName = viewModel.monthsArabic[month]

    val cells = remember(calendarVal) {
        getCalendarCells(calendarVal)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "تقويم المتابعة والتاريخ الكلي",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Monthly Header controller
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.changeMonth(-1) }) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "الشهر السابق")
                }
                Text(
                    text = "$monthName $year",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = { viewModel.changeMonth(1) }) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "الشهر التالي")
                }
            }
        }

        // Calendar Grid
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                // Day Names Header (Saturday to Friday)
                Row(modifier = Modifier.fillMaxWidth()) {
                    viewModel.daysArabic.forEach { day ->
                        Text(
                            text = day.take(3),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                // Days Grid (6 rows of 7 days)
                val chunkedCells = cells.chunked(7)
                chunkedCells.forEach { week ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        week.forEach { cell ->
                            if (cell.isPlaceholder) {
                                Box(modifier = Modifier.weight(1f))
                            } else {
                                val isSelected = cell.dateStr == selectedDateStr
                                val track = historyTracking.find { it.dateStr == cell.dateStr }
                                
                                val isCompleted = if (track != null && track.isConfigured) {
                                    track.isRest || (track.memDone && track.nearDone && track.farDone)
                                } else false

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                                isCompleted -> if (isSystemInDarkTheme()) QuranGreen.copy(alpha = 0.35f) else QuranGreenLight
                                                else -> MaterialTheme.colorScheme.background
                                            }
                                        )
                                        .border(
                                            BorderStroke(
                                                if (isSelected) 2.dp else 1.dp,
                                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                            ),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { viewModel.selectCalendarDayStr(cell.dateStr) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cell.dayNumber.toString(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isCompleted -> if (isSystemInDarkTheme()) QuranGreenLight else QuranGreen
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                        // Pad standard week if less than 7 days in trailing week row
                        if (week.size < 7) {
                            repeat(7 - week.size) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Preview box for selected historical day
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedDateStr == null) {
                    Text(
                        "اضغط على أي يوم في التقويم بالأعلى لعرض تقرير المتابعة",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "🔎 لم يتم اختيار يوم بعد.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                } else {
                    val track = historyTracking.find { it.dateStr == selectedDateStr }
                    
                    Text(
                        "تقرير تاريخ: $selectedDateStr",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (track == null || !track.isConfigured) {
                        Surface(
                            color = Color(0xFFECEFF1),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "⚠️ يوم فارغ تماماً",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF37474F)
                                )
                                Text(
                                    "لم يتم كتابة خطة أو التفاعل مع هذا اليوم بالتاريخ من الصفحة الرئيسية بعد.",
                                    fontSize = 12.sp,
                                    color = Color(0xFF546E7A)
                                )
                            }
                        }
                    } else {
                        val isOverallCompleted = track.isRest || (track.memDone && track.nearDone && track.farDone)
                        
                        Text(
                            text = when {
                                track.isRest -> "الحالة العامة: يوم راحة معتمد ☕"
                                isOverallCompleted -> "الحالة العامة: ✅ خطة مكتملة"
                                else -> "الحالة العامة: 🟡 خطة غير مكتملة"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOverallCompleted) QuranGreen else Color(0xFFE65100)
                        )

                        Divider(color = MaterialTheme.colorScheme.outlineVariant)

                        if (track.isRest) {
                            Text(
                                "يوم راحة مكرر معتمد من الأوراد.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        } else {
                            CalendarItemRow(
                                label = "📖 الحفظ الجديد:",
                                value = if (track.memSurah.isNotEmpty()) "${track.memSurah} - ${track.memRange}" else "فارغ",
                                done = track.memDone
                            )
                            CalendarItemRow(
                                label = "🔸 المراجعة القريبة:",
                                value = if (track.nearSurah.isNotEmpty()) "${track.nearSurah} - ${track.nearRange}" else "فارغ",
                                done = track.nearDone
                            )
                            CalendarItemRow(
                                label = "🔹 المراجعة البعيدة:",
                                value = if (track.farSurah.isNotEmpty()) "${track.farSurah} - ${track.farRange}" else "فارغ",
                                done = track.farDone
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarItemRow(label: String, value: String, done: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = if (done) {
                    if (isSystemInDarkTheme()) QuranGreen.copy(alpha = 0.25f) else QuranGreenLight
                } else {
                    if (isSystemInDarkTheme()) Color(0xFFC62828).copy(alpha = 0.2f) else Color(0xFFFFEBEE)
                }
            ) {
                Text(
                    text = if (done) "مكتمل ✓" else "غير مكتمل ❌",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (done) {
                        if (isSystemInDarkTheme()) QuranGreenLight else QuranGreen
                    } else {
                        if (isSystemInDarkTheme()) Color(0xFFFF8A80) else Color(0xFFC62828)
                    },
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

// Calendar cells calculator
fun getCalendarCells(calendar: Calendar): List<CalendarCell> {
    val temp = calendar.clone() as Calendar
    temp.set(Calendar.DAY_OF_MONTH, 1)
    val firstDayOfWeek = temp.get(Calendar.DAY_OF_WEEK)

    // Map standard Calendar DAY_OF_WEEK to Saturday-first index (0 to 6)
    // Sunday is 1, Monday is 2, ..., Saturday is 7
    val blankCellsCount = when (firstDayOfWeek) {
        Calendar.SATURDAY -> 0
        Calendar.SUNDAY -> 1
        Calendar.MONDAY -> 2
        Calendar.TUESDAY -> 3
        Calendar.WEDNESDAY -> 4
        Calendar.THURSDAY -> 5
        Calendar.FRIDAY -> 6
        else -> 0
    }

    val cells = mutableListOf<CalendarCell>()
    for (i in 0 until blankCellsCount) {
        cells.add(CalendarCell(isPlaceholder = true))
    }

    val daysInMonth = temp.getActualMaximum(Calendar.DAY_OF_MONTH)
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    for (day in 1..daysInMonth) {
        temp.set(Calendar.DAY_OF_MONTH, day)
        cells.add(
            CalendarCell(
                dayNumber = day,
                dateStr = sdf.format(temp.time),
                isPlaceholder = false
            )
        )
    }
    return cells
}

data class CalendarCell(
    val dayNumber: Int = 0,
    val dateStr: String = "",
    val isPlaceholder: Boolean = false
)
