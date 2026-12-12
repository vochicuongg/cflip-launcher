package com.cuong.cflip.ui

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RecentActors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuong.cflip.control.QuickControls
import com.cuong.cflip.service.MyAccessibilityService

/** Cover Quick Controls tab — glowing state tiles, value-pill sliders, category-coded actions. */
@Composable
fun QuickControlsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val hapticView = LocalView.current
    var torch by remember { mutableStateOf(QuickControls.torchOn) }
    val (volInit, volMax) = remember { QuickControls.volume(context) }
    var volume by remember { mutableStateOf(volInit.toFloat()) }
    var brightness by remember { mutableStateOf(QuickControls.brightness(context).toFloat()) }
    var brightnessFailed by remember { mutableStateOf(false) }
    val a11y = MyAccessibilityService.instance

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    val reduced = rememberReducedMotion()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            "Điều khiển nhanh",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = CFlipColors.TextPrimary,
        )

        // Flashlight state tile — glows warm amber when active
        EnterItem(index = 0, entered = entered, reduced = reduced) {
            val torchPress = remember { MutableInteractionSource() }
            val bg by animateColorAsState(
                targetValue = if (torch) CFlipColors.Warning.copy(alpha = 0.22f) else CFlipColors.CardFill,
                animationSpec = tween(CFlipMotion.FastMs),
                label = "torchBg",
            )
            val border by animateColorAsState(
                targetValue = if (torch) CFlipColors.Warning.copy(alpha = 0.65f) else CFlipColors.CardStroke,
                animationSpec = tween(CFlipMotion.FastMs),
                label = "torchBorder",
            )
            val shape = RoundedCornerShape(22.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(bg)
                    .border(1.dp, border, shape)
                    .pressScale(torchPress)
                    .clickable(interactionSource = torchPress, indication = LocalIndication.current) {
                        hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                        val next = !torch
                        if (QuickControls.setTorch(context, next)) torch = next else toast("Không tìm thấy đèn flash")
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FeatureIconBadge(
                    icon = if (torch) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                    tint = if (torch) CFlipColors.Warning else CFlipColors.TextSecondary,
                    size = 44.dp,
                    iconSize = 22.dp,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Đèn flash", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CFlipColors.TextPrimary)
                    Text(
                        if (torch) "Đang bật · Chạm để tắt" else "Đang tắt · Chạm để bật",
                        fontSize = 12.sp,
                        color = if (torch) CFlipColors.Warning else CFlipColors.TextSecondary,
                    )
                }
                StatusBadgePill(
                    text = if (torch) "BẬT" else "TẮT",
                    color = if (torch) CFlipColors.Warning else CFlipColors.TextSecondary,
                )
            }
        }

        // Volume & Brightness card
        EnterItem(index = 1, entered = entered, reduced = reduced) {
            Column {
                SectionHeader("ÂM LƯỢNG · ĐỘ SÁNG")
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = CFlipColors.Info,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                "Âm lượng",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CFlipColors.TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            StatusBadgePill("${volume.toInt()}/$volMax", CFlipColors.Info)
                        }
                        Slider(
                            value = volume,
                            onValueChange = { volume = it; QuickControls.setVolume(context, it.toInt()) },
                            valueRange = 0f..volMax.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = CFlipColors.Info,
                                activeTrackColor = CFlipColors.Info,
                                inactiveTrackColor = CFlipColors.Surface2,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        HorizontalDivider(color = CFlipColors.CardDivider, modifier = Modifier.padding(vertical = 2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Rounded.BrightnessMedium,
                                contentDescription = null,
                                tint = CFlipColors.Warning,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                "Độ sáng",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CFlipColors.TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            val pct = (brightness / 255f * 100f).toInt().coerceIn(0, 100)
                            StatusBadgePill("$pct%", CFlipColors.Warning)
                        }
                        Slider(
                            value = brightness,
                            onValueChange = {
                                brightness = it
                                if (!QuickControls.setBrightness(context, it.toInt())) brightnessFailed = true
                                runCatching {
                                    val store = com.cuong.cflip.data.SettingsStore(context)
                                    val cur = store.load()
                                    store.save(cur.copy(panelBrightness = (it / 255f).coerceIn(0.05f, 1.0f)))
                                    com.cuong.cflip.cover.CoverControlCenterManager.applyPanelBrightness(context.applicationContext)
                                    com.cuong.cflip.cover.CoverAssistiveTouchManager.applyCoverBrightness(context.applicationContext)
                                    com.cuong.cflip.cover.CoverSwipeIndicatorManager.applyBarBrightness(context.applicationContext)
                                    com.cuong.cflip.cover.CoverBrightnessHolder.apply(context.applicationContext)
                                }
                            },
                            onValueChangeFinished = {
                                if (brightnessFailed) {
                                    brightnessFailed = false
                                    toast("Cần cấp quyền sửa cài đặt hệ thống")
                                }
                            },
                            valueRange = 0f..255f,
                            colors = SliderDefaults.colors(
                                thumbColor = CFlipColors.Warning,
                                activeTrackColor = CFlipColors.Warning,
                                inactiveTrackColor = CFlipColors.Surface2,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        CFlipSecondaryButton(
                            text = "Cấp quyền chỉnh độ sáng hệ thống",
                            tint = CFlipColors.Accent,
                            onClick = { QuickControls.openWriteSettingsPermission(context) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // Connectivity panels
        EnterItem(index = 2, entered = entered, reduced = reduced) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("KẾT NỐI & CÀI ĐẶT")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ControlTile(Icons.Rounded.Wifi, "Wi-Fi", CFlipColors.Info, Modifier.weight(1f)) {
                        QuickControls.openWifiPanel(context)
                    }
                    ControlTile(Icons.Rounded.Language, "Internet", CFlipColors.Cyan, Modifier.weight(1f)) {
                        QuickControls.openInternetPanel(context)
                    }
                    ControlTile(Icons.Rounded.Bluetooth, "Bluetooth", CFlipColors.Purple, Modifier.weight(1f)) {
                        QuickControls.openBluetoothSettings(context)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ControlTile(Icons.Rounded.Nfc, "NFC", CFlipColors.Lime, Modifier.weight(1f)) {
                        QuickControls.openNfcPanel(context)
                    }
                    ControlTile(Icons.Rounded.Settings, "Cài đặt", CFlipColors.TextSecondary, Modifier.weight(1f)) {
                        QuickControls.openDeviceSettings(context)
                    }
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        // Accessibility system controls
        EnterItem(index = 3, entered = entered, reduced = reduced) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("HỆ THỐNG · ACCESSIBILITY")
                if (a11y == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CFlipColors.Warning.copy(alpha = 0.14f))
                            .border(1.dp, CFlipColors.Warning.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = CFlipColors.Warning, modifier = Modifier.size(16.dp))
                        Text(
                            "Accessibility chưa bật — các nút dưới chưa hoạt động.",
                            fontSize = 12.sp,
                            color = CFlipColors.Warning,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ControlTile(Icons.Rounded.Lock, "Khóa máy", CFlipColors.Danger, Modifier.weight(1f), enabled = a11y != null) {
                        if (a11y?.lockScreen() != true) toast("Cần bật Accessibility")
                    }
                    ControlTile(Icons.Rounded.RecentActors, "Gần đây", CFlipColors.Accent, Modifier.weight(1f), enabled = a11y != null) {
                        if (a11y?.openRecents() != true) toast("Cần bật Accessibility")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ControlTile(Icons.Rounded.Notifications, "Thông báo", CFlipColors.Info, Modifier.weight(1f), enabled = a11y != null) {
                        if (a11y?.openNotifications() != true) toast("Cần bật Accessibility")
                    }
                    ControlTile(Icons.Rounded.Tune, "Cài đặt nhanh", CFlipColors.Cyan, Modifier.weight(1f), enabled = a11y != null) {
                        if (a11y?.openQuickSettings() != true) toast("Cần bật Accessibility")
                    }
                }
            }
        }

        // Mirror & Dual Display
        EnterItem(index = 4, entered = entered, reduced = reduced) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader("MỞ RỘNG")
                MirrorControls()
                Text(
                    "AssistiveTouch chỉ hiện trên màn hình ngoài, bật/tắt ở màn hình chính → Quick Panel.",
                    fontSize = 12.sp,
                    color = CFlipColors.TextFaint,
                )
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun ControlTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    val hapticView = LocalView.current
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .heightIn(min = 72.dp)
            .clip(shape)
            .background(CFlipColors.CardFill)
            .border(1.dp, CFlipColors.CardStroke, shape)
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) {
                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            .alpha(if (enabled) 1f else 0.45f)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FeatureIconBadge(icon = icon, tint = tint, size = 34.dp, iconSize = 18.dp)
            Text(
                label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CFlipColors.TextPrimary,
            )
        }
    }
}
