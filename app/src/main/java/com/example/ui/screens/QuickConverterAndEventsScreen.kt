package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CalendarEvent
import com.example.domain.LunarCalendarEngine
import com.example.notifications.SmartReminderHelper
import com.example.ui.UiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.ScreenTitleBlock
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldSoft
import com.example.ui.theme.LocalAppSemanticColors
import com.example.ui.theme.PlayfairDisplayFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickConverterScreen(
    initialDay: Int,
    initialMonth: Int,
    initialYear: Int,
    onJumpToDateInCalendar: (Int, Int, Int) -> Unit,
    onCreateEventForDate: (Int, Int, Int, String) -> Unit
) {
    val semantic = LocalAppSemanticColors.current
    var conversionMode by remember { mutableIntStateOf(0) } // 0 = Dương -> Âm, 1 = Âm -> Dương
    var dayText by remember { mutableStateOf(initialDay.toString()) }
    var monthText by remember { mutableStateOf(initialMonth.toString()) }
    var yearText by remember { mutableStateOf(initialYear.toString()) }
    var isLeapMonth by remember { mutableStateOf(false) }

    val inputDay = (dayText.toIntOrNull() ?: 1).coerceIn(1, 31)
    val inputMonth = (monthText.toIntOrNull() ?: 1).coerceIn(1, 12)
    val inputYear = (yearText.toIntOrNull() ?: 2026).coerceIn(1900, 2100)

    val resolvedSolarTriple = remember(conversionMode, inputDay, inputMonth, inputYear, isLeapMonth) {
        if (conversionMode == 0) {
            val maxD = LunarCalendarEngine.getDaysInSolarMonth(inputMonth, inputYear)
            Triple(inputDay.coerceAtMost(maxD), inputMonth, inputYear)
        } else {
            LunarCalendarEngine.lunarToSolar(
                inputDay.coerceAtMost(30),
                inputMonth,
                inputYear,
                isLeapMonth
            )
        }
    }

    val resultDetail = remember(resolvedSolarTriple) {
        LunarCalendarEngine.getDayDetail(
            resolvedSolarTriple.first,
            resolvedSolarTriple.second,
            resolvedSolarTriple.third
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("converter_screen_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ScreenTitleBlock(
                    eyebrow = "Công cụ tra cứu",
                    title = "Đổi Ngày Âm & Dương",
                    subtitle = "Chuyển đổi hai chiều chuẩn múi giờ Việt Nam (UTC+7) với đầy đủ Can Chi và Tiết Khí."
                )
            }

            // Direction selector
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = conversionMode == 0,
                        onClick = { conversionMode = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mode_solar_to_lunar")
                    ) {
                        Text("Dương → Âm", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = conversionMode == 1,
                        onClick = { conversionMode = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mode_lunar_to_solar")
                    ) {
                        Text("Âm → Dương", maxLines = 1)
                    }
                }
            }

            // Input Card
            item {
                EditorialCard(cornerRadius = 22) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionHeaderRow(
                            icon = if (conversionMode == 0) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                            title = if (conversionMode == 0) "Nhập ngày Dương lịch" else "Nhập ngày Âm lịch",
                            subtitle = "Khoảng năm hỗ trợ từ 1900 đến 2100",
                            iconTint = if (conversionMode == 0) semantic.goldAccent else MaterialTheme.colorScheme.primary,
                            iconContainerColor = if (conversionMode == 0) semantic.goldContainer else MaterialTheme.colorScheme.primaryContainer
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = dayText,
                                onValueChange = { if (it.length <= 2) dayText = it.filter(Char::isDigit) },
                                label = { Text("Ngày") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("converter_day_input")
                            )
                            OutlinedTextField(
                                value = monthText,
                                onValueChange = { if (it.length <= 2) monthText = it.filter(Char::isDigit) },
                                label = { Text("Tháng") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("converter_month_input")
                            )
                            OutlinedTextField(
                                value = yearText,
                                onValueChange = { if (it.length <= 4) yearText = it.filter(Char::isDigit) },
                                label = { Text("Năm") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .testTag("converter_year_input")
                            )
                        }

                        if (conversionMode == 1) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Tháng nhuận Âm lịch",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Switch(
                                        checked = isLeapMonth,
                                        onCheckedChange = { isLeapMonth = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dual Conversion Result Card
            item {
                EditorialCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    cornerRadius = 24
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "KẾT QUẢ CHUYỂN ĐỔI",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Side-by-side Solar & Lunar result panels
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.WbSunny,
                                            contentDescription = null,
                                            tint = semantic.goldAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "DƯƠNG LỊCH",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${resultDetail.solarDay.toString().padStart(2, '0')}/${resultDetail.solarMonth.toString().padStart(2, '0')}",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontFamily = PlayfairDisplayFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${resultDetail.dayOfWeekName}, ${resultDetail.solarYear}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.45f))
                            ) {
                                Box(
                                    modifier = Modifier.background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF4A1019), Color(0xFF1A1228))
                                        )
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        val leapStr = if (resultDetail.lunarDate.isLeapMonth) " (Nhuận)" else ""
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Bedtime,
                                                contentDescription = null,
                                                tint = ImperialGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "ÂM LỊCH$leapStr",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ImperialGold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${resultDetail.lunarDate.day.toString().padStart(2, '0')}/${resultDetail.lunarDate.month.toString().padStart(2, '0')}",
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontFamily = PlayfairDisplayFontFamily
                                            ),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Năm ${resultDetail.canChiYear}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ImperialGoldSoft,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface) {
                                Text(
                                    text = "Ngày ${resultDetail.canChiDay}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface) {
                                Text(
                                    text = "Tháng ${resultDetail.canChiMonth}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface) {
                                Text(
                                    text = "Tiết ${resultDetail.tietKhi}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = semantic.goldContainer) {
                                Text(
                                    text = resultDetail.dayQualityLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = semantic.onGoldContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (resultDetail.holidays.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Celebration,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = resultDetail.holidays.joinToString(" • ") { it.title },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onJumpToDateInCalendar(
                                        resultDetail.solarDay,
                                        resultDetail.solarMonth,
                                        resultDetail.solarYear
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("jump_converted_date_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Xem trên Lịch")
                            }
                            OutlinedButton(
                                onClick = {
                                    val defaultTitle = resultDetail.holidays.firstOrNull()?.title
                                        ?: "Sự kiện ${resultDetail.lunarDate.day}/${resultDetail.lunarDate.month} Âm lịch"
                                    onCreateEventForDate(
                                        resultDetail.solarDay,
                                        resultDetail.solarMonth,
                                        resultDetail.solarYear,
                                        defaultTitle
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("create_event_from_converter_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tạo sự kiện")
                            }
                        }
                    }
                }
            }

            // Quick Cultural Presets
            item {
                EditorialCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    cornerRadius = 22
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Chọn nhanh các mốc Lễ Tết Âm Lịch",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val presets = listOf(
                            Triple("Mùng 1 Tết", 1, 1),
                            Triple("Rằm Tháng Giêng", 15, 1),
                            Triple("Giỗ Tổ Hùng Vương (10/3)", 10, 3),
                            Triple("Lễ Phật Đản (15/4)", 15, 4),
                            Triple("Lễ Vu Lan (15/7)", 15, 7),
                            Triple("Tết Trung Thu (15/8)", 15, 8),
                            Triple("Ông Công Ông Táo (23/12)", 23, 12)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presets.forEach { (label, lDay, lMonth) ->
                                FilterChip(
                                    selected = conversionMode == 1 && inputDay == lDay && inputMonth == lMonth,
                                    onClick = {
                                        conversionMode = 1
                                        dayText = lDay.toString()
                                        monthText = lMonth.toString()
                                    },
                                    label = { Text(label) },
                                    shape = RoundedCornerShape(50)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventsAndRemindersScreen(
    eventsState: UiState<List<CalendarEvent>>,
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    isSignedIn: Boolean = false,
    onRequestSignIn: () -> Unit = {},
    onAddEvent: (String, String, Int, Int, Int, Boolean, String, Long) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onSyncToGoogle: (CalendarEvent) -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedCategoryFilter by remember { mutableStateOf("all") }

    val events = (eventsState as? UiState.Success)?.data ?: emptyList()
    val filteredEvents = remember(events, selectedCategoryFilter) {
        if (selectedCategoryFilter == "all") events
        else events.filter { it.category == selectedCategoryFilter }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("events_screen_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ScreenTitleBlock(
                    eyebrow = "Nhắc nhở cá nhân",
                    title = "Sự Kiện & Giỗ Chạp",
                    subtitle = "Quản lý ngày Giỗ, sinh nhật Âm lịch và lịch hẹn ngay trên thiết bị hoặc đồng bộ đám mây.",
                    trailing = {
                        Button(
                            onClick = { showCreateDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_add_event_dialog_btn")
                        ) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Thêm")
                        }
                    }
                )
            }

            if (!isSignedIn) {
                item {
                    EditorialCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        cornerRadius = 18
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudUpload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Đang lưu cục bộ trên thiết bị",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Đăng nhập Google để sao lưu và khôi phục sự kiện mọi lúc.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = onRequestSignIn,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("events_sign_in_prompt_btn")
                            ) {
                                Text("Đăng nhập")
                            }
                        }
                    }
                }
            }

            // Smart Reminder Banner
            item {
                val semantic = LocalAppSemanticColors.current
                EditorialCard(
                    containerColor = semantic.goldContainer,
                    borderColor = semantic.goldAccent.copy(alpha = 0.28f),
                    cornerRadius = 18
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = semantic.goldAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Trợ lý nhắc Mùng 1, Rằm & Giỗ Tết",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = semantic.onGoldContainer
                            )
                            Text(
                                text = "Nhắc sớm ngày Hoàng Đạo, Tiết Khí và lịch hẹn cá nhân.",
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.onGoldContainer.copy(alpha = 0.88f)
                            )
                        }
                        TextButton(
                            onClick = {
                                onRequestNotificationPermission()
                                SmartReminderHelper.triggerSmartDailyBriefing(context)
                            },
                            modifier = Modifier.testTag("test_smart_notification_btn")
                        ) {
                            Text("Báo thử", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Category Filter FlowRow
            item {
                val filters = listOf(
                    "all" to "Tất cả",
                    "holiday" to "Ngày Lễ",
                    "ancestral" to "Giỗ Chạp",
                    "anniversary" to "Kỷ Niệm",
                    "work" to "Công Việc",
                    "personal" to "Cá Nhân"
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    filters.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedCategoryFilter == key,
                            onClick = { selectedCategoryFilter = key },
                            label = { Text(label) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }

            if (filteredEvents.isEmpty()) {
                item {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_empty_events_1798124250290)
                    } else {
                        null
                    }
                    EditorialCard(cornerRadius = 24) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AsyncImage(
                                model = R.drawable.img_empty_events_1798124250290,
                                contentDescription = "Minh họa cuộn lịch và hoa sen Việt Nam",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .widthIn(max = 220.dp)
                                    .fillMaxWidth(0.7f)
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Chưa có sự kiện nào trong mục này",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Thêm ngày Giỗ, sinh nhật Âm lịch hoặc cuộc hẹn quan trọng để ứng dụng tự động tính ngày lặp lại và nhắc nhở đúng lúc.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tạo sự kiện đầu tiên")
                            }
                        }
                    }
                }
            } else {
                items(filteredEvents, key = { it.id.ifEmpty { it.title } }) { event ->
                    EventItemCard(
                        event = event,
                        onSyncGoogle = {
                            SmartReminderHelper.openGoogleCalendarInsertIntent(context, event)
                            onSyncToGoogle(event)
                        },
                        onShare = {
                            SmartReminderHelper.shareScheduleViaPlatform(
                                context = context,
                                title = event.title,
                                solarDateDisplay = "${event.solarDay}/${event.solarMonth}/${event.solarYear}",
                                lunarDateDisplay = "${event.lunarDay}/${event.lunarMonth}/${event.lunarYear} Âm lịch",
                                notes = event.notes
                            )
                        },
                        onDelete = {
                            if (event.id.isNotBlank()) onDeleteEvent(event.id)
                        }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateEventDialog(
            initialSolarDay = selectedDay,
            initialSolarMonth = selectedMonth,
            initialSolarYear = selectedYear,
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, notes, d, m, y, isLunarRec, cat, remMins ->
                onAddEvent(title, notes, d, m, y, isLunarRec, cat, remMins)
                showCreateDialog = false
            }
        )
    }
}

private data class CategoryStyle(
    val label: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun categoryStyleFor(category: String): CategoryStyle {
    val semantic = LocalAppSemanticColors.current
    return when (category) {
        "holiday" -> CategoryStyle("Ngày Lễ", Icons.Rounded.Celebration, semantic.goldAccent)
        "ancestral" -> CategoryStyle("Giỗ Chạp", Icons.Rounded.AutoAwesome, MaterialTheme.colorScheme.primary)
        "anniversary" -> CategoryStyle("Kỷ Niệm", Icons.Rounded.Favorite, MaterialTheme.colorScheme.tertiary)
        "work" -> CategoryStyle("Công Việc", Icons.Rounded.Work, MaterialTheme.colorScheme.secondary)
        else -> CategoryStyle("Cá Nhân", Icons.Rounded.Person, semantic.positive)
    }
}

@Composable
private fun EventItemCard(
    event: CalendarEvent,
    onSyncGoogle: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val style = categoryStyleFor(event.category)

    EditorialCard(cornerRadius = 20) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left color category accent bar
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(style.accent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = style.accent.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = style.icon,
                                        contentDescription = null,
                                        tint = style.accent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = style.accent
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (event.isLunarRecurring) "Lặp Âm lịch" else "Dương lịch",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Âm ${event.lunarDay}/${event.lunarMonth}/${event.lunarYear}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "  •  ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = LocalAppSemanticColors.current.goldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Dương ${event.solarDay}/${event.solarMonth}/${event.solarYear}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (event.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = event.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Xóa sự kiện",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSyncGoogle,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventAvailable,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (event.syncedToGoogle) "Đã đồng bộ" else "Google Lịch")
                    }

                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Chia sẻ sự kiện",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateEventDialog(
    initialSolarDay: Int,
    initialSolarMonth: Int,
    initialSolarYear: Int,
    initialTitle: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, Int, Int, Boolean, String, Long) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var notes by remember { mutableStateOf("") }
    var dayStr by remember { mutableStateOf(initialSolarDay.toString()) }
    var monthStr by remember { mutableStateOf(initialSolarMonth.toString()) }
    var yearStr by remember { mutableStateOf(initialSolarYear.toString()) }
    var isLunarRecurring by remember { mutableStateOf(true) }
    var category by remember { mutableStateOf("ancestral") }

    val y = (yearStr.toIntOrNull() ?: initialSolarYear).coerceIn(1900, 2100)
    val m = (monthStr.toIntOrNull() ?: initialSolarMonth).coerceIn(1, 12)
    val maxDayInMonth = remember(m, y) { LunarCalendarEngine.getDaysInSolarMonth(m, y) }
    val d = (dayStr.toIntOrNull() ?: initialSolarDay).coerceIn(1, maxDayInMonth)
    val previewLunar = remember(d, m, y) { LunarCalendarEngine.solarToLunar(d, m, y) }

    val categories = listOf(
        "ancestral" to "Giỗ Chạp",
        "holiday" to "Ngày Lễ",
        "anniversary" to "Kỷ Niệm",
        "work" to "Công Việc",
        "personal" to "Cá Nhân"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Thêm Sự Kiện Mới",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlayfairDisplayFontFamily
                ),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên sự kiện (VD: Giỗ Ông Nội)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_event_title_input")
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Ghi chú chi tiết") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Phân loại sự kiện",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { (key, label) ->
                        FilterChip(
                            selected = category == key,
                            onClick = { category = key },
                            label = { Text(label) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayStr,
                        onValueChange = { dayStr = it.filter(Char::isDigit).take(2) },
                        label = { Text("Ngày DL") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = monthStr,
                        onValueChange = { monthStr = it.filter(Char::isDigit).take(2) },
                        label = { Text("Tháng DL") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = yearStr,
                        onValueChange = { yearStr = it.filter(Char::isDigit).take(4) },
                        label = { Text("Năm DL") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.25f),
                        singleLine = true
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Âm lịch: ${previewLunar.day}/${previewLunar.month}/${previewLunar.year} (${LunarCalendarEngine.getCanChiYear(previewLunar.year)})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nhắc định kỳ hàng năm theo Âm lịch",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = isLunarRecurring,
                        onCheckedChange = { isLunarRecurring = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, notes, d, m, y, isLunarRecurring, category, 60L)
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("dialog_save_event_btn")
            ) {
                Text("Lưu sự kiện")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
