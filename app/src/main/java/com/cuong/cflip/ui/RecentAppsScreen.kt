package com.cuong.cflip.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuong.cflip.control.QuickControls
import com.cuong.cflip.data.AppRepository
import com.cuong.cflip.data.RecentAppsRepository
import com.cuong.cflip.display.AppLauncher

/**
 * Recently opened apps screen — quick launcher with direct Usage Access prompt.
 */
@Composable
fun RecentAppsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val hapticView = LocalView.current
    val recentRepo = remember { RecentAppsRepository(context) }
    val apps = remember {
        val byPackage = AppRepository(context).loadLaunchableApps()
            .associateBy { it.packageName }
        recentRepo.recentPackages(12).mapNotNull { byPackage[it] }
    }
    val hasUsageAccess = remember { recentRepo.hasUsageAccess() }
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
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CFlipTopBar(
                title = "Mở gần đây",
                subtitle = if (hasUsageAccess) "Đồng bộ từ hệ thống" else "Lịch sử mở trong CFlip",
                onBack = onBack,
                trailing = {
                    StatusBadgePill(
                        text = "${apps.size} app",
                        color = CFlipColors.Lime,
                    )
                },
            )

            if (!hasUsageAccess) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CFlipColors.Warning.copy(alpha = if (CFlipColors.IsDark) 0.14f else 0.10f))
                        .border(1.dp, CFlipColors.Warning.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FeatureIconBadge(
                        icon = Icons.Rounded.QueryStats,
                        tint = CFlipColors.Warning,
                        size = 38.dp,
                        iconSize = 19.dp,
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Chưa cấp Usage Access",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CFlipColors.TextPrimary,
                        )
                        Text(
                            "Hiện chỉ ghi nhận app mở qua CFlip. Cấp quyền để xem đầy đủ.",
                            fontSize = 11.sp,
                            color = CFlipColors.TextSecondary,
                            lineHeight = 15.sp,
                        )
                    }
                    CFlipSecondaryButton(
                        text = "Cấp quyền",
                        tint = CFlipColors.Warning,
                        onClick = { QuickControls.openUsageAccessSettings(context) },
                    )
                }
            }

            if (apps.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        Icons.Rounded.History,
                        "Chưa có ứng dụng gần đây",
                        "Mở vài ứng dụng rồi quay lại đây để truy cập nhanh.",
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            compact = true,
                            cornerRadius = 18.dp,
                            onClick = {
                                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                                AppLauncher.launch(context, app.packageName)
                            },
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                AppIcon(app.icon, 42)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        app.label,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CFlipColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        app.packageName,
                                        fontSize = 11.sp,
                                        color = CFlipColors.TextFaint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CFlipColors.Surface2),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.OpenInNew,
                                        contentDescription = "Mở",
                                        tint = CFlipColors.Accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}
