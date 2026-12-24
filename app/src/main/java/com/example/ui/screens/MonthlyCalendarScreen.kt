package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CalendarEvent
import com.example.data.remote.CalendarSyncStatus
import com.example.domain.DayDetailInfo
import com.example.domain.LunarCalendarEngine
import com.example.notifications.SmartReminderHelper
import com.example.ui.components.EditorialCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldSoft
import com.example.ui.theme.LocalAppSemanticColors
import com.example.ui.theme.PlayfairDisplayFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthlyCalendarScreen(
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    todayTriple: Triple<Int, Int, Int> = LunarCalendarEngine.getDeviceDateInVietnam(),
    syncStatus: CalendarSyncStatus? = null,
    isSyncingOfficialDate: Boolean = false,
    dataVersion: Int = 0,
    events: List<CalendarEvent>,
    onSelectDate: (Int, Int, Int) -> Unit,
    onNavigateMonth: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onSyncOfficialDate: () -> Unit = {},
    onOpenQuickConverter: () -> Unit,
    onOpenAddEventDialog: () -> Unit,
    onSyncEventToGoogle: (CalendarEvent) -> Unit
) {
    val context = LocalContext.current
    val dayDetail = remember(selectedDay, selectedMonth, selectedYear, dataVersion) {
        LunarCalendarEngine.getDayDetail(selectedDay, selectedMonth, selectedYear)
    }

    val dayEvents = remember(selectedDay, selectedMonth, selectedYear, events, dataVersion) {
        events.filter { evt ->
            val matchesSolar = evt.solarDay.toInt() == selectedDay &&
                    evt.solarMonth.toInt() == selectedMonth &&
                    (evt.isLunarRecurring || evt.solarYear.toInt() == selectedYear)
            val matchesLunar = evt.isLunarRecurring &&
                    evt.lunarDay.toInt() == dayDetail.lunarDate.day &&
                    evt.lunarMonth.toInt() == dayDetail.lunarDate.month
            matchesSolar || matchesLunar
        }
    }

    val upcomingHolidays = remember(selectedDay, selectedMonth, selectedYear, dataVersion) {
        LunarCalendarEngine.getAllUpcomingHolidays(selectedDay, selectedMonth, selectedYear, count = 6)
    }

    var showMonthYearPicker by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("monthly_calendar_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Editorial Lacquer Hero Dual Lunar-Solar Card
            item {
                HeroDayBannerCard(
                    dayDetail = dayDetail,
                    syncStatus = syncStatus,
                    todayTriple = todayTriple,
                    isSyncing = isSyncingOfficialDate,
                    onJumpToToday = onJumpToToday,
                    onSyncOfficialDate = onSyncOfficialDate,
                    onOpenQuickConverter = onOpenQuickConverter
                )
            }

            // 2. Interactive Month Grid Card
            item {
                MonthCalendarGridCard(
                    selectedDay = selectedDay,
                    selectedMonth = selectedMonth,
                    selectedYear = selectedYear,
                    todayTriple = todayTriple,
                    dataVersion = dataVersion,
                    events = events,
                    onSelectDate = onSelectDate,
                    onNavigateMonth = onNavigateMonth,
                    onOpenMonthYearPicker = { showMonthYearPicker = true }
                )
            }

            // 3. Selected Day Auspicious Hours & Can Chi Detail Card
            item {
                SelectedDayInsightCard(
                    dayDetail = dayDetail,
                    onAddEventClick = onOpenAddEventDialog,
                    onShareDayClick = {
                        val solarStr = "${dayDetail.dayOfWeekName}, ${dayDetail.solarDay}/${dayDetail.solarMonth}/${dayDetail.solarYear}"
                        val lunarStr = "${dayDetail.lunarDate.day}/${dayDetail.lunarDate.month}/${dayDetail.lunarDate.year} (${dayDetail.canChiYear})"
                        val notes = "Ngày ${dayDetail.canChiDay}, Tháng ${dayDetail.canChiMonth} • Tiết ${dayDetail.tietKhi} • ${dayDetail.dayQualityLabel}"
                        SmartReminderHelper.shareScheduleViaPlatform(
                            context = context,
                            title = dayDetail.holidays.firstOrNull()?.title ?: "Lịch Âm Dương Ngày ${dayDetail.solarDay}/${dayDetail.solarMonth}",
                            solarDateDisplay = solarStr,
                            lunarDateDisplay = lunarStr,
                            notes = notes
                        )
                    }
                )
            }

            // 4. Personal Events on Selected Day
            if (dayEvents.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        icon = Icons.Rounded.EventAvailable,
                        title = "Sự kiện cá nhân trong ngày",
                        subtitle = "${dayEvents.size} lịch nhắc vào ${dayDetail.solarDay}/${dayDetail.solarMonth}"
                    )
                }
                items(dayEvents, key = { it.id.ifEmpty { it.title } }) { evt ->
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = evt.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Âm ${evt.lunarDay}/${evt.lunarMonth} • Dương ${evt.solarDay}/${evt.solarMonth}/${evt.solarYear}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                                if (evt.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = evt.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            FilledTonalButton(
                                onClick = {
                                    SmartReminderHelper.openGoogleCalendarInsertIntent(context, evt)
                                    onSyncEventToGoogle(evt)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("sync_google_btn_${evt.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventAvailable,
                                    contentDescription = "Đồng bộ Google Calendar",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (evt.syncedToGoogle) "Đã đồng bộ" else "Google Lịch")
                            }
                        }
                    }
                }
            }

            // 5. Upcoming Holidays & Lunar Milestones
            item {
                SectionHeaderRow(
                    icon = Icons.Rounded.Star,
                    title = "Ngày Lễ & Mùng 1 / Rằm Sắp Tới",
                    subtitle = "Chạm vào từng mốc để nhảy nhanh tới ngày đó",
                    iconTint = LocalAppSemanticColors.current.goldAccent,
                    iconContainerColor = LocalAppSemanticColors.current.goldContainer,
                    trailing = {
                        AssistChip(
                            onClick = {
                                SmartReminderHelper.triggerSmartDailyBriefing(context)
                            },
                            label = { Text("Báo thử", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("smart_briefing_chip")
                        )
                    }
                )
            }

            items(upcomingHolidays) { (info, holiday) ->
                val daysAway = LunarCalendarEngine.daysBetweenSolarDates(
                    selectedDay, selectedMonth, selectedYear,
                    info.solarDay, info.solarMonth, info.solarYear
                )
                val countdownLabel = when {
                    daysAway <= 0 -> "Hôm nay"
                    daysAway == 1 -> "Ngày mai"
                    else -> "Còn $daysAway ngày"
                }
                val accentColor = if (holiday.isLunar) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                val accentBg = if (holiday.isLunar) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer

                EditorialCard(
                    cornerRadius = 18,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            onSelectDate(info.solarDay, info.solarMonth, info.solarYear)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mini tear-off calendar badge
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = accentBg,
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                            modifier = Modifier.width(60.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(accentColor)
                                        .padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "TH ${info.solarMonth}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = if (holiday.isLunar) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary
                                    )
                                }
                                Text(
                                    text = info.solarDay.toString().padStart(2, '0'),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = PlayfairDisplayFontFamily
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Text(
                                    text = "${info.lunarDate.day}/${info.lunarDate.month} ÂL",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = holiday.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${info.dayOfWeekName} • ${holiday.description}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (daysAway == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = countdownLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (daysAway == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMonthYearPicker) {
        MonthYearQuickPickerDialog(
            initialMonth = selectedMonth,
            initialYear = selectedYear,
            onDismiss = { showMonthYearPicker = false },
            onConfirm = { newMonth, newYear ->
                showMonthYearPicker = false
                onSelectDate(selectedDay, newMonth, newYear)
            }
        )
    }
}

@Composable
private fun HeroDayBannerCard(
    dayDetail: DayDetailInfo,
    syncStatus: CalendarSyncStatus?,
    todayTriple: Triple<Int, Int, Int>,
    isSyncing: Boolean,
    onJumpToToday: () -> Unit,
    onSyncOfficialDate: () -> Unit,
    onOpenQuickConverter: () -> Unit
) {
    val isOnline = syncStatus?.isOnline == true
    val todayFormatted = String.format("%02d/%02d/%04d", todayTriple.first, todayTriple.second, todayTriple.third)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_lunar_banner_1798124251535)
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("official_data_source_card"),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Generated Vietnamese Lacquer & Moonlight Hero Artwork loaded via Coil
            AsyncImage(
                model = R.drawable.img_lunar_banner_1798124251535,
                contentDescription = "Hình nền sơn mài trăng vàng và núi non Việt Nam",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            // Subtle directional scrim so typography stays crisp without hiding the moon & drum art
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xCC21060B),
                                Color(0x881A0B14),
                                Color(0x330B0D16)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x400A0C14),
                                Color.Transparent,
                                Color(0xCC0A0D16)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Top Row: Weekday/Month Eyebrow + Compact Action Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = "${dayDetail.dayOfWeekName.uppercase()} • TH ${dayDetail.solarMonth}/${dayDetail.solarYear}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ImperialGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AssistChip(
                            onClick = onJumpToToday,
                            label = {
                                Text(
                                    "Hôm nay",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = ImperialGold,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = Color.Black.copy(alpha = 0.48f)
                            ),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier.testTag("jump_today_chip")
                        )
                        AssistChip(
                            onClick = onOpenQuickConverter,
                            label = {
                                Text(
                                    "Đổi",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    tint = ImperialGold,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = Color.Black.copy(alpha = 0.48f)
                            ),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier.testTag("quick_convert_chip")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Main Dual Display with smooth crossfade when changing dates
                AnimatedContent(
                    targetState = dayDetail,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "hero_day_animated"
                ) { detail ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Editorial Solar Day
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.WbSunny,
                                    contentDescription = null,
                                    tint = ImperialGoldSoft,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "DƯƠNG LỊCH",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ImperialGoldSoft,
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = detail.solarDay.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 62.sp,
                                    lineHeight = 66.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            // Thin decorative gold rule
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(ImperialGold)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (detail.holidays.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFFB49A),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = detail.holidays.first().title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFC6B3),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = ImperialGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Tiết ${detail.tietKhi} • ${detail.saoHoangDao}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Right: Framed Lacquer Lunar Date Glass Card
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xB30D111C),
                            border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                val leapLabel = if (detail.lunarDate.isLeapMonth) " • NHUẬN" else ""
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bedtime,
                                        contentDescription = null,
                                        tint = ImperialGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "ÂM LỊCH$leapLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ImperialGold,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${detail.lunarDate.day.toString().padStart(2, '0')} / ${detail.lunarDate.month.toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontSize = 30.sp,
                                        lineHeight = 36.sp
                                    ),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ImperialGold.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "Ngày ${detail.canChiDay}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ImperialGoldSoft,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${detail.canChiMonth} • ${detail.canChiYear}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Data Source Status Strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.48f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            when {
                                isSyncing -> CircularProgressIndicator(
                                    modifier = Modifier.size(13.dp),
                                    strokeWidth = 2.dp,
                                    color = ImperialGold
                                )
                                isOnline -> Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = null,
                                    tint = Color(0xFF6EE7B7),
                                    modifier = Modifier.size(14.dp)
                                )
                                else -> Icon(
                                    imageVector = Icons.Rounded.Smartphone,
                                    contentDescription = null,
                                    tint = ImperialGoldSoft,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isSyncing -> "Đang đồng bộ trực tuyến..."
                                    isOnline -> "Trực tuyến • $todayFormatted"
                                    else -> "Ngoại tuyến (Giờ máy) • $todayFormatted"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFECEFF4),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(ImperialGold.copy(alpha = 0.2f))
                                .clickable(enabled = !isSyncing) { onSyncOfficialDate() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("sync_official_source_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Tra trực tuyến",
                                tint = ImperialGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSyncing) "Đang tải" else "Đồng bộ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ImperialGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthCalendarGridCard(
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    todayTriple: Triple<Int, Int, Int>,
    dataVersion: Int,
    events: List<CalendarEvent>,
    onSelectDate: (Int, Int, Int) -> Unit,
    onNavigateMonth: (Int) -> Unit,
    onOpenMonthYearPicker: () -> Unit
) {
    val semantic = LocalAppSemanticColors.current
    val todayDay = todayTriple.first
    val todayMonth = todayTriple.second
    val todayYear = todayTriple.third

    val daysInMonth = LunarCalendarEngine.getDaysInSolarMonth(selectedMonth, selectedYear)
    val firstDayJd = LunarCalendarEngine.jdFromDate(1, selectedMonth, selectedYear)
    val sundayBasedDow = ((firstDayJd + 1) % 7 + 7) % 7
    val leadingEmptyCells = if (sundayBasedDow == 0) 6 else sundayBasedDow - 1

    EditorialCard(cornerRadius = 24) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Month Switcher Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = { onNavigateMonth(-1) },
                        modifier = Modifier.testTag("prev_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Tháng trước"
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenMonthYearPicker() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("open_month_year_picker_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Tháng $selectedMonth, $selectedYear",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlayfairDisplayFontFamily
                            ),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Chọn nhanh tháng năm",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    val midLunar = remember(selectedMonth, selectedYear, dataVersion) {
                        LunarCalendarEngine.solarToLunar(15, selectedMonth, selectedYear)
                    }
                    Text(
                        text = "Tháng ${midLunar.month} Âm lịch • Năm ${LunarCalendarEngine.getCanChiYear(midLunar.year)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = { onNavigateMonth(1) },
                        modifier = Modifier.testTag("next_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Tháng sau"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Weekday Header Strip
            val weekHeaders = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    weekHeaders.forEachIndexed { index, label ->
                        Text(
                            text = label,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = when (index) {
                                6 -> MaterialTheme.colorScheme.primary
                                5 -> semantic.goldAccent
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Cells
            val totalSlots = leadingEmptyCells + daysInMonth
            val rows = (totalSlots + 6) / 7

            for (row in 0 until rows) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNum = cellIndex - leadingEmptyCells + 1
                        if (dayNum in 1..daysInMonth) {
                            val cellDetail = remember(dayNum, selectedMonth, selectedYear, dataVersion) {
                                LunarCalendarEngine.getDayDetail(dayNum, selectedMonth, selectedYear)
                            }
                            val lunar = cellDetail.lunarDate
                            val isSelected = dayNum == selectedDay
                            val isToday = dayNum == todayDay && selectedMonth == todayMonth && selectedYear == todayYear
                            val isMung1OrRam = lunar.day == 1 || lunar.day == 15
                            val isHoangDao = cellDetail.isGoodDay
                            val hasUserEvent = events.any {
                                (it.solarDay.toInt() == dayNum && it.solarMonth.toInt() == selectedMonth) ||
                                        (it.isLunarRecurring && it.lunarDay.toInt() == lunar.day && it.lunarMonth.toInt() == lunar.month)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                            isMung1OrRam -> semantic.goldContainer.copy(alpha = 0.5f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (isToday && !isSelected) {
                                            Modifier.border(
                                                1.5.dp,
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(14.dp)
                                            )
                                        } else Modifier
                                    )
                                    .clickable {
                                        onSelectDate(dayNum, selectedMonth, selectedYear)
                                    }
                                    .padding(vertical = 4.dp)
                                    .testTag("calendar_day_$dayNum"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isSelected || isToday || col == 6) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            col == 6 -> MaterialTheme.colorScheme.primary
                                            col == 5 -> semantic.goldAccent
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    val lunarLabel = if (lunar.day == 1 || dayNum == 1) "${lunar.day}/${lunar.month}" else lunar.day.toString()
                                    Text(
                                        text = lunarLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        fontWeight = if (isMung1OrRam) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                                            isMung1OrRam -> semantic.goldAccent
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.height(5.dp)
                                    ) {
                                        if (isHoangDao) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                        else semantic.goldAccent
                                                    )
                                            )
                                        }
                                        if (hasUserEvent || cellDetail.holidays.any { it.isMajorHoliday }) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                        else MaterialTheme.colorScheme.primary
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            // Legend Row (wraps gracefully on compact devices)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LegendDotItem(color = semantic.goldAccent, label = "Hoàng Đạo")
                LegendDotItem(color = MaterialTheme.colorScheme.primary, label = "Lễ Tết / Sự kiện")
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = semantic.goldContainer
                ) {
                    Text(
                        text = "Mùng 1 / Rằm",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = semantic.onGoldContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDotItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthYearQuickPickerDialog(
    initialMonth: Int,
    initialYear: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var pickedMonth by remember { mutableIntStateOf(initialMonth) }
    var pickedYear by remember { mutableIntStateOf(initialYear) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Chọn Nhanh Tháng & Năm",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlayfairDisplayFontFamily
                ),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { pickedYear = (pickedYear - 1).coerceAtLeast(1900) }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Năm trước")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Năm $pickedYear",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = LunarCalendarEngine.getCanChiYear(pickedYear),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { pickedYear = (pickedYear + 1).coerceAtMost(2100) }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Năm sau")
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (m in 1..12) {
                        FilterChip(
                            selected = pickedMonth == m,
                            onClick = { pickedMonth = m },
                            label = { Text("Th $m") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(pickedMonth, pickedYear) },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Xem lịch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Đóng")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectedDayInsightCard(
    dayDetail: DayDetailInfo,
    onAddEventClick: () -> Unit,
    onShareDayClick: () -> Unit
) {
    val semantic = LocalAppSemanticColors.current
    val badgeBg = if (dayDetail.isGoodDay) semantic.goldContainer else MaterialTheme.colorScheme.surfaceVariant
    val badgeFg = if (dayDetail.isGoodDay) semantic.onGoldContainer else MaterialTheme.colorScheme.onSurfaceVariant

    EditorialCard(cornerRadius = 24) {
        Column(modifier = Modifier.padding(18.dp)) {
            SectionHeaderRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "Thông Tin Ngày Tốt Xấu",
                subtitle = "Chi tiết phong thủy & giờ lành ${dayDetail.solarDay}/${dayDetail.solarMonth}/${dayDetail.solarYear}",
                iconTint = if (dayDetail.isGoodDay) semantic.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                iconContainerColor = badgeBg,
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg
                    ) {
                        Text(
                            text = if (dayDetail.isGoodDay) "Hoàng Đạo" else "Hắc Đạo",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Can Chi + Tiết Khí pill row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CanChiPill("Ngày ${dayDetail.canChiDay}")
                CanChiPill("Tháng ${dayDetail.canChiMonth}")
                CanChiPill("Năm ${dayDetail.canChiYear}")
                CanChiPill("Tiết ${dayDetail.tietKhi}")
            }

            if (dayDetail.nguHanhNgay.isNotBlank() || dayDetail.trucNgay.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))

                // 2x2 Mini Info Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InsightMiniTile(
                        icon = Icons.Rounded.CompassCalibration,
                        label = "Ngũ hành",
                        value = dayDetail.nguHanhNgay.ifBlank { "—" },
                        modifier = Modifier.weight(1f)
                    )
                    InsightMiniTile(
                        icon = Icons.Rounded.Star,
                        label = "Sao / Tú",
                        value = dayDetail.saoHoangDao.ifBlank { "—" },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InsightMiniTile(
                        icon = Icons.Rounded.Verified,
                        label = "Trực ngày",
                        value = dayDetail.trucNgay.ifBlank { "—" },
                        modifier = Modifier.weight(1f)
                    )
                    InsightMiniTile(
                        icon = Icons.Rounded.Explore,
                        label = "Xuất hành",
                        value = dayDetail.huongXuatHanh.ifBlank { "—" },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Semantic Nên làm & Kiêng kỵ boxes
                if (dayDetail.viecNenLam.isNotEmpty() || dayDetail.viecKiengKy.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    if (dayDetail.viecNenLam.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = semantic.positiveContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = semantic.positive,
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Nên làm: ${dayDetail.viecNenLam.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = semantic.onPositiveContainer
                                )
                            }
                        }
                    }
                    if (dayDetail.viecKiengKy.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = semantic.warningContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = semantic.warning,
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Lưu ý: ${dayDetail.viecKiengKy.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = semantic.onWarningContainer
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Giờ Hoàng Đạo trong ngày",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dayDetail.zodiacHours.forEach { hourLabel ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = hourLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Nguồn lịch: ${dayDetail.dataSourceLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddEventClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("add_event_selected_day_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tạo nhắc nhở")
                }

                OutlinedButton(
                    onClick = onShareDayClick,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("share_selected_day_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chia sẻ ngày")
                }
            }
        }
    }
}

@Composable
private fun CanChiPill(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun InsightMiniTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
