package com.cuong.cflip.ui

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.cuong.cflip.data.SettingsStore
import com.cuong.cflip.mirror.MirrorState
import com.cuong.cflip.service.CoverForegroundService
import com.cuong.cflip.service.ScreenMirrorService

/**
 * "Mirror & Dual Display" card (lives at the bottom of the Quick tab).
 */
@Composable
fun MirrorControls() {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    var settings by remember { mutableStateOf(store.load()) }
    val mirrorActive = MirrorState.active

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

    fun coverService(action: String? = null) {
        val i = Intent(context, CoverForegroundService::class.java)
        if (action != null) i.action = action
        ContextCompat.startForegroundService(context, i)
    }

    val captureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            coverService(CoverForegroundService.ACTION_HIDE_COVER)
            val i = Intent(context, ScreenMirrorService::class.java).apply {
                action = ScreenMirrorService.ACTION_START
                putExtra(ScreenMirrorService.EXTRA_RESULT_CODE, result.resultCode)
                putExtra(ScreenMirrorService.EXTRA_RESULT_DATA, data)
            }
            ContextCompat.startForegroundService(context, i)
            toast("Đang phản chiếu lên cover — để dạng flex hoặc mở máy để xem")
        } else {
            toast("Bạn chưa đồng ý phản chiếu màn hình")
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FeatureIconBadge(
                    icon = Icons.Rounded.Cast,
                    tint = if (mirrorActive) CFlipColors.Accent else CFlipColors.Info,
                    size = 38.dp,
                    iconSize = 19.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Phản chiếu & Hai màn hình",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CFlipColors.TextPrimary,
                    )
                    Text(
                        "Sao chép màn hình chính sang cover theo thời gian thực",
                        fontSize = 11.sp,
                        color = CFlipColors.TextSecondary,
                    )
                }
                if (mirrorActive) {
                    StatusBadgePill("Đang chiếu", CFlipColors.Accent, dot = true)
                }
            }

            if (!mirrorActive) {
                CFlipPrimaryButton(
                    text = "Bật phản chiếu lên cover",
                    icon = Icons.Rounded.Cast,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val mpm = context.getSystemService(MediaProjectionManager::class.java)
                        if (mpm != null) captureLauncher.launch(mpm.createScreenCaptureIntent())
                        else toast("Thiết bị không hỗ trợ MediaProjection")
                    },
                )
            } else {
                CFlipPrimaryButton(
                    text = "Dừng phản chiếu",
                    icon = Icons.Rounded.StopCircle,
                    containerColor = CFlipColors.Danger,
                    contentColor = CFlipColors.AccentDark,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        context.startService(
                            Intent(context, ScreenMirrorService::class.java)
                                .setAction(ScreenMirrorService.ACTION_STOP)
                        )
                        coverService()
                    },
                )
            }

            HorizontalDivider(color = CFlipColors.CardDivider)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Xoay nội dung cover", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = CFlipColors.TextPrimary)
                    StatusBadgePill("${settings.coverRotation}°", CFlipColors.Info)
                }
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
                    for (deg in listOf(0, 90, 180, 270)) {
                        SegmentedPill(
                            label = "$deg°",
                            selected = settings.coverRotation == deg,
                            modifier = Modifier.weight(1f),
                        ) {
                            settings = settings.copy(coverRotation = deg)
                            store.save(settings)
                            if (MirrorState.active) {
                                context.startService(
                                    Intent(context, ScreenMirrorService::class.java)
                                        .setAction(ScreenMirrorService.ACTION_APPLY_ROTATION)
                                )
                            } else {
                                coverService(CoverForegroundService.ACTION_ROTATION_CHANGED)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = CFlipColors.CardDivider)

            val switchSource = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .pressScale(switchSource, pressedScale = 0.98f)
                    .clickable(interactionSource = switchSource, indication = LocalIndication.current) {
                        val on = !settings.dualDisplay
                        settings = settings.copy(dualDisplay = on)
                        store.save(settings)
                        if (on) coverService() else coverService(CoverForegroundService.ACTION_HIDE_COVER)
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Hai màn hình cùng lúc",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CFlipColors.TextPrimary,
                    )
                    Text(
                        "Giữ giao diện cover chạy ngay cả khi đang mở máy",
                        fontSize = 11.sp,
                        color = CFlipColors.TextSecondary,
                    )
                }
                CFlipSwitch(
                    checked = settings.dualDisplay,
                    onCheckedChange = { on ->
                        settings = settings.copy(dualDisplay = on)
                        store.save(settings)
                        if (on) coverService() else coverService(CoverForegroundService.ACTION_HIDE_COVER)
                    },
                )
            }
        }
    }
}
