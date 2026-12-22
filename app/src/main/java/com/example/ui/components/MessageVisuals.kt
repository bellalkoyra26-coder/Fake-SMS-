package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MessageCategory
import com.example.ui.avatarBackgroundFor
import com.example.ui.senderInitials
import com.example.ui.style
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.OnlineEmeraldDark
import com.example.ui.theme.OnlineEmeraldTint

@Composable
fun SenderAvatar(
    companyName: String,
    sizeDp: Int = 46,
    modifier: Modifier = Modifier,
) {
    val (fg, bg) = avatarBackgroundFor(companyName)
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = senderInitials(companyName),
            color = fg,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = (sizeDp * 0.36f).sp,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun DemoPillBadge(
    label: String = stringResource(R.string.demo_badge),
    onDarkSurface: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bg = if (onDarkSurface) Color.White.copy(alpha = 0.14f) else OnlineEmeraldTint
    val fg = if (onDarkSurface) OnlineEmerald else OnlineEmeraldDark
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (onDarkSurface) OnlineEmerald else OnlineEmeraldDark)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun CategoryBadge(
    category: MessageCategory,
    modifier: Modifier = Modifier,
) {
    val style = category.style()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = style.containerColor,
    ) {
        Text(
            text = stringResource(category.labelRes),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = style.contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1,
        )
    }
}

@Composable
fun SafeSimulatorStrip(
    onDark: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val bg = if (onDark) Color.White.copy(alpha = 0.10f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    val fg = if (onDark) Color.White.copy(alpha = 0.90f) else MaterialTheme.colorScheme.primary
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = if (onDark) OnlineEmerald else fg,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = stringResource(R.string.demo_only_notice),
                style = MaterialTheme.typography.labelSmall,
                color = fg,
            )
        }
    }
}
