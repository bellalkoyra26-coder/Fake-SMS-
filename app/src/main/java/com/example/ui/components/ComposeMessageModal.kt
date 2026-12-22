package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MessageCategory
import com.example.ui.ComposeFormState
import com.example.ui.style
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.InputBorderFocused
import com.example.ui.theme.InputBorderSlate
import com.example.ui.theme.NavyInk
import com.example.ui.theme.PlaceholderInk
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.SlateNavyPrimary
import com.example.ui.theme.SlateSecondaryInk
import com.example.ui.theme.SoftGrayPill

@Composable
fun ComposeMessageModal(
    form: ComposeFormState,
    onPhoneChange: (String) -> Unit,
    onCompanyChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onCategoryChange: (MessageCategory) -> Unit,
    onDelayChange: (Int) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onDismiss)

    val isEditing = form.editingId != null
    val fieldShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0E1728).copy(alpha = 0.56f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss,
            )
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .shadow(elevation = 24.dp, shape = RoundedCornerShape(28.dp))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {},
                )
                .testTag("compose_message_modal"),
            shape = RoundedCornerShape(28.dp),
            color = CrispWhite,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
            ) {
                // Header Row matching screenshot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(
                            if (isEditing) R.string.modal_edit_title else R.string.modal_send_title
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = NavyInk,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("compose_close_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SoftGrayPill),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.preview_close_cd),
                                tint = SlateSecondaryInk,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFEDF1F7), thickness = 1.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Subtle transparent demo indicator
                    SafeSimulatorStrip(modifier = Modifier.fillMaxWidth())

                    // Input 1: Recipient Phone Number
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.label_recipient_phone),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            ),
                            color = NavyInk,
                        )
                        OutlinedTextField(
                            value = form.recipientPhone,
                            onValueChange = onPhoneChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.placeholder_recipient_phone),
                                    color = PlaceholderInk,
                                )
                            },
                            singleLine = true,
                            isError = form.phoneError || form.phoneInvalid,
                            supportingText = when {
                                form.phoneError -> {
                                    { Text(stringResource(R.string.error_phone_required), color = RoseDanger) }
                                }
                                form.phoneInvalid -> {
                                    { Text(stringResource(R.string.error_phone_invalid), color = RoseDanger) }
                                }
                                else -> null
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = fieldShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = InputBorderFocused,
                                unfocusedBorderColor = InputBorderSlate,
                                focusedContainerColor = CrispWhite,
                                unfocusedContainerColor = CrispWhite,
                                cursorColor = SlateNavyPrimary,
                                focusedTextColor = NavyInk,
                                unfocusedTextColor = NavyInk,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recipient_phone_input"),
                        )
                    }

                    // Input 2: Company Name
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.label_company_name),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            ),
                            color = NavyInk,
                        )
                        OutlinedTextField(
                            value = form.companyName,
                            onValueChange = onCompanyChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.placeholder_company_name),
                                    color = PlaceholderInk,
                                )
                            },
                            singleLine = true,
                            isError = form.companyError,
                            supportingText = if (form.companyError) {
                                { Text(stringResource(R.string.error_company_required), color = RoseDanger) }
                            } else {
                                null
                            },
                            shape = fieldShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = InputBorderFocused,
                                unfocusedBorderColor = InputBorderSlate,
                                focusedContainerColor = CrispWhite,
                                unfocusedContainerColor = CrispWhite,
                                cursorColor = SlateNavyPrimary,
                                focusedTextColor = NavyInk,
                                unfocusedTextColor = NavyInk,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("company_name_input"),
                        )
                    }

                    // Input 3: Message Body
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.label_write_message),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                ),
                                color = NavyInk,
                            )
                            Text(
                                text = "${form.messageBody.length}/480",
                                style = MaterialTheme.typography.labelSmall,
                                color = PlaceholderInk,
                            )
                        }
                        OutlinedTextField(
                            value = form.messageBody,
                            onValueChange = onBodyChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.placeholder_write_message),
                                    color = PlaceholderInk,
                                )
                            },
                            minLines = 4,
                            maxLines = 6,
                            isError = form.messageError,
                            supportingText = if (form.messageError) {
                                { Text(stringResource(R.string.error_message_required), color = RoseDanger) }
                            } else {
                                null
                            },
                            shape = fieldShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = InputBorderFocused,
                                unfocusedBorderColor = InputBorderSlate,
                                focusedContainerColor = CrispWhite,
                                unfocusedContainerColor = CrispWhite,
                                cursorColor = SlateNavyPrimary,
                                focusedTextColor = NavyInk,
                                unfocusedTextColor = NavyInk,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("message_body_input"),
                        )
                    }

                    // Compact Category Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.label_category),
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateSecondaryInk,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MessageCategory.entries.forEach { category ->
                                val selected = form.category == category
                                val style = category.style()
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) style.containerColor else SoftGrayPill)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) style.contentColor.copy(alpha = 0.45f) else Color.Transparent,
                                            shape = RoundedCornerShape(50),
                                        )
                                        .clickable { onCategoryChange(category) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("category_chip_${category.key.lowercase()}"),
                                ) {
                                    Text(
                                        text = stringResource(category.labelRes),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        color = if (selected) style.contentColor else SlateSecondaryInk,
                                    )
                                }
                            }
                        }
                    }

                    // Local Phone Notification Delay Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.label_notification_delay),
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateSecondaryInk,
                        )
                        val delayOptions = listOf(
                            0 to R.string.delay_now,
                            5 to R.string.delay_5s,
                            15 to R.string.delay_15s,
                            30 to R.string.delay_30s,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            delayOptions.forEach { (seconds, labelRes) ->
                                val selected = form.delaySeconds == seconds
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) SlateNavyPrimary else SoftGrayPill)
                                        .clickable { onDelayChange(seconds) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("delay_chip_$seconds"),
                                ) {
                                    Text(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        color = if (selected) CrispWhite else SlateSecondaryInk,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Signature Pill Submit Button matching screenshot
                    Button(
                        onClick = onSubmit,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SlateNavyPrimary,
                            contentColor = CrispWhite,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("submit_message_button"),
                    ) {
                        Text(
                            text = stringResource(
                                if (isEditing) R.string.btn_update else R.string.btn_submit
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }
    }
}
