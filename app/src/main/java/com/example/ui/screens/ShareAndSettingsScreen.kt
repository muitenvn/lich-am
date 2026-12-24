package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.local.LocalAppSettings
import com.example.data.model.SharedSchedule
import com.example.domain.LunarCalendarEngine
import com.example.notifications.SmartReminderHelper
import com.example.ui.UiState
import com.example.ui.components.EditorialCard
import com.example.ui.components.ScreenTitleBlock
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.LocalAppSemanticColors
import com.example.util.ServerReleaseInfo
import com.example.util.SignatureSyncHelper
import com.example.widget.LunarCalendarAppWidgetProvider
import kotlinx.coroutines.launch

@Composable
fun ShareScheduleScreen(
    currentUserEmail: String,
    isSignedIn: Boolean = false,
    onRequestSignIn: () -> Unit = {},
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    sharedWithMeState: UiState<List<SharedSchedule>>,
    sharedByMeState: UiState<List<SharedSchedule>>,
    onShareViaEmailCloud: (String, String, String, Int, Int, Int, String) -> Unit,
    onImportSharedSchedule: (SharedSchedule) -> Unit,
    onDeleteSharedSchedule: (String) -> Unit
) {
    val context = LocalContext.current
    var recipientEmail by remember { mutableStateOf("") }
    var shareTitle by remember { mutableStateOf("Họp mặt / Lịch gia đình") }
    var shareNotes by remember { mutableStateOf("Mời bạn tham gia đúng giờ Hoàng Đạo.") }

    val dayDetail = remember(selectedDay, selectedMonth, selectedYear) {
        LunarCalendarEngine.getDayDetail(selectedDay, selectedMonth, selectedYear)
    }

    val sharedWithMe = (sharedWithMeState as? UiState.Success)?.data ?: emptyList()
    val sharedByMe = (sharedByMeState as? UiState.Success)?.data ?: emptyList()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("share_screen_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ScreenTitleBlock(
                    eyebrow = "Kết nối & gửi lịch",
                    title = "Chia Sẻ Lịch Trình",
                    subtitle = "Gửi nhanh qua Zalo, Messenger, tin nhắn hoặc đồng bộ trực tiếp qua Email đám mây."
                )
            }

            // Composer Card
            item {
                EditorialCard(cornerRadius = 22) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionHeaderRow(
                            icon = Icons.Rounded.Share,
                            title = "Soạn thiệp lịch chia sẻ",
                            subtitle = "Ngày ${dayDetail.solarDay}/${dayDetail.solarMonth}/${dayDetail.solarYear} (${dayDetail.lunarDate.day}/${dayDetail.lunarDate.month} Âm lịch)"
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = recipientEmail,
                            onValueChange = { recipientEmail = it },
                            label = { Text("Email Google người nhận (Tùy chọn)") },
                            placeholder = { Text("banbe@gmail.com") },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("share_recipient_email_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = shareTitle,
                            onValueChange = { shareTitle = it },
                            label = { Text("Tiêu đề lịch trình") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("share_title_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = shareNotes,
                            onValueChange = { shareNotes = it },
                            label = { Text("Lời nhắn / Ghi chú") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    SmartReminderHelper.shareScheduleViaPlatform(
                                        context = context,
                                        title = shareTitle,
                                        solarDateDisplay = "${dayDetail.dayOfWeekName}, ${dayDetail.solarDay}/${dayDetail.solarMonth}/${dayDetail.solarYear}",
                                        lunarDateDisplay = "${dayDetail.lunarDate.day}/${dayDetail.lunarDate.month}/${dayDetail.lunarDate.year} (${dayDetail.canChiYear})",
                                        notes = shareNotes,
                                        targetEmail = recipientEmail
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("share_social_platform_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ứng dụng khác", maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!isSignedIn) {
                                        onRequestSignIn()
                                    } else if (recipientEmail.contains("@") && shareTitle.isNotBlank()) {
                                        onShareViaEmailCloud(
                                            recipientEmail,
                                            shareTitle,
                                            shareNotes,
                                            selectedDay,
                                            selectedMonth,
                                            selectedYear,
                                            "personal"
                                        )
                                        recipientEmail = ""
                                    }
                                },
                                enabled = !isSignedIn || (recipientEmail.contains("@") && shareTitle.isNotBlank()),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("send_cloud_email_share_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSignedIn) "Email Cloud" else "Cần ĐN", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Inbox: Shared with me
            item {
                SectionHeaderRow(
                    icon = Icons.Rounded.Inbox,
                    title = if (isSignedIn) "Lịch được chia sẻ (${sharedWithMe.size})" else "Hộp thư Đám mây",
                    subtitle = if (isSignedIn) currentUserEmail else "Đăng nhập Google để nhận và gửi lịch trực tiếp"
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
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Đăng nhập Google để nhận lịch gia đình và sự kiện bạn bè gửi thẳng vào ứng dụng.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = onRequestSignIn,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Đăng nhập")
                            }
                        }
                    }
                }
            } else if (sharedWithMe.isEmpty()) {
                item {
                    EditorialCard(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        cornerRadius = 18
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Inbox,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Chưa có lịch trình nào được chia sẻ tới email của bạn.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(sharedWithMe, key = { it.id }) { item ->
                    EditorialCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        cornerRadius = 18
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Từ: ${item.ownerName} • ${item.solarDateIso} (${item.lunarDateDisplay})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (item.notes.isNotBlank()) {
                                    Text(
                                        text = item.notes,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onImportSharedSchedule(item) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Lưu")
                            }
                        }
                    }
                }
            }

            // Outbox: Shared by me
            if (sharedByMe.isNotEmpty()) {
                item {
                    Text(
                        text = "Lịch tôi đã chia sẻ (${sharedByMe.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(sharedByMe, key = { it.id }) { item ->
                    EditorialCard(cornerRadius = 16) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tới: ${item.recipientEmail} • ${item.solarDateIso} (${item.lunarDateDisplay})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteSharedSchedule(item.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Thu hồi lịch đã chia sẻ",
                                    tint = MaterialTheme.colorScheme.error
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
fun SettingsAndCloudScreen(
    userEmail: String,
    userName: String,
    isSignedIn: Boolean = false,
    onRequestSignIn: () -> Unit = {},
    localSettings: LocalAppSettings,
    eventsCount: Int,
    onUpdateThemeMode: (String) -> Unit,
    onUpdateAccentPalette: (String) -> Unit,
    onUpdateNotifyHolidays: (Boolean) -> Unit,
    onUpdateNotifyMung1Ram: (Boolean) -> Unit,
    onBackupSettingsToCloud: () -> Unit,
    onPinWidget: () -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val semantic = LocalAppSemanticColors.current
    val coroutineScope = rememberCoroutineScope()
    var showGithubWorkflowCode by remember { mutableStateOf(false) }
    val signatureInfo = remember { SignatureSyncHelper.getRuntimeSignatureInfo(context) }

    // Server Update & SHA-256 Integrity Check states
    var customUpdateServerUrl by remember { mutableStateOf("") }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateCheckResult by remember { mutableStateOf<ServerReleaseInfo?>(null) }

    var verifiedFileName by remember { mutableStateOf("") }
    var verifiedFileSha256 by remember { mutableStateOf("") }
    var expectedSha256Input by remember { mutableStateOf("") }
    var isComputingFileHash by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isCheckingUpdate = true
        val res = SignatureSyncHelper.checkServerReleaseUpdate(context, customUpdateServerUrl)
        updateCheckResult = res
        if (res.expectedFileSha256.isNotBlank() && expectedSha256Input.isBlank()) {
            expectedSha256Input = res.expectedFileSha256
        }
        isCheckingUpdate = false
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                isComputingFileHash = true
                val sha = SignatureSyncHelper.computeUriSha256(context, uri).orEmpty()
                verifiedFileName = uri.lastPathSegment ?: "file_kiem_tra.apk"
                verifiedFileSha256 = sha
                isComputingFileHash = false
                if (sha.isNotBlank()) {
                    onShowMessage("Đã tính xong mã băm SHA-256 của tệp!")
                } else {
                    onShowMessage("Không thể đọc tệp để tính SHA-256.")
                }
            }
        }
    }

    val githubWorkflowSnippet = remember {
        """
name: Build and Release Signed APK
on:
  push:
    branches: [ main, master ]
    tags: [ 'v*' ]
  workflow_dispatch:
permissions:
  contents: write
  actions: read
jobs:
  build-and-release:
    runs-on: ubuntu-latest
    env:
      STORE_PASSWORD: android
      KEY_PASSWORD: android
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '21'
      - name: Cấu hình Android SDK (API 36)
        run: |
          SDKMANAGER=${'$'}(find "${'$'}{ANDROID_HOME:-/usr/local/lib/android/sdk}/cmdline-tools" -name sdkmanager | tail -n 1)
          yes | "${'$'}SDKMANAGER" --licenses > /dev/null || true
          "${'$'}SDKMANAGER" --install "platform-tools" "build-tools;36.0.0" "platforms;android-36" || true
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '9.3.1'
      - name: Đồng bộ Chữ ký số (gradle/signing-sync.txt -> Debug & Release Keystore)
        run: |
          if [ -s "gradle/signing-sync.txt" ]; then
            tr -d '\n\r ' < gradle/signing-sync.txt | base64 -d > debug.keystore
          fi
          rm -f my-upload-key.jks
          keytool -importkeystore -srckeystore debug.keystore -destkeystore my-upload-key.jks \
            -srcstorepass android -deststorepass android \
            -srckeypass android -destkeypass android -srcalias androiddebugkey -destalias upload -noprompt
      - name: Tự động tăng phiên bản (1.1 -> 1.2.${'$'}{{ github.run_number }}) & Build APK + SHA-256
        env:
          KEYSTORE_PATH: ${'$'}{{ github.workspace }}/my-upload-key.jks
        run: |
          sed -i 's/compileSdk { version = release(36) { minorApiLevel = 1 } }/compileSdk = 36/g' app/build.gradle.kts || true
          gradle assembleRelease assembleDebug --no-daemon
          sha256sum app/build/outputs/apk/release/*.apk > app/build/outputs/apk/release/SHA256SUMS.txt
      - name: Publish Signed APK & SHA256 Manifest to Releases
        uses: softprops/action-gh-release@v2
        with:
          tag_name: v1.2.${'$'}{{ github.run_number }}
          name: "Lịch Vạn Niên v1.2.${'$'}{{ github.run_number }} (Signed APK + SHA256)"
          files: |
            app/build/outputs/apk/release/*.apk
            app/build/outputs/apk/release/SHA256SUMS.txt
            app/build/outputs/apk/debug/*.apk
        env:
          GITHUB_TOKEN: ${'$'}{{ secrets.GITHUB_TOKEN }}
        """.trimIndent()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("settings_screen_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ScreenTitleBlock(
                    eyebrow = "Phiên bản v${BuildConfig.VERSION_NAME} • Code ${BuildConfig.VERSION_CODE}",
                    title = "Giao Diện & Hệ Thống",
                    subtitle = "Tùy biến bảng màu truyền thống, sao lưu Google, cập nhật máy chủ và xác thực SHA-256."
                )
            }

            // 1. Dark Mode & Theme Personalization Card (promoted to top for instant delight)
            item {
                EditorialCard(cornerRadius = 22) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionHeaderRow(
                            icon = Icons.Rounded.Palette,
                            title = "Giao diện & Bảng màu",
                            subtitle = "Chọn chế độ hiển thị và sắc màu văn hóa Việt"
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        val modes = listOf(
                            "dark" to "Tối OLED",
                            "light" to "Sáng Giấy Dó",
                            "system" to "Theo hệ thống"
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            modes.forEach { (key, label) ->
                                FilterChip(
                                    selected = localSettings.themeMode == key,
                                    onClick = { onUpdateThemeMode(key) },
                                    leadingIcon = if (key == "dark") {
                                        {
                                            Icon(
                                                Icons.Rounded.DarkMode,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    label = { Text(label, maxLines = 1) },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("theme_mode_$key")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Bảng màu văn hóa Việt Nam",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val palettes = listOf(
                            Triple("crimson_gold", "Son Đỏ", Color(0xFFA61C24)),
                            Triple("jade_bamboo", "Ngọc Bích", Color(0xFF1B6B50)),
                            Triple("indigo_moon", "Lam Nguyệt", Color(0xFF283593)),
                            Triple("royal_lotus", "Sen Hồng", Color(0xFFAD1457))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            palettes.forEach { (key, name, swatchColor) ->
                                val isSelected = localSettings.accentPalette == key
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onUpdateAccentPalette(key) }
                                        .testTag("palette_$key")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Đang chọn",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tự động nhắc ngày Mùng 1 & Rằm",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = localSettings.notifyMung1Ram,
                                onCheckedChange = onUpdateNotifyMung1Ram
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Thông báo ngày Lễ Tết Âm - Dương",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = localSettings.notifyHolidays,
                                onCheckedChange = onUpdateNotifyHolidays
                            )
                        }
                    }
                }
            }

            // 2. Cloud Backup & Account Card
            item {
                EditorialCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    cornerRadius = 22
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionHeaderRow(
                            icon = Icons.Rounded.CloudDone,
                            title = "Tài khoản & Sao lưu Google",
                            subtitle = if (isSignedIn) userEmail else "Chế độ cục bộ ($eventsCount sự kiện trên máy)",
                            iconContainerColor = MaterialTheme.colorScheme.surface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (isSignedIn) {
                            Text(
                                text = "Xin chào ${userName.ifBlank { "bạn" }} — $eventsCount sự kiện đang được bảo vệ và đồng bộ.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onBackupSettingsToCloud,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("cloud_backup_now_btn"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudUpload,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Đồng bộ", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onSignOut,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("sign_out_btn"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Logout,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Đăng xuất", maxLines = 1)
                                }
                            }
                        } else {
                            Text(
                                text = "Chạm để mở trình chọn tài khoản Google trên máy và bật sao lưu đám mây cho sự kiện của bạn.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onRequestSignIn,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_sign_in_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Đăng nhập bằng Google")
                            }
                        }
                    }
                }
            }

            // 3. Home Screen Widget Card
            item {
                EditorialCard(cornerRadius = 22) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionHeaderRow(
                            icon = Icons.Rounded.Widgets,
                            title = "Widget Màn hình chính",
                            subtitle = "Xem ngày Âm Dương và Giờ Hoàng Đạo ngoài nền máy",
                            iconTint = semantic.goldAccent,
                            iconContainerColor = semantic.goldContainer
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onPinWidget,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pin_widget_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Ghim Widget", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    LunarCalendarAppWidgetProvider.refreshAllWidgets(context)
                                    onShowMessage("Đã làm mới dữ liệu Widget Lịch Vạn Niên!")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Làm mới", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // 4. Server Update Checker & SHA-256 File Integrity Verification Card
            item {
                EditorialCard(cornerRadius = 22) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionHeaderRow(
                            icon = Icons.Rounded.SystemUpdateAlt,
                            title = "Cập nhật máy chủ & SHA-256",
                            subtitle = "Kiểm tra bản mới và đối chiếu toàn vẹn tệp tải về"
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = customUpdateServerUrl,
                            onValueChange = { customUpdateServerUrl = it },
                            label = { Text("URL máy chủ cập nhật (Tùy chọn)") },
                            placeholder = { Text("https://cdn.domain.com/version-manifest.json") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_update_server_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Bản đang cài: v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isCheckingUpdate) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                val result = updateCheckResult
                                if (result != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (result.hasNewerUpdate) Icons.Rounded.SystemUpdateAlt else Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (result.hasNewerUpdate) MaterialTheme.colorScheme.primary else semantic.positive,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (result.hasNewerUpdate) {
                                                "Có bản mới: v${result.latestVersionName} (${result.serverLabel})"
                                            } else {
                                                result.releaseNotes
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (result.hasNewerUpdate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (result.expectedFileSha256.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "SHA-256 máy chủ: ${result.expectedFileSha256}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Đang kiểm tra thông tin phiên bản...",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        isCheckingUpdate = true
                                        val res = SignatureSyncHelper.checkServerReleaseUpdate(
                                            context,
                                            customUpdateServerUrl
                                        )
                                        updateCheckResult = res
                                        if (res.expectedFileSha256.isNotBlank()) {
                                            expectedSha256Input = res.expectedFileSha256
                                        }
                                        isCheckingUpdate = false
                                        onShowMessage(
                                            if (res.hasNewerUpdate) {
                                                "Đã tìm thấy phiên bản mới v${res.latestVersionName}!"
                                            } else {
                                                "Bạn đang dùng phiên bản mới nhất (v${BuildConfig.VERSION_NAME})."
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("check_server_update_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Kiểm tra", maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = {
                                    val portalUrl = updateCheckResult?.downloadPortalUrl.orEmpty()
                                    val targetUrl = when {
                                        portalUrl.isNotBlank() -> portalUrl
                                        customUpdateServerUrl.isNotBlank() -> customUpdateServerUrl
                                        else -> "https://github.com/muitenvn/lich-am/releases"
                                    }
                                    SignatureSyncHelper.openExternalDownloadPortal(context, targetUrl)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("open_server_download_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Trang tải", maxLines = 1)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Xác thực SHA-256 chống chỉnh sửa tệp",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "SHA-256 gói cài đặt hiện tại:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = signatureInfo.installedApkFileSha256,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = expectedSha256Input,
                            onValueChange = { expectedSha256Input = it.trim() },
                            label = { Text("Mã SHA-256 chuẩn để đối chiếu") },
                            placeholder = { Text("Dán chuỗi 64 ký tự hex...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expected_sha256_input")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { filePickerLauncher.launch(arrayOf("*/*")) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pick_file_verify_sha256_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isComputingFileHash) "Đang tính..." else "Chọn tệp kiểm tra", maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    val hashToCopy = verifiedFileSha256.ifBlank { signatureInfo.installedApkFileSha256 }
                                    clipboard?.setPrimaryClip(
                                        ClipData.newPlainText("apk-file-sha256", hashToCopy)
                                    )
                                    onShowMessage("Đã sao chép mã SHA-256 của tệp!")
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Sao chép SHA-256",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        val activeHashToCompare = verifiedFileSha256.ifBlank { signatureInfo.installedApkFileSha256 }
                        val cleanExpected = expectedSha256Input.replace(":", "").replace(" ", "").lowercase()
                        val cleanActual = activeHashToCompare.replace(":", "").replace(" ", "").lowercase()

                        if (verifiedFileSha256.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Tệp đã kiểm tra: $verifiedFileName",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "SHA-256: $verifiedFileSha256",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        if (cleanExpected.isNotBlank()) {
                            val isMatch = cleanExpected == cleanActual
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isMatch) semantic.positiveContainer else semantic.dangerContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isMatch) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (isMatch) semantic.positive else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isMatch) {
                                            "KHỚP 100% SHA-256: Tệp nguyên bản từ máy chủ và chưa bị chỉnh sửa."
                                        } else {
                                            "KHÔNG KHỚP SHA-256: Mã băm khác với chuỗi đối chiếu. Vui lòng kiểm tra lại nguồn tải."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMatch) semantic.onPositiveContainer else semantic.onDangerContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. APK Signing Certificate Synchronization Card
            item {
                EditorialCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    cornerRadius = 22
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionHeaderRow(
                            icon = Icons.Rounded.VerifiedUser,
                            title = "Đồng bộ chữ ký số APK",
                            subtitle = if (signatureInfo.isSyncedWithFirebase) "Đã khớp 100% với Firebase" else "Đang dùng khóa ký khác",
                            iconTint = if (signatureInfo.isSyncedWithFirebase) semantic.positive else semantic.warning,
                            iconContainerColor = if (signatureInfo.isSyncedWithFirebase) semantic.positiveContainer else semantic.warningContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = if (signatureInfo.isSyncedWithFirebase) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (signatureInfo.isSyncedWithFirebase) semantic.positive else semantic.warning,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (signatureInfo.isSyncedWithFirebase) {
                                    "Đã đồng bộ giữa Keystore ứng dụng, Firebase OAuth và GitHub Actions Release."
                                } else {
                                    "Bản APK này dùng khóa tạm (${signatureInfo.sha1Colon.take(14)}...). Bản mới đã khóa cố định Keystore chuẩn trong gradle/signing-sync.txt."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Package: ${signatureInfo.packageName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "SHA-1 đang chạy: ${signatureInfo.sha1Colon}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "SHA-1 Firebase: ${SignatureSyncHelper.REGISTERED_FIREBASE_SHA1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "SHA-256 Chứng chỉ: ${signatureInfo.sha256Colon}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                val certPayload = "Package: ${signatureInfo.packageName}\nSHA-1: ${signatureInfo.sha1Colon}\nSHA-256: ${signatureInfo.sha256Colon}\nAPK-File-SHA256: ${signatureInfo.installedApkFileSha256}"
                                clipboard?.setPrimaryClip(
                                    ClipData.newPlainText("apk-signing-fingerprints", certPayload)
                                )
                                onShowMessage("Đã sao chép chữ ký số SHA-1 & SHA-256 vào bộ nhớ tạm!")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("copy_signature_sha_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sao chép SHA-1 & SHA-256")
                        }
                    }
                }
            }

            // 6. Automated APK Build & GitHub Release Card
            item {
                EditorialCard(cornerRadius = 22) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SectionHeaderRow(
                            icon = Icons.Rounded.Code,
                            title = "Xuất bản APK tự động (GitHub)",
                            subtitle = "Khôi phục Keystore chuẩn & xuất SHA256SUMS.txt"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Workflow tự động khôi phục khóa ký chuẩn từ gradle/signing-sync.txt, tăng phiên bản lên 1.2.<run_number> và đính kèm mã băm kiểm chứng.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    clipboard?.setPrimaryClip(
                                        ClipData.newPlainText("build-and-release-apk.yml", githubWorkflowSnippet)
                                    )
                                    onShowMessage("Đã sao chép cấu hình .github/workflows/build-and-release-apk.yml!")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("copy_github_workflow_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sao chép YAML", maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = { showGithubWorkflowCode = !showGithubWorkflowCode },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("toggle_github_workflow_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(if (showGithubWorkflowCode) "Ẩn YAML" else "Xem YAML", maxLines = 1)
                            }
                        }

                        AnimatedVisibility(visible = showGithubWorkflowCode) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0E111A),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                Text(
                                    text = githubWorkflowSnippet,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFFE6EDF3),
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
