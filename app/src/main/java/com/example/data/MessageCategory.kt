package com.example.data

import androidx.annotation.StringRes
import com.example.R

enum class MessageCategory(
    val key: String,
    @StringRes val labelRes: Int,
) {
    ORDER("ORDER", R.string.filter_order),
    OTP_DEMO("OTP_DEMO", R.string.filter_otp),
    OFFER("OFFER", R.string.filter_offer),
    NOTICE("NOTICE", R.string.filter_alert);

    companion object {
        fun fromKey(key: String): MessageCategory =
            entries.firstOrNull { it.key == key } ?: NOTICE
    }
}
