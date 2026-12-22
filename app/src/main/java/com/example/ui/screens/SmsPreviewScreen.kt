package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MockMessage
import com.example.ui.components.CategoryBadge
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.SenderAvatar
import com.example.ui.formatClockTime
import com.example.ui.formatDateHeader
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.DarkMutedInk
import com.example.ui.theme.DarkOnSurface
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.InputBorderSlate
import com.example.ui.theme.MistBackground
import com.example.ui.theme.NavyInk
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.SlateNavyPrimary
import com.example.ui.theme.SlateSecondaryInk
import com.example.ui.theme.SoftGrayPill

@Composable
fun SmsPreviewScreen(
    message: MockMessage,
    isDarkPreview: Boolean,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onReplayNotification: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val canvasColor = if (isDarkPreview) DarkCanvas else MistBackground
    val cardColor = if (isDarkPreview) DarkSurface else CrispWhite
    val bubbleColor = if (isDarkPreview) DarkSurfaceElevated else Color(0xFFE9EFF6)
    val textPrimary = if (isDarkPreview) DarkOnSurface else NavyInk
    val textMuted = if (isDarkPreview) DarkMutedInk else SlateSecondaryInk
    val dividerColor = if (isDarkPreview) DarkBorder else InputBorderSlate

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(canvasColor),
    ) {
        // Thread Top App Bar
        Surface(
            color = cardColor,
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusTop + 6.dp, bottom = 10.dp, start = 4.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("preview_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.preview_back_cd),
                        tint = textPrimary,
                    )
                }
                SenderAvatar(companyName = message.companyName, sizeDp = 42)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = message.companyName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        DemoPillBadge(onDarkSurface = isDarkPreview)
                    }
                    Text(
                        text = "${stringResource(R.string.preview_recipient_prefix)} ${message.recipientPhone}",
                        style = MaterialTheme.typography.labelSmall,
                        color = textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("preview_theme_toggle"),
                ) {
                    Icon(
                        imageVector = if (isDarkPreview) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = stringResource(
                            if (isDarkPreview) R.string.preview_toggle_light else R.string.preview_toggle_dark
                        ),
                        tint = textPrimary,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = navBottom + 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Realistic Phone SMS Mockup Frame
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = cardColor,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, dividerColor.copy(alpha = 0.7f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CategoryBadge(category = message.category)
                        Text(
                            text = stringResource(R.string.preview_header_demo),
                            style = MaterialTheme.typography.labelSmall,
                            color = textMuted,
                        )
                    }

                    // Date divider pill
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isDarkPreview) DarkCanvas else SoftGrayPill,
                        ) {
                            Text(
                                text = formatDateHeader(message.createdAtMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = textMuted,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                    }

                    // Incoming SMS Bubble
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SenderAvatar(companyName = message.companyName, sizeDp = 32)
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 20.dp,
                                topEnd = 20.dp,
                                bottomEnd = 20.dp,
                                bottomStart = 6.dp,
                            ),
                            color = bubbleColor,
                            modifier = Modifier.widthIn(max = 360.dp),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Text(
                                    text = message.companyName,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isDarkPreview) Color(0xFF9EC5F8) else SlateNavyPrimary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = message.messageBody,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 23.sp),
                                    color = textPrimary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${formatClockTime(message.createdAtMillis)} • ${stringResource(R.string.demo_badge)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textMuted,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = dividerColor.copy(alpha = 0.6f))

                    Text(
                        text = stringResource(R.string.preview_local_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = textMuted,
                    )
                }
            }

            // Primary Replay Notification Button
            Button(
                onClick = onReplayNotification,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlateNavyPrimary,
                    contentColor = CrispWhite,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("replay_notification_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.preview_sim_notification),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
            }

            // Secondary Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PreviewActionTile(
                    icon = Icons.Outlined.ContentCopy,
                    label = stringResource(R.string.action_copy),
                    cardColor = cardColor,
                    contentColor = textPrimary,
                    borderColor = dividerColor,
                    onClick = onCopy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("preview_copy_button"),
                )
                PreviewActionTile(
                    icon = Icons.Outlined.Share,
                    label = stringResource(R.string.action_share),
                    cardColor = cardColor,
                    contentColor = textPrimary,
                    borderColor = dividerColor,
                    onClick = onShare,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("preview_share_button"),
                )
                PreviewActionTile(
                    icon = Icons.Outlined.Edit,
                    label = stringResource(R.string.action_edit),
                    cardColor = cardColor,
                    contentColor = textPrimary,
                    borderColor = dividerColor,
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("preview_edit_button"),
                )
            }

            OutlinedButton(
                onClick = onDelete,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, RoseDanger.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseDanger),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("preview_delete_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_delete),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun PreviewActionTile(
    icon: ImageVector,
    label: String,
    cardColor: Color,
    contentColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.7f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}
