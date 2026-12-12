package com.cuong.cflip.ui

import android.app.Activity
import android.app.ActivityManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SwipeUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.cuong.cflip.control.QuickControls
import com.cuong.cflip.data.AppInfo
import com.cuong.cflip.data.AppRepository
import com.cuong.cflip.data.BackgroundStyles
import com.cuong.cflip.data.BubbleActions
import com.cuong.cflip.data.CoverSettings
import com.cuong.cflip.data.CustomGroupStore
import com.cuong.cflip.data.HiddenAppsStore
import com.cuong.cflip.data.PanelOpenMode
import com.cuong.cflip.data.RecentAppsRepository
import com.cuong.cflip.data.SettingsStore
import com.cuong.cflip.data.ThemeMode
import com.cuong.cflip.display.DisplayRepository
import com.cuong.cflip.service.CoverForegroundService
import com.cuong.cflip.service.MyAccessibilityService
import com.cuong.cflip.service.MyNotificationListenerService
import com.cuong.cflip.service.NotificationController
import com.cuong.cflip.ui.theme.CFlipTheme

/**
 * CFlip Main Hub — Complete Bento & Dashboard Redesign.
 *
 * Structure:
 * 1. Signature Brand Header (Z Flip mark, title, version pill, 1-tap Dark/Light toggle)
 * 2. Live Status Hero Card (ready/setup badge, 3 interactive telemetry tiles, 1-tap permission CTA)
 * 3. Solid GoodLock Warning Banner (never blurred/glass, crisp accent rail, expandable detail)
 * 4. 2x2 Color-Coded Bento Grid (Widget, Nhóm ứng dụng, Hình nền & Kiểu, Mở gần đây with live icons)
 * 5. Quick Panel Studio Card (visual 2-card opener selector, size pills, gesture bindings)
 * 6. Grouped System Permissions Card (icon rows, semantic status badges, direct deep links)
 */
@Composable
fun MainScreen(
    initialTab: CoverTab = CoverTab.HOME,
    showCoverInitially: Boolean = false,
) {
    val context = LocalContext.current
    val settingsStore = remember { SettingsStore(context) }
    val settingsState = remember { mutableStateOf(settingsStore.load()) }
    val settings by settingsState
    val isDark = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        else -> true
    }

    // Sync edge-to-edge status & navigation bar icon contrast whenever Dark/Light changes.
    val view = LocalView.current
    SideEffect {
        val window = (context as? Activity)?.window
        if (window != null) {
            val ctrl = WindowCompat.getInsetsController(window, view)
            ctrl.isAppearanceLightStatusBars = !isDark
            ctrl.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(
        LocalCFlipScheme provides if (isDark) DarkCFlipScheme else LightCFlipScheme
    ) {
        CFlipTheme {
            MainScreenContent(initialTab, showCoverInitially, settingsStore, settingsState, isDark)
        }
    }
}

@Composable
private fun MainScreenContent(
    initialTab: CoverTab = CoverTab.HOME,
    showCoverInitially: Boolean = false,
    settingsStore: SettingsStore,
    settingsState: MutableState<CoverSettings>,
    isDark: Boolean,
) {
    val context = LocalContext.current
    val hapticView = LocalView.current
    val displayRepo = remember { DisplayRepository(context) }
    var settings by settingsState
    val appRepo = remember { AppRepository(context) }
    val hiddenStore = remember { HiddenAppsStore(context) }
    val recentRepo = remember { RecentAppsRepository(context) }
    var appsVersion by remember { mutableStateOf(0) }
    var hidden by remember { mutableStateOf(hiddenStore.getHidden()) }
    val hiddenApps = remember(appsVersion) {
        appRepo.loadLaunchableApps(includeHidden = true).filter { it.packageName in hidden }
    }
    var showCover by remember { mutableStateOf(showCoverInitially) }
    var showGroupEditor by remember { mutableStateOf(false) }
    val settingsScroll = rememberScrollState()
    var coverTab by remember { mutableStateOf(initialTab) }

    val reducedMotion = rememberReducedMotion()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    var showWidgetDrawer by remember { mutableStateOf(false) }
    var showStyle by remember { mutableStateOf(false) }
    var showRecents by remember { mutableStateOf(false) }

    if (showCover) {
        BackHandler { showCover = false }
        CompositionLocalProvider(LocalCFlipScheme provides DarkCFlipScheme) {
            CFlipTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CFlipColors.Bg)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        CFlipTopBar(title = "Màn hình ngoài", onBack = { showCover = false })
                    }
                    CoverApp(
                        modifier = Modifier.weight(1f),
                        targetDisplayId = displayRepo.secondaryDisplay()?.displayId,
                        initialTab = coverTab,
                    )
                }
            }
        }
        return
    }

    if (showGroupEditor) {
        BackHandler { showGroupEditor = false }
        GroupEditorScreen(onBack = { showGroupEditor = false })
        return
    }

    if (showWidgetDrawer) {
        BackHandler { showWidgetDrawer = false }
        WidgetDrawerScreen(
            settings = settings,
            onSettingsChange = { settings = it; settingsStore.save(it) },
            onBack = { showWidgetDrawer = false },
            onOpenGroupEditor = { showWidgetDrawer = false; showGroupEditor = true },
        )
        return
    }

    if (showStyle) {
        BackHandler { showStyle = false }
        val cols = if (settings.columns == 0) "Tự động" else "${settings.columns} cột"
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CFlipColors.Bg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            CFlipTopBar(
                title = "Hình nền & Kiểu",
                subtitle = "$cols · icon ${settings.iconSizeDp} dp",
                onBack = { showStyle = false },
            )
            SettingsScreen(
                settings = settings,
                onSettingsChange = { settings = it; settingsStore.save(it) },
                modifier = Modifier.weight(1f),
                hiddenApps = hiddenApps,
                onUnhideApp = { app ->
                    hiddenStore.unhide(app.packageName)
                    hidden = hiddenStore.getHidden()
                    appsVersion++
                },
                showTitle = false,
            )
        }
        return
    }

    if (showRecents) {
        BackHandler { showRecents = false }
        RecentAppsScreen(onBack = { showRecents = false })
        return
    }

    var statusVersion by remember { mutableStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                settings = settingsStore.load()
                statusVersion++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val statuses = remember(statusVersion) {
        MainStatuses(
            notifications = NotificationController.isConnected(),
            accessibility = MyAccessibilityService.instance != null,
            overlay = Settings.canDrawOverlays(context),
            usageAccess = recentRepo.hasUsageAccess(),
            serviceRunning = isServiceRunning(context, CoverForegroundService::class.java),
            secondarySeen = displayRepo.secondaryDisplay() != null,
        )
    }
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull()?.substringBefore('-') ?: "3.9"
    }

    val allApps = remember(statusVersion) { appRepo.loadLaunchableApps() }
    val groupSummary = remember(allApps) {
        val (sections, _) = CustomGroupStore.sections(
            allApps, CustomGroupStore.load(context),
            CustomGroupStore.loadHiddenAuto(context),
            CustomGroupStore.loadOverrides(context),
            CustomGroupStore.loadAutoOrder(context),
            CustomGroupStore.loadUnifiedOrder(context),
            CustomGroupStore.loadDeletedSections(context),
        )
        if (sections.isEmpty()) "Chưa có nhóm"
        else "${sections.size} nhóm · ${sections.sumOf { it.members.size }} app"
    }
    val recentApps = remember(allApps) {
        val byPackage = allApps.associateBy { it.packageName }
        recentRepo.recentPackages(8).mapNotNull { byPackage[it] }
    }
    val styleDetail = remember(settings) {
        val cols = if (settings.columns == 0) "Tự động" else "${settings.columns} cột"
        "$cols · ${settings.iconSizeDp}dp"
    }
    val styleName = if (settings.wallpaperUri != null) {
        "Ảnh riêng"
    } else {
        BackgroundStyles.names[settings.backgroundStyle.coerceIn(0, BackgroundStyles.names.lastIndex)]
    }
    val styleColor = Color(
        BackgroundStyles.colors[settings.backgroundStyle.coerceIn(0, BackgroundStyles.colors.lastIndex)]
    )

    // Strip legacy "clock" key so it never lingers without a toggle.
    run {
        val chosenNow = settings.coverWidgets.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        if ("clock" in chosenNow) {
            val nextWidgets = (chosenNow - "clock").sorted().joinToString(",")
            settings = settings.copy(coverWidgets = nextWidgets); settingsStore.save(settings)
        }
    }
    val widgetChosen = settings.coverWidgets.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    fun openFirstSettingsPage(vararg intents: Intent): Boolean {
        for (intent in intents) {
            try { context.startActivity(intent); return true }
            catch (_: ActivityNotFoundException) { /* try next candidate */ }
        }
        return false
    }
    fun openNotificationSettings() {
        val detail = Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
            .putExtra(
                Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                ComponentName(context, MyNotificationListenerService::class.java).flattenToString(),
            )
        val list = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        if (!openFirstSettingsPage(detail, list)) toast("Không mở được trang cài đặt thông báo trên máy này.")
    }
    fun openOverlaySettings() {
        val withPkg = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:" + context.packageName),
        )
        val generic = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
        if (!openFirstSettingsPage(withPkg, generic)) toast("Không mở được trang hiển thị trên app khác trên máy này.")
    }
    fun openAccessibilitySettings() {
        if (!openFirstSettingsPage(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
            toast("Không mở được trang Accessibility trên máy này.")
    }
    fun openNextMissingPermission() {
        when {
            !statuses.notifications -> openNotificationSettings()
            !statuses.accessibility -> openAccessibilitySettings()
            !statuses.overlay -> openOverlaySettings()
        }
    }

    var warningExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CFlipColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(settingsScroll)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 1. SIGNATURE TOP BAR
        EnterSection(index = 0, entered = entered, reduced = reducedMotion, hero = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CFlipBrandMark(size = 44.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "CFlip",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CFlipColors.TextPrimary,
                            letterSpacing = (-0.5).sp,
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CFlipColors.Surface2)
                                .border(1.dp, CFlipColors.CardStroke, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                "v$versionName",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CFlipColors.TextSecondary,
                            )
                        }
                    }
                    Text(
                        "Cover Studio · Galaxy Z Flip",
                        fontSize = 12.sp,
                        color = CFlipColors.TextSecondary,
                    )
                }
                // 1-tap Dark / Light quick toggle
                val themePress = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CFlipColors.Surface)
                        .border(1.dp, CFlipColors.CardStroke, CircleShape)
                        .pressScale(themePress)
                        .clickable(interactionSource = themePress, indication = LocalIndication.current) {
                            hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                            val nextMode = if (isDark) ThemeMode.LIGHT else ThemeMode.DARK
                            settings = settings.copy(themeMode = nextMode)
                            settingsStore.save(settings)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDark) "Chuyển giao diện sáng" else "Chuyển giao diện tối",
                        tint = if (isDark) CFlipColors.Warning else CFlipColors.Info,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // 2. HERO LIVE STATUS DASHBOARD CARD
        EnterSection(index = 1, entered = entered, reduced = reducedMotion, hero = true) {
            val allReady = statuses.requiredCount == 3 && statuses.serviceRunning
            val heroBorderColor = when {
                allReady -> CFlipColors.Accent.copy(alpha = 0.34f)
                statuses.requiredCount < 3 -> CFlipColors.Warning.copy(alpha = 0.45f)
                else -> CFlipColors.CardStroke
            }
            val heroShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (isDark) 10.dp else 6.dp,
                        shape = heroShape,
                        ambientColor = LocalCFlipScheme.current.shadow,
                        spotColor = LocalCFlipScheme.current.shadow,
                    )
                    .clip(heroShape)
                    .background(CFlipColors.HeroBrush)
                    .border(1.dp, heroBorderColor, heroShape)
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = when {
                                    allReady -> "Màn hình ngoài sẵn sàng"
                                    statuses.requiredCount < 3 -> "Hoàn tất thiết lập nhanh"
                                    else -> "Dịch vụ màn phụ đang tắt"
                                },
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = CFlipColors.TextPrimary,
                            )
                            Text(
                                text = when {
                                    allReady -> "Gập máy để dùng Quick Panel & Widget"
                                    statuses.requiredCount < 3 -> "Cần cấp đủ 3 quyền để panel chạy ổn định"
                                    else -> "Bật Quick Panel bên dưới để khởi chạy"
                                },
                                fontSize = 12.sp,
                                color = CFlipColors.TextSecondary,
                            )
                        }
                        StatusBadgePill(
                            text = if (allReady) "Hoạt động" else if (statuses.requiredCount < 3) "${statuses.requiredCount}/3 quyền" else "Tạm dừng",
                            color = if (allReady) CFlipColors.Accent else CFlipColors.Warning,
                            dot = true,
                        )
                    }

                    // 3 Interactive Telemetry Mini-Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TelemetryTile(
                            icon = Icons.Rounded.VerifiedUser,
                            label = "Quyền",
                            value = "${statuses.requiredCount}/3",
                            ok = statuses.requiredCount == 3,
                            modifier = Modifier.weight(1f),
                            onClick = if (statuses.requiredCount < 3) ({ openNextMissingPermission() }) else null,
                        )
                        TelemetryTile(
                            icon = Icons.Rounded.Bolt,
                            label = "Dịch vụ",
                            value = if (statuses.serviceRunning) "Đang chạy" else "Đang tắt",
                            ok = statuses.serviceRunning,
                            modifier = Modifier.weight(1f),
                            onClick = if (!statuses.serviceRunning) {
                                {
                                    ContextCompat.startForegroundService(
                                        context,
                                        Intent(context, CoverForegroundService::class.java),
                                    )
                                    statusVersion++
                                }
                            } else null,
                        )
                        TelemetryTile(
                            icon = Icons.Rounded.Smartphone,
                            label = "Màn phụ",
                            value = if (statuses.secondarySeen) "Đã thấy" else "Chưa thấy",
                            ok = statuses.secondarySeen,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    AnimatedVisibility(
                        visible = statuses.requiredCount < 3,
                        enter = expandVertically(tween(260)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(260)) + fadeOut(tween(180)),
                    ) {
                        CFlipPrimaryButton(
                            text = "Cấp quyền còn thiếu (${statuses.requiredCount}/3)",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = { openNextMissingPermission() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        // 3. SOLID GOODLOCK WARNING BANNER (Solid opaque fill, NEVER blurred/glass)
        EnterSection(index = 2, entered = entered, reduced = reducedMotion) {
            val warnBg = if (isDark) Color(0xFF231114) else Color(0xFFFEECEE)
            val warnPress = remember { MutableInteractionSource() }
            val shape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(shape)
                    .background(warnBg)
                    .border(1.dp, CFlipColors.Danger.copy(alpha = 0.50f), shape)
                    .pressScale(warnPress, pressedScale = 0.98f)
                    .clickable(interactionSource = warnPress, indication = LocalIndication.current) {
                        warningExpanded = !warningExpanded
                    },
            ) {
                // Left solid danger accent rail
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(CFlipColors.Danger)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = CFlipColors.Danger,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Không thêm CFlip vào GoodLock",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CFlipColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = if (warningExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = CFlipColors.Danger,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = "CFlip chạy độc lập trên màn hình ngoài. Thêm vào GoodLock sẽ gây xung đột chức năng.",
                        fontSize = 12.sp,
                        color = CFlipColors.TextSecondary,
                        lineHeight = 16.sp,
                    )
                    AnimatedVisibility(
                        visible = warningExpanded,
                        enter = expandVertically(tween(220)) + fadeIn(tween(150)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(120)),
                    ) {
                        Text(
                            text = "Hãy mở panel bằng AssistiveTouch hoặc Thanh Vuốt trong mục Quick Panel bên dưới, không thêm qua MultiStar / GoodLock.",
                            fontSize = 12.sp,
                            color = CFlipColors.TextSecondary,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }

        // 4. 2x2 BENTO FEATURE GRID (Zero double-nested cards!)
        EnterSection(index = 3, entered = entered, reduced = reducedMotion) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("KHÔNG GIAN MÀN HÌNH NGOÀI")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BentoTile(
                        title = "Widget",
                        subtitle = if (widgetChosen.isEmpty()) "5 widget Samsung" else "Đang bật ${widgetChosen.size} widget",
                        icon = Icons.Rounded.Widgets,
                        accent = CFlipColors.Info,
                        modifier = Modifier.weight(1f),
                        onClick = { showWidgetDrawer = true },
                        footer = {
                            StatusBadgePill(
                                text = if (widgetChosen.isNotEmpty()) "Đã bật" else "Thiết lập",
                                color = if (widgetChosen.isNotEmpty()) CFlipColors.Info else CFlipColors.TextSecondary,
                            )
                        },
                    )
                    BentoTile(
                        title = "Nhóm ứng dụng",
                        subtitle = groupSummary,
                        icon = Icons.Rounded.Folder,
                        accent = CFlipColors.Cyan,
                        modifier = Modifier.weight(1f),
                        onClick = { showGroupEditor = true },
                        footer = {
                            Text(
                                "Sắp xếp thư mục",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = CFlipColors.Cyan,
                                maxLines = 1,
                            )
                        },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BentoTile(
                        title = "Hình nền & Kiểu",
                        subtitle = styleDetail,
                        icon = Icons.Rounded.Palette,
                        accent = CFlipColors.Purple,
                        modifier = Modifier.weight(1f),
                        onClick = { showStyle = true },
                        footer = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(styleColor)
                                        .border(1.dp, CFlipColors.CardStroke, CircleShape)
                                )
                                Text(
                                    styleName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = CFlipColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                    )
                    BentoTile(
                        title = "Mở gần đây",
                        subtitle = if (recentApps.isEmpty()) "Chưa có lịch sử" else "${recentApps.size} ứng dụng",
                        icon = Icons.Rounded.History,
                        accent = CFlipColors.Lime,
                        modifier = Modifier.weight(1f),
                        onClick = { showRecents = true },
                        footer = {
                            RecentMiniIcons(recentApps)
                        },
                    )
                }
            }
        }

        // 5. QUICK PANEL STUDIO CARD
        EnterSection(index = 4, entered = entered, reduced = reducedMotion) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("QUICK PANEL & ĐIỀU KHIỂN")
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Master toggle header
                        val togglePress = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .pressScale(togglePress, pressedScale = 0.98f)
                                .clickable(interactionSource = togglePress, indication = LocalIndication.current) {
                                    val next = !settings.assistiveTouchEnabled
                                    settings = settings.copy(assistiveTouchEnabled = next)
                                    settingsStore.save(settings)
                                    if (next) {
                                        ContextCompat.startForegroundService(
                                            context,
                                            Intent(context, CoverForegroundService::class.java),
                                        )
                                    } else {
                                        com.cuong.cflip.cover.CoverAssistiveTouchManager.hide()
                                        com.cuong.cflip.cover.CoverSwipeIndicatorManager.hide()
                                    }
                                    statusVersion++
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            FeatureIconBadge(
                                icon = Icons.Rounded.TouchApp,
                                tint = CFlipColors.Accent,
                                size = 40.dp,
                                iconSize = 20.dp,
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "Quick Panel màn hình ngoài",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CFlipColors.TextPrimary,
                                )
                                Text(
                                    if (settings.assistiveTouchEnabled) "Đang bật trên màn hình phụ"
                                    else "Đang tắt · Chạm để kích hoạt",
                                    fontSize = 12.sp,
                                    color = CFlipColors.TextSecondary,
                                )
                            }
                            CFlipSwitch(
                                checked = settings.assistiveTouchEnabled,
                                onCheckedChange = { on ->
                                    settings = settings.copy(assistiveTouchEnabled = on)
                                    settingsStore.save(settings)
                                    if (on) {
                                        ContextCompat.startForegroundService(
                                            context,
                                            Intent(context, CoverForegroundService::class.java),
                                        )
                                    } else {
                                        com.cuong.cflip.cover.CoverAssistiveTouchManager.hide()
                                        com.cuong.cflip.cover.CoverSwipeIndicatorManager.hide()
                                    }
                                    statusVersion++
                                },
                            )
                        }

                        var bubbleMenuExpanded by remember { mutableStateOf<String?>(null) }

                        AnimatedVisibility(
                            visible = settings.assistiveTouchEnabled,
                            enter = expandVertically(tween(280)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(260)) + fadeOut(tween(160)),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                HorizontalDivider(color = CFlipColors.CardDivider)

                                // Visual 2-card opener mode selector
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        "Kiểu mở panel",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CFlipColors.TextSecondary,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        OpenerModeCard(
                                            icon = Icons.Rounded.RadioButtonChecked,
                                            title = "AssistiveTouch",
                                            subtitle = "Bong bóng nổi",
                                            selected = settings.panelOpenMode == PanelOpenMode.ASSISTIVE_TOUCH,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            settings = settings.copy(panelOpenMode = PanelOpenMode.ASSISTIVE_TOUCH)
                                            settingsStore.save(settings)
                                            if (settings.assistiveTouchEnabled) {
                                                ContextCompat.startForegroundService(
                                                    context,
                                                    Intent(context, CoverForegroundService::class.java),
                                                )
                                            }
                                        }
                                        OpenerModeCard(
                                            icon = Icons.Rounded.SwipeUp,
                                            title = "Thanh Vuốt",
                                            subtitle = "Cạnh màn hình",
                                            selected = settings.panelOpenMode == PanelOpenMode.SWIPE_INDICATOR,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            settings = settings.copy(panelOpenMode = PanelOpenMode.SWIPE_INDICATOR)
                                            settingsStore.save(settings)
                                            if (settings.assistiveTouchEnabled) {
                                                ContextCompat.startForegroundService(
                                                    context,
                                                    Intent(context, CoverForegroundService::class.java),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (settings.panelOpenMode == PanelOpenMode.SWIPE_INDICATOR) {
                                            "Kéo ngang đổi cạnh, kéo dọc dời vị trí; chạm theo cử chỉ bên dưới."
                                        } else {
                                            "Kéo thả tự do quanh viền màn hình ngoài, tự nhớ vị trí."
                                        },
                                        fontSize = 11.sp,
                                        color = CFlipColors.TextFaint,
                                        lineHeight = 15.sp,
                                    )
                                }

                                // Size selector
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        "Kích thước nút mở",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CFlipColors.TextSecondary,
                                    )
                                    val trackShape = RoundedCornerShape(16.dp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(trackShape)
                                            .background(CFlipColors.Surface2)
                                            .border(1.dp, CFlipColors.CardStroke, trackShape)
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        for ((size, label) in listOf(0 to "Nhỏ", 1 to "Vừa", 2 to "Lớn")) {
                                            SegmentedPill(
                                                label = label,
                                                selected = settings.assistiveTouchSize == size,
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                settings = settings.copy(assistiveTouchSize = size)
                                                settingsStore.save(settings)
                                                if (settings.assistiveTouchEnabled) {
                                                    com.cuong.cflip.cover.CoverAssistiveTouchManager.hide()
                                                    com.cuong.cflip.cover.CoverSwipeIndicatorManager.hide()
                                                    ContextCompat.startForegroundService(
                                                        context,
                                                        Intent(context, CoverForegroundService::class.java),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Auto-dim switch
                                HubSwitch("Tự mờ sau 2.5s không chạm", settings.assistiveTouchAutoDim) {
                                    settings = settings.copy(assistiveTouchAutoDim = it)
                                    settingsStore.save(settings)
                                    if (settings.assistiveTouchEnabled) {
                                        com.cuong.cflip.cover.CoverAssistiveTouchManager.hide()
                                        com.cuong.cflip.cover.CoverSwipeIndicatorManager.hide()
                                        ContextCompat.startForegroundService(
                                            context,
                                            Intent(context, CoverForegroundService::class.java),
                                        )
                                    }
                                }

                                // Gesture bindings grouped cleanly
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        "Hành vi cử chỉ",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CFlipColors.TextSecondary,
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(CFlipColors.Surface2)
                                            .border(1.dp, CFlipColors.CardStroke, RoundedCornerShape(16.dp)),
                                    ) {
                                        BubbleActionRow(
                                            label = "Chạm 1 lần",
                                            cur = settings.bubbleTapAction,
                                            expanded = bubbleMenuExpanded == "tap",
                                            onExpand = { bubbleMenuExpanded = "tap" },
                                            onDismiss = { if (bubbleMenuExpanded == "tap") bubbleMenuExpanded = null },
                                            onSelect = { a ->
                                                settings = settings.copy(bubbleTapAction = a)
                                                settingsStore.save(settings)
                                                bubbleMenuExpanded = null
                                            },
                                        )
                                        HorizontalDivider(color = CFlipColors.CardDivider)
                                        BubbleActionRow(
                                            label = "Chạm 2 lần",
                                            cur = settings.bubbleDoubleTapAction,
                                            expanded = bubbleMenuExpanded == "double",
                                            onExpand = { bubbleMenuExpanded = "double" },
                                            onDismiss = { if (bubbleMenuExpanded == "double") bubbleMenuExpanded = null },
                                            onSelect = { a ->
                                                settings = settings.copy(bubbleDoubleTapAction = a)
                                                settingsStore.save(settings)
                                                bubbleMenuExpanded = null
                                            },
                                        )
                                        HorizontalDivider(color = CFlipColors.CardDivider)
                                        BubbleActionRow(
                                            label = "Giữ lâu",
                                            cur = settings.bubbleLongPressAction,
                                            expanded = bubbleMenuExpanded == "long",
                                            onExpand = { bubbleMenuExpanded = "long" },
                                            onDismiss = { if (bubbleMenuExpanded == "long") bubbleMenuExpanded = null },
                                            onSelect = { a ->
                                                settings = settings.copy(bubbleLongPressAction = a)
                                                settingsStore.save(settings)
                                                bubbleMenuExpanded = null
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. SYSTEM PERMISSIONS CARD
        EnterSection(index = 5, entered = entered, reduced = reducedMotion) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionHeader("QUYỀN HỆ THỐNG", modifier = Modifier.weight(1f))
                    StatusBadgePill(
                        text = if (statuses.requiredCount == 3) "Đủ 3/3" else "Thiếu ${3 - statuses.requiredCount}",
                        color = if (statuses.requiredCount == 3) CFlipColors.Accent else CFlipColors.Warning,
                    )
                }
                GlassCard(modifier = Modifier.fillMaxWidth(), compact = true) {
                    Column {
                        PermissionRow(
                            icon = Icons.Rounded.Notifications,
                            label = "Truy cập thông báo",
                            hint = "Đọc & trả lời tin nhắn trên cover",
                            granted = statuses.notifications,
                            optional = false,
                        ) { openNotificationSettings() }
                        HorizontalDivider(color = CFlipColors.CardDivider)
                        PermissionRow(
                            icon = Icons.Rounded.AccessibilityNew,
                            label = "Trợ năng (Accessibility)",
                            hint = "Khóa máy, Gần đây, nút Home trên cover",
                            granted = statuses.accessibility,
                            optional = false,
                        ) { openAccessibilitySettings() }
                        HorizontalDivider(color = CFlipColors.CardDivider)
                        PermissionRow(
                            icon = Icons.Rounded.Layers,
                            label = "Hiển thị trên ứng dụng khác",
                            hint = "Hiển thị Quick Panel & AssistiveTouch",
                            granted = statuses.overlay,
                            optional = false,
                        ) { openOverlaySettings() }
                        HorizontalDivider(color = CFlipColors.CardDivider)
                        PermissionRow(
                            icon = Icons.Rounded.QueryStats,
                            label = "Usage Access",
                            hint = "Đầy đủ danh sách ứng dụng mở gần đây",
                            granted = statuses.usageAccess,
                            optional = true,
                        ) { QuickControls.openUsageAccessSettings(context) }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

private data class MainStatuses(
    val notifications: Boolean,
    val accessibility: Boolean,
    val overlay: Boolean,
    val usageAccess: Boolean,
    val serviceRunning: Boolean,
    val secondarySeen: Boolean,
) {
    val requiredCount: Int
        get() = listOf(notifications, accessibility, overlay).count { it }
}

@Suppress("DEPRECATION")
private fun isServiceRunning(context: Context, cls: Class<*>): Boolean {
    val am = context.getSystemService(ActivityManager::class.java) ?: return false
    return runCatching { am.getRunningServices(Int.MAX_VALUE) }
        .getOrNull()?.any { it.service.className == cls.name } == true
}

@Composable
private fun EnterSection(
    index: Int,
    entered: Boolean,
    reduced: Boolean,
    hero: Boolean = false,
    content: @Composable () -> Unit,
) {
    if (reduced) { content(); return }
    val delay = minOf(index, 6) * 35
    AnimatedVisibility(
        visible = entered,
        enter = fadeIn(animationSpec = tween(CFlipMotion.MediumMs, delayMillis = delay)) +
            if (hero) scaleIn(animationSpec = tween(CFlipMotion.MediumMs, delayMillis = delay), initialScale = 0.96f)
            else slideInVertically(animationSpec = tween(CFlipMotion.MediumMs, delayMillis = delay), initialOffsetY = { 24 }),
        exit = fadeOut(animationSpec = tween(CFlipMotion.FastMs)),
    ) { content() }
}

@Composable
private fun TelemetryTile(
    icon: ImageVector,
    label: String,
    value: String,
    ok: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val tint = if (ok) CFlipColors.Accent else CFlipColors.Warning
    val pressSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(16.dp)
    var m = modifier
        .clip(shape)
        .background(CFlipColors.Surface2.copy(alpha = if (CFlipColors.IsDark) 0.85f else 0.72f))
        .border(1.dp, if (ok) CFlipColors.CardStroke else tint.copy(alpha = 0.35f), shape)
    if (onClick != null) {
        m = m.pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) { onClick() }
    }
    Column(
        modifier = m.padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = CFlipColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                fadeIn(tween(CFlipMotion.FastMs)) togetherWith fadeOut(tween(CFlipMotion.FastMs))
            },
            label = "telemetryVal",
        ) { v ->
            Text(
                v,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (ok) CFlipColors.TextPrimary else tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BentoTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    footer: @Composable () -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    val hapticView = LocalView.current
    val shape = RoundedCornerShape(22.dp)
    val shadowColor = LocalCFlipScheme.current.shadow
    val tintBrush = Brush.linearGradient(
        listOf(
            accent.copy(alpha = if (CFlipColors.IsDark) 0.14f else 0.08f),
            Color.Transparent,
        )
    )
    Box(
        modifier = modifier
            .heightIn(min = 148.dp)
            .shadow(if (CFlipColors.IsDark) 6.dp else 4.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .background(CFlipColors.CardFill)
            .background(tintBrush)
            .border(1.dp, accent.copy(alpha = if (CFlipColors.IsDark) 0.24f else 0.18f), shape)
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) {
                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            .padding(15.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FeatureIconBadge(icon = icon, tint = accent, size = 40.dp, iconSize = 20.dp)
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = CFlipColors.TextFaint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = CFlipColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = CFlipColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            footer()
        }
    }
}

@Composable
private fun RecentMiniIcons(recentApps: List<AppInfo>) {
    if (recentApps.isEmpty()) {
        Text(
            "Mở nhanh từ đây",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = CFlipColors.TextFaint,
        )
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            recentApps.take(4).forEach { app ->
                AppIcon(app.icon, sizeDp = 22)
            }
        }
    }
}

@Composable
private fun OpenerModeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    val hapticView = LocalView.current
    val bg by animateColorAsState(
        targetValue = if (selected) CFlipColors.AccentDeep else CFlipColors.Surface2,
        animationSpec = tween(CFlipMotion.FastMs),
        label = "openerBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) CFlipColors.Accent else CFlipColors.CardStroke,
        animationSpec = tween(CFlipMotion.FastMs),
        label = "openerBorder",
    )
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(if (selected) 1.5.dp else 1.dp, borderColor, shape)
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) {
                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) CFlipColors.Accent else CFlipColors.TextSecondary,
            modifier = Modifier.size(22.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CFlipColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                fontSize = 11.sp,
                color = if (selected) CFlipColors.Accent else CFlipColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    label: String,
    hint: String,
    granted: Boolean,
    optional: Boolean,
    onOpen: () -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    val statusColor = when {
        granted -> CFlipColors.Accent
        optional -> CFlipColors.TextSecondary
        else -> CFlipColors.Warning
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(RoundedCornerShape(14.dp))
            .pressScale(pressSource, pressedScale = 0.98f)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) { onOpen() }
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FeatureIconBadge(icon = icon, tint = statusColor, size = 38.dp, iconSize = 19.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = CFlipColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                hint,
                fontSize = 11.sp,
                color = CFlipColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        StatusBadgePill(
            text = when {
                granted -> "Đã cấp"
                optional -> "Tùy chọn"
                else -> "Cần cấp"
            },
            color = statusColor,
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = CFlipColors.TextFaint,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun BubbleActionRow(
    label: String,
    cur: Int,
    expanded: Boolean,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .pressScale(pressSource, pressedScale = 0.98f)
                .clickable(interactionSource = pressSource, indication = LocalIndication.current) { onExpand() }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = CFlipColors.TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                BubbleActions.label(cur),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = CFlipColors.Accent,
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = CFlipColors.TextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            modifier = Modifier.border(1.dp, CFlipColors.CardStroke, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            containerColor = CFlipColors.Surface,
        ) {
            BubbleActions.all.forEach { action ->
                DropdownMenuItem(
                    text = {
                        Text(
                            BubbleActions.label(action),
                            color = if (action == cur) CFlipColors.Accent else CFlipColors.TextPrimary,
                            fontWeight = if (action == cur) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    onClick = { onSelect(action); onDismiss() },
                )
            }
        }
    }
}

@Composable
private fun HubSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val pressSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .pressScale(pressSource, pressedScale = 0.98f)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) { onChange(!checked) }
            .padding(vertical = 4.dp),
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
