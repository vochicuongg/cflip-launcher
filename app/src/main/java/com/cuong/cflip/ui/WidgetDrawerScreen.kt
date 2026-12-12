package com.cuong.cflip.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuong.cflip.data.CoverSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Widget Management screen — Live AppGrid preview hero, 5 color-coded Samsung Cover
 * widget showcases, and grouped quick actions.
 */
@Composable
fun WidgetDrawerScreen(
    settings: CoverSettings,
    onSettingsChange: (CoverSettings) -> Unit,
    onBack: () -> Unit,
    onOpenGroupEditor: () -> Unit,
) {
    val context = LocalContext.current
    val hapticView = LocalView.current
    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    val chosen = settings.coverWidgets.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    val appgridOn = "appgrid" in chosen

    var previewSnapshot by remember {
        mutableStateOf<com.cuong.cflip.widget.AppGridSnapshotStore.Snapshot?>(null)
    }
    LaunchedEffect(Unit) {
        previewSnapshot = withContext(Dispatchers.Default) {
            runCatching {
                val cellPx = (settings.iconSizeDp *
                    context.resources.displayMetrics.density).toInt()
                com.cuong.cflip.widget.AppGridSnapshotBuilder
                    .snapshot(context.applicationContext, cellPx)
            }.getOrNull()
        }
    }
    fun toggleWidget(key: String, on: Boolean) {
        val next = if (on) chosen + key else chosen - key
        onSettingsChange(settings.copy(coverWidgets = next.sorted().joinToString(",")))
    }

    BackHandler { onBack() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CFlipColors.Bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CFlipTopBar(
                title = "Widget màn hình ngoài",
                subtitle = if (appgridOn) "Lưới ứng dụng đang bật" else "Chưa bật widget trong panel",
                onBack = onBack,
                trailing = {
                    StatusBadgePill(
                        text = if (appgridOn) "1 bật" else "0 bật",
                        color = if (appgridOn) CFlipColors.Accent else CFlipColors.TextSecondary,
                    )
                },
            )

            var rowIndex = 0

            // PANEL WIDGET SECTION
            StaggerRow(index = rowIndex++) {
                SectionHeader("TRONG QUICK PANEL")
            }
            StaggerRow(index = rowIndex++) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                        toggleWidget("appgrid", !appgridOn)
                    },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            FeatureIconBadge(
                                icon = Icons.Rounded.GridView,
                                tint = CFlipColors.Info,
                                size = 42.dp,
                                iconSize = 21.dp,
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "Lưới ứng dụng",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CFlipColors.TextPrimary,
                                )
                                Text(
                                    "Hiện lưới ứng dụng trực tiếp trong Quick Panel",
                                    fontSize = 12.sp,
                                    color = CFlipColors.TextSecondary,
                                )
                            }
                            CFlipSwitch(
                                checked = appgridOn,
                                onCheckedChange = {
                                    hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                                    toggleWidget("appgrid", it)
                                },
                            )
                        }

                        // Real snapshot 4x2 mini cover-window preview
                        val previewShape = RoundedCornerShape(16.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(previewShape)
                                .background(CFlipColors.Surface2)
                                .border(
                                    1.dp,
                                    if (appgridOn) CFlipColors.Accent.copy(alpha = 0.35f) else CFlipColors.CardStroke,
                                    previewShape,
                                )
                                .padding(12.dp),
                        ) {
                            val snap = previewSnapshot
                            if (snap != null && snap.top.isNotEmpty()) {
                                val first = snap.top.take(8)
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    repeat(2) { r ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                        ) {
                                            repeat(4) { c ->
                                                val item = first.getOrNull(r * 4 + c)
                                                val bmp = item?.let {
                                                    if (it.isGroup) it.memberIconBitmap(0) else it.iconBitmap()
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(CFlipColors.Surface),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    if (bmp != null) {
                                                        Image(
                                                            bitmap = bmp.asImageBitmap(),
                                                            contentDescription = null,
                                                            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    repeat(2) { r ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                        ) {
                                            repeat(4) { c ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .clip(RoundedCornerShape(9.dp))
                                                        .background(
                                                            if ((r * 4 + c) % 3 == 0) CFlipColors.Accent.copy(alpha = 0.35f)
                                                            else CFlipColors.Surface
                                                        )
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

            // SAMSUNG FLEX WINDOW WIDGETS SECTION
            StaggerRow(index = rowIndex++) {
                SectionHeader("WIDGET SAMSUNG FLEX WINDOW")
            }
            StaggerRow(index = rowIndex++) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CFlipColors.Info.copy(alpha = if (CFlipColors.IsDark) 0.14f else 0.10f))
                        .border(1.dp, CFlipColors.Info.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        Icons.Rounded.Info,
                        contentDescription = null,
                        tint = CFlipColors.Info,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        "Gập máy, vuốt danh sách Widget tới cuối, chạm + rồi chọn CFlip để ghim lên màn phụ.",
                        fontSize = 12.sp,
                        color = CFlipColors.TextPrimary,
                        lineHeight = 16.sp,
                    )
                }
            }

            val samsungWidgets = listOf(
                WidgetMeta(Icons.Rounded.GridView, "Lưới ứng dụng", "Lưới app 4 cột, mở ngay từ màn hình ngoài", CFlipColors.Info),
                WidgetMeta(Icons.Rounded.Schedule, "Đồng hồ", "Giờ lớn, ngày tháng, thông báo và pin", CFlipColors.Cyan),
                WidgetMeta(Icons.Rounded.Widgets, "Widget Cover", "Tổng hợp đồng hồ, app yêu thích, nhạc và đèn pin", CFlipColors.Accent),
                WidgetMeta(Icons.Rounded.MusicNote, "Nhạc (Cassette)", "Băng cassette: tên bài, nghệ sĩ, tiến độ, phát/dừng", CFlipColors.Purple),
                WidgetMeta(Icons.Rounded.MusicNote, "Nhạc (Nhỏ)", "Băng cassette gọn: tên bài + nút phát/dừng", CFlipColors.Lime),
            )
            StaggerRow(index = rowIndex++) {
                GlassCard(modifier = Modifier.fillMaxWidth(), compact = true) {
                    Column {
                        samsungWidgets.forEachIndexed { idx, w ->
                            if (idx > 0) HorizontalDivider(color = CFlipColors.CardDivider)
                            WidgetInfoRow(icon = w.icon, title = w.title, desc = w.desc, tint = w.tint)
                        }
                    }
                }
            }

            // QUICK ACTIONS CARD
            StaggerRow(index = rowIndex++) {
                SectionHeader("THAO TÁC NHANH")
            }
            StaggerRow(index = rowIndex++) {
                GlassCard(modifier = Modifier.fillMaxWidth(), compact = true) {
                    Column {
                        WidgetActionRow(
                            icon = Icons.Rounded.Settings,
                            tint = CFlipColors.Accent,
                            title = "Mở Cài đặt Widget Samsung",
                            subtitle = "Đi thẳng tới trang quản lý Flex Window",
                        ) {
                            com.cuong.cflip.widget.SamsungCoverWidgetHelper.openCoverWidgetSettings(context)
                        }
                        HorizontalDivider(color = CFlipColors.CardDivider)
                        WidgetActionRow(
                            icon = Icons.Rounded.CheckCircleOutline,
                            tint = CFlipColors.Info,
                            title = "Kiểm tra Widget đã thêm chưa",
                            subtitle = "Xem danh sách widget CFlip đang hoạt động",
                        ) {
                            toast(com.cuong.cflip.widget.SamsungCoverWidgetHelper.statusText(context))
                        }
                        HorizontalDivider(color = CFlipColors.CardDivider)
                        WidgetActionRow(
                            icon = Icons.Rounded.Folder,
                            tint = CFlipColors.Cyan,
                            title = "Tùy chỉnh nhóm ứng dụng",
                            subtitle = "Sắp xếp thư mục hiển thị trên Lưới ứng dụng",
                            onClick = onOpenGroupEditor,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

private data class WidgetMeta(
    val icon: ImageVector,
    val title: String,
    val desc: String,
    val tint: Color,
)

@Composable
private fun StaggerRow(index: Int, content: @Composable () -> Unit) {
    val reduced = rememberReducedMotion()
    val alpha = remember { Animatable(if (reduced) 1f else 0f) }
    val offsetY = remember { Animatable(if (reduced) 0f else CFlipMotion.EntranceOffsetDp) }
    LaunchedEffect(Unit) {
        if (reduced) {
            alpha.snapTo(1f); offsetY.snapTo(0f)
        } else {
            delay((minOf(index, CFlipMotion.StaggerMaxItems) * CFlipMotion.StaggerStepMs).toLong())
            launch { alpha.animateTo(1f, tween(CFlipMotion.MediumMs)) }
            launch { offsetY.animateTo(0f, tween(CFlipMotion.MediumMs)) }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.alpha = alpha.value
                translationY = offsetY.value
            }
    ) { content() }
}

@Composable
private fun WidgetInfoRow(icon: ImageVector, title: String, desc: String, tint: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FeatureIconBadge(icon = icon, tint = tint, size = 38.dp, iconSize = 19.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CFlipColors.TextPrimary)
            Text(desc, fontSize = 12.sp, color = CFlipColors.TextSecondary, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun WidgetActionRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    val hapticView = LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .pressScale(pressSource, pressedScale = 0.98f)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) {
                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FeatureIconBadge(icon = icon, tint = tint, size = 38.dp, iconSize = 19.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CFlipColors.TextPrimary)
            Text(subtitle, fontSize = 11.sp, color = CFlipColors.TextSecondary)
        }
        Icon(
            Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = CFlipColors.TextFaint,
            modifier = Modifier.size(18.dp),
        )
    }
}
