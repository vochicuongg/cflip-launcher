package com.cuong.cflip.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuong.cflip.data.AppInfo
import com.cuong.cflip.data.BackgroundStyles
import com.cuong.cflip.data.CoverSettings
import com.cuong.cflip.data.SettingsStore

/** Style & Personalisation screen (shared by in-app Style page and Cover STYLE tab). */
@Composable
fun SettingsScreen(
    settings: CoverSettings,
    onSettingsChange: (CoverSettings) -> Unit,
    modifier: Modifier = Modifier,
    hiddenApps: List<AppInfo> = emptyList(),
    onUnhideApp: (AppInfo) -> Unit = {},
    showTitle: Boolean = true,
) {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val columnOptions = listOf(0, 3, 4, 5, 6)
    var columnsIdx by remember {
        mutableStateOf(columnOptions.indexOf(settings.columns).coerceAtLeast(0).toFloat())
    }
    val columns = columnOptions[columnsIdx.toInt()]

    val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val saved = runCatching {
                val old = settings.wallpaperUri
                if (old != null && old.startsWith("file:")) {
                    Uri.parse(old).path?.let { java.io.File(it).delete() }
                }
                val file = java.io.File(
                    context.filesDir,
                    "cover_wallpaper_${System.currentTimeMillis()}.jpg",
                )
                context.contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { out -> input.copyTo(out) }
                }
                Uri.fromFile(file).toString()
            }.getOrNull()
            if (saved != null) {
                val next = settings.copy(wallpaperUri = saved)
                store.save(next); onSettingsChange(next)
            }
        }
    }

    val previewWallpaper = remember(settings.wallpaperUri) {
        settings.wallpaperUri?.let { uriStr ->
            runCatching {
                val uri = Uri.parse(uriStr)
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                if (uriStr.startsWith("file:")) {
                    uri.path?.let { BitmapFactory.decodeFile(it, opts) }
                } else {
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                }
            }.getOrNull()
        }
    }

    fun update(next: CoverSettings) { store.save(next); onSettingsChange(next) }
    fun refreshWidget() {
        runCatching { com.cuong.cflip.widget.AppGridWidgetProvider.refreshAll(context) }
    }

    val reduced = rememberReducedMotion()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (showTitle) {
            Text(
                "Cá nhân hóa",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = CFlipColors.TextPrimary,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        // LIVE COVER STYLE PREVIEW STRIP
        EnterItem(index = 0, entered = entered, reduced = reduced) {
            val styleBg = Color(
                BackgroundStyles.colors[settings.backgroundStyle.coerceIn(0, BackgroundStyles.colors.lastIndex)]
            )
            val colsCount = if (columns == 0) 4 else columns
            val previewShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(previewShape)
                    .background(styleBg)
                    .border(1.5.dp, CFlipColors.Accent.copy(alpha = 0.35f), previewShape),
            ) {
                if (previewWallpaper != null) {
                    Image(
                        bitmap = previewWallpaper.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xB3000000), Color(0x66000000), Color(0x99000000))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            if (settings.clock24h) "18:45" else "06:45 PM",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = (-0.6).sp,
                        )
                        Text(
                            "Xem trước màn phụ · ${if (columns == 0) "Tự động" else "$columns cột"}",
                            fontSize = 11.sp,
                            color = Color(0xCCFFFFFF),
                        )
                    }
                    // Miniature icon grid reflecting columns + icon size + labels live
                    val tileDp = ((settings.iconSizeDp - 40f) / 44f * 6f + 16f).dp
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.End,
                    ) {
                        repeat(2) { r ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(minOf(colsCount, 5)) { c ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(tileDp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if ((r + c) % 2 == 0) Color(0xFF4FF0B8).copy(alpha = 0.85f)
                                                    else Color.White.copy(alpha = 0.24f)
                                                )
                                        )
                                        if (settings.showLabels) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .width(tileDp * 0.8f)
                                                    .height(2.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.55f))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // GIAO DIỆN (Dark / Light / System)
        EnterItem(index = 1, entered = entered, reduced = reduced) {
            Column {
                SectionHeader("CHẾ ĐỘ GIAO DIỆN")
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    ThemeModePicker(
                        mode = settings.themeMode,
                        onSelect = { update(settings.copy(themeMode = it)) },
                    )
                }
            }
        }

        // HÌNH NỀN COVER
        EnterItem(index = 2, entered = entered, reduced = reduced) {
            Column {
                SectionHeader("HÌNH NỀN MÀN HÌNH NGOÀI")
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BackgroundStyles.colors.forEachIndexed { index, argb ->
                                ColorDot(
                                    argb = argb,
                                    selected = settings.backgroundStyle == index && settings.wallpaperUri == null,
                                ) { update(settings.copy(backgroundStyle = index, wallpaperUri = null)) }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "Đang dùng:",
                                fontSize = 12.sp,
                                color = CFlipColors.TextSecondary,
                            )
                            StatusBadgePill(
                                text = if (settings.wallpaperUri != null) "Ảnh từ thư viện"
                                else BackgroundStyles.names[settings.backgroundStyle.coerceIn(0, BackgroundStyles.names.lastIndex)],
                                color = CFlipColors.Purple,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CFlipPrimaryButton(
                                text = "Chọn ảnh nền",
                                icon = Icons.Rounded.PhotoLibrary,
                                onClick = { wallpaperPicker.launch("image/*") },
                                modifier = Modifier.weight(1f),
                            )
                            if (settings.wallpaperUri != null) {
                                CFlipSecondaryButton(
                                    text = "Bỏ ảnh",
                                    icon = Icons.Rounded.DeleteOutline,
                                    tint = CFlipColors.Danger,
                                    onClick = {
                                        runCatching {
                                            val old = settings.wallpaperUri
                                            if (old != null && old.startsWith("file:")) {
                                                Uri.parse(old).path?.let { java.io.File(it).delete() }
                                            }
                                        }
                                        update(settings.copy(wallpaperUri = null))
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // LƯỚI ỨNG DỤNG
        EnterItem(index = 3, entered = entered, reduced = reduced) {
            Column {
                SectionHeader("LƯỚI ỨNG DỤNG")
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Số cột hiển thị", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = CFlipColors.TextPrimary)
                            StatusBadgePill(
                                text = if (columns == 0) "Tự động" else "$columns cột",
                                color = CFlipColors.Accent,
                            )
                        }
                        Slider(
                            value = columnsIdx,
                            onValueChange = { columnsIdx = it },
                            valueRange = 0f..4f,
                            steps = 3,
                            onValueChangeFinished = { update(settings.copy(columns = columns)); refreshWidget() },
                            colors = mintSlider(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        HorizontalDivider(color = CFlipColors.CardDivider, modifier = Modifier.padding(vertical = 4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Cỡ biểu tượng", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = CFlipColors.TextPrimary)
                            StatusBadgePill(
                                text = "${settings.iconSizeDp} dp",
                                color = CFlipColors.Info,
                            )
                        }
                        Slider(
                            value = settings.iconSizeDp.toFloat(),
                            onValueChange = { update(settings.copy(iconSizeDp = it.toInt())) },
                            onValueChangeFinished = { refreshWidget() },
                            valueRange = 40f..84f,
                            colors = mintSlider(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // SẮP XẾP ỨNG DỤNG
        EnterItem(index = 4, entered = entered, reduced = reduced) {
            Column {
                SectionHeader("SẮP XẾP ỨNG DỤNG")
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SortModePicker(
                        mode = settings.sortMode,
                        onSelect = { update(settings.copy(sortMode = it)); refreshWidget() },
                    )
                }
            }
        }

        // HIỂN THỊ
        EnterItem(index = 5, entered = entered, reduced = reduced) {
            Column {
                SectionHeader("HIỂN THỊ")
                GlassCard(modifier = Modifier.fillMaxWidth(), compact = true) {
                    Column {
                        SwitchRow("Hiện nhãn ứng dụng", settings.showLabels) {
                            update(settings.copy(showLabels = it)); refreshWidget()
                        }
                        HorizontalDivider(color = CFlipColors.CardDivider)
                        SwitchRow("Yêu thích lên trước", settings.favoritesFirst) {
                            update(settings.copy(favoritesFirst = it))
                        }
                        HorizontalDivider(color = CFlipColors.CardDivider)
                        SwitchRow("Đồng hồ 24 giờ", settings.clock24h) {
                            update(settings.copy(clock24h = it))
                        }
                    }
                }
            }
        }

        // ỨNG DỤNG ĐÃ ẨN
        EnterItem(index = 6, entered = entered, reduced = reduced) {
            Column {
                SectionHeader("ỨNG DỤNG ĐÃ ẨN (${hiddenApps.size})")
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (hiddenApps.isEmpty()) {
                            Text(
                                "Chưa ẩn ứng dụng nào. Nhấn giữ biểu tượng trong tab Ứng dụng để ẩn.",
                                fontSize = 12.sp,
                                color = CFlipColors.TextSecondary,
                            )
                        } else {
                            hiddenApps.forEachIndexed { idx, app ->
                                if (idx > 0) HorizontalDivider(color = CFlipColors.CardDivider)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    AppIcon(app.icon, sizeDp = 36)
                                    Text(
                                        app.label,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CFlipColors.TextPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    CFlipSecondaryButton(
                                        text = "Hiện lại",
                                        icon = Icons.Rounded.Visibility,
                                        tint = CFlipColors.Accent,
                                        onClick = { onUnhideApp(app) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun mintSlider() = SliderDefaults.colors(
    thumbColor = CFlipColors.Accent,
    activeTrackColor = CFlipColors.Accent,
    inactiveTrackColor = CFlipColors.Surface2,
)

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val pressSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .pressScale(pressSource, pressedScale = 0.98f)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) { onChange(!checked) }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = CFlipColors.TextPrimary,
            modifier = Modifier.weight(1f),
        )
        CFlipSwitch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ColorDot(argb: Long, selected: Boolean, onClick: () -> Unit) {
    val pressSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(argb))
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) CFlipColors.Accent else CFlipColors.CardStroke,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Đang chọn",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
