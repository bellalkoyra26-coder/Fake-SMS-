package com.example.ui

import androidx.compose.ui.graphics.Color
import com.example.data.MessageCategory
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.AmberBadgeTint
import com.example.ui.theme.IndigoAction
import com.example.ui.theme.IndigoActionTint
import com.example.ui.theme.OnlineEmeraldDark
import com.example.ui.theme.OnlineEmeraldTint
import com.example.ui.theme.SlateNavyPrimary
import com.example.ui.theme.SlateNavySoft
import com.example.ui.theme.TealAction
import com.example.ui.theme.TealActionTint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CategoryStyle(
    val contentColor: Color,
    val containerColor: Color,
)

fun MessageCategory.style(): CategoryStyle = when (this) {
    MessageCategory.ORDER -> CategoryStyle(TealAction, TealActionTint)
    MessageCategory.OTP_DEMO -> CategoryStyle(IndigoAction, IndigoActionTint)
    MessageCategory.OFFER -> CategoryStyle(AmberBadge, AmberBadgeTint)
    MessageCategory.NOTICE -> CategoryStyle(SlateNavyPrimary, SlateNavySoft)
}

fun formatRelativeTime(timestampMillis: Long): String {
    val diff = System.currentTimeMillis() - timestampMillis
    val minutes = diff / 60_000L
    return when {
        minutes < 1 -> "এইমাত্র"
        minutes < 60 -> "$minutes মি. আগে"
        minutes < 24 * 60 -> "${minutes / 60} ঘণ্টা আগে"
        else -> SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(Date(timestampMillis))
    }
}

fun formatClockTime(timestampMillis: Long): String {
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestampMillis))
}

fun formatDateHeader(timestampMillis: Long): String {
    return SimpleDateFormat("d MMMM yyyy • h:mm a", Locale.getDefault()).format(Date(timestampMillis))
}

fun senderInitials(companyName: String): String {
    val trimmed = companyName.trim()
    if (trimmed.isEmpty()) return "M"
    val parts = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
    return if (parts.size >= 2) {
        "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
    } else {
        trimmed.take(2).uppercase(Locale.getDefault())
    }
}

fun avatarBackgroundFor(companyName: String): Pair<Color, Color> {
    val palette = listOf(
        SlateNavyPrimary to SlateNavySoft,
        TealAction to TealActionTint,
        IndigoAction to IndigoActionTint,
        OnlineEmeraldDark to OnlineEmeraldTint,
        AmberBadge to AmberBadgeTint,
    )
    val index = (companyName.hashCode().let { if (it < 0) -it else it }) % palette.size
    return palette[index]
}
