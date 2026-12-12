package com.cuong.cflip.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuong.cflip.service.NotificationController
import com.cuong.cflip.service.NotificationState
import java.text.DateFormat
import java.util.Date

/** Cover notification hub — crisp elevated notification cards, semantic action pills, inline reply. */
@Composable
fun NotificationsScreen(modifier: Modifier = Modifier) {
    val notifications by NotificationState.active.collectAsState()
    var replyTarget by remember { mutableStateOf<String?>(null) }
    var replyText by remember { mutableStateOf("") }
    var readKeys by remember { mutableStateOf(setOf<String>()) }
    fun markRead(key: String) {
        if (key !in readKeys) readKeys = readKeys + key
    }
    val reduced = rememberReducedMotion()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    Column(modifier = modifier.fillMaxSize().padding(top = 8.dp)) {
        EnterItem(index = 0, entered = entered, reduced = reduced) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Thông báo",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = CFlipColors.TextPrimary,
                )
                if (notifications.isNotEmpty()) {
                    StatusBadgePill(text = "${notifications.size} mới", color = CFlipColors.Accent, dot = true)
                }
            }
        }
        if (!NotificationController.isConnected()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CFlipColors.Warning.copy(alpha = 0.14f))
                    .border(1.dp, CFlipColors.Warning.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = CFlipColors.Warning, modifier = Modifier.size(16.dp))
                Text(
                    "Chưa cấp quyền thông báo — mở màn hình chính CFlip để cấp quyền.",
                    fontSize = 12.sp,
                    color = CFlipColors.Warning,
                )
            }
        }
        AnimatedVisibility(
            visible = replyTarget != null,
            enter = expandVertically(tween(CFlipMotion.MediumMs)) + fadeIn(tween(CFlipMotion.FastMs)),
            exit = shrinkVertically(tween(CFlipMotion.MediumMs)) + fadeOut(tween(CFlipMotion.FastMs)),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            ) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = { Text("Trả lời nhanh...") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        NotificationController.reply(replyTarget!!, replyText)
                        markRead(replyTarget!!)
                        replyText = ""; replyTarget = null
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CFlipColors.Accent),
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Gửi",
                        tint = CFlipColors.AccentDark,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        if (notifications.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(
                    Icons.Rounded.NotificationsOff,
                    "Không có thông báo",
                    "Thông báo mới sẽ xuất hiện gọn gàng ở đây",
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 10.dp),
            ) {
                items(notifications, key = { it.key }) { n ->
                    val unread = n.key !in readKeys
                    GlassCard(modifier = Modifier.fillMaxWidth(), compact = true, cornerRadius = 18.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (unread) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(CFlipColors.Accent)
                                    )
                                    Spacer(Modifier.width(7.dp))
                                }
                                Text(
                                    n.title,
                                    fontSize = 14.sp,
                                    fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold,
                                    color = CFlipColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(n.timeMs)),
                                    fontSize = 11.sp,
                                    color = CFlipColors.TextFaint,
                                )
                            }
                            if (n.text.isNotEmpty()) {
                                Text(
                                    n.text,
                                    fontSize = 13.sp,
                                    color = CFlipColors.TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 6.dp),
                            ) {
                                ActionChip("Mở", CFlipColors.Accent) { markRead(n.key); NotificationController.open(n.key) }
                                ActionChip("Xóa", CFlipColors.Danger) { NotificationController.dismiss(n.key) }
                                if (n.canReply) ActionChip("Trả lời", CFlipColors.Info) { replyTarget = n.key }
                                n.actionTitles.forEachIndexed { index, title ->
                                    if (title.isNotEmpty()) {
                                        ActionChip(title, CFlipColors.TextPrimary) {
                                            NotificationController.clickAction(n.key, index)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionChip(label: String, tint: Color, onClick: () -> Unit) {
    val pressSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.30f), CircleShape)
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) { onClick() }
            .padding(horizontal = 13.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = tint)
    }
}
