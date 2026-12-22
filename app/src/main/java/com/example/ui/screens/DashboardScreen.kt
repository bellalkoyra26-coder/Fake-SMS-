package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MessageCategory
import com.example.data.MockMessage
import com.example.data.SmsTemplate
import com.example.ui.DashboardSection
import com.example.ui.MainUiState
import com.example.ui.components.CategoryBadge
import com.example.ui.components.DemoPillBadge
import com.example.ui.components.SafeSimulatorStrip
import com.example.ui.components.SenderAvatar
import com.example.ui.formatRelativeTime
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DeepNavyHeader
import com.example.ui.theme.IndigoAction
import com.example.ui.theme.InputBorderSlate
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistBackground
import com.example.ui.theme.NavyInk
import com.example.ui.theme.PlaceholderInk
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.SlateNavyPrimary
import com.example.ui.theme.SlateSecondaryInk
import com.example.ui.theme.SoftGrayPill
import com.example.ui.theme.TealAction

@Composable
fun DashboardScreen(
    state: MainUiState,
    onNewMessageClick: () -> Unit,
    onSectionChange: (DashboardSection) -> Unit,
    onCategoryFilterChange: (MessageCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onMessageClick: (MockMessage) -> Unit,
    onDeleteClick: (MockMessage) -> Unit,
    onTemplateClick: (SmsTemplate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MistBackground),
    ) {
        // Curved Midnight Navy Backdrop Header matching blurred screenshot aesthetic
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusTop + 265.dp)
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MidnightNavy, DeepNavyHeader, Color(0xFF233758))
                    )
                ),
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                top = statusTop + 18.dp,
                bottom = navBottom + 98.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier.size(46.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = stringResource(R.string.app_name),
                                    tint = CrispWhite,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.greeting_title),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = CrispWhite,
                            )
                            Text(
                                text = stringResource(R.string.brand_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f),
                            )
                        }
                    }
                    DemoPillBadge(onDarkSurface = true)
                }
            }

            // Glassy Quick Stats Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HeaderStatCard(
                        label = stringResource(R.string.stat_total_previews),
                        value = state.messages.size.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    HeaderStatCard(
                        label = stringResource(R.string.stat_templates),
                        value = state.templates.size.toString(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Dual Quick Action Tiles (Echoing teal & indigo glowing tiles behind screenshot modal)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickActionTile(
                        title = stringResource(R.string.action_new_message),
                        subtitle = stringResource(R.string.action_new_message_sub),
                        icon = Icons.Rounded.AddComment,
                        accent = TealAction,
                        isHighlighted = true,
                        onClick = onNewMessageClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_message_tile"),
                    )
                    QuickActionTile(
                        title = stringResource(R.string.action_templates),
                        subtitle = stringResource(R.string.action_templates_sub),
                        icon = Icons.Outlined.AutoAwesomeMosaic,
                        accent = IndigoAction,
                        isHighlighted = state.activeSection == DashboardSection.TEMPLATES,
                        onClick = {
                            onSectionChange(
                                if (state.activeSection == DashboardSection.TEMPLATES) {
                                    DashboardSection.PREVIEWS
                                } else {
                                    DashboardSection.TEMPLATES
                                }
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("templates_tile"),
                    )
                }
            }

            // Honest Local Simulator Banner
            item {
                SafeSimulatorStrip(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                )
            }

            // Section Switcher Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionTabChip(
                        text = stringResource(R.string.section_recent_messages),
                        selected = state.activeSection == DashboardSection.PREVIEWS,
                        onClick = { onSectionChange(DashboardSection.PREVIEWS) },
                        modifier = Modifier.testTag("tab_previews"),
                    )
                    SectionTabChip(
                        text = stringResource(R.string.section_templates_title),
                        selected = state.activeSection == DashboardSection.TEMPLATES,
                        onClick = { onSectionChange(DashboardSection.TEMPLATES) },
                        modifier = Modifier.testTag("tab_templates"),
                    )
                }
            }

            if (state.activeSection == DashboardSection.PREVIEWS) {
                // Search Bar
                item {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                color = PlaceholderInk,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = SlateSecondaryInk,
                            )
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.clear_search),
                                        tint = SlateSecondaryInk,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SlateNavyPrimary,
                            unfocusedBorderColor = InputBorderSlate,
                            focusedContainerColor = CrispWhite,
                            unfocusedContainerColor = CrispWhite,
                            focusedTextColor = NavyInk,
                            unfocusedTextColor = NavyInk,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("search_input"),
                    )
                }

                // Category Filter Chips
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterPill(
                            text = stringResource(R.string.filter_all),
                            selected = state.selectedCategoryFilter == null,
                            onClick = { onCategoryFilterChange(null) },
                        )
                        MessageCategory.entries.forEach { cat ->
                            FilterPill(
                                text = stringResource(cat.labelRes),
                                selected = state.selectedCategoryFilter == cat,
                                onClick = { onCategoryFilterChange(cat) },
                            )
                        }
                    }
                }

                if (state.filteredMessages.isEmpty()) {
                    item {
                        EmptyPreviewsCard(
                            onCreateClick = onNewMessageClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                } else {
                    items(
                        items = state.filteredMessages,
                        key = { it.id },
                    ) { msg ->
                        MessagePreviewCard(
                            message = msg,
                            onClick = { onMessageClick(msg) },
                            onDeleteClick = { onDeleteClick(msg) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                        )
                    }
                }
            } else {
                // Templates List
                items(
                    items = state.templates,
                    key = { it.id },
                ) { template ->
                    TemplateItemCard(
                        template = template,
                        onUseClick = { onTemplateClick(template) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = CrispWhite,
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = CrispWhite,
        shadowElevation = if (isHighlighted) 8.dp else 4.dp,
        border = BorderStroke(1.dp, if (isHighlighted) accent.copy(alpha = 0.28f) else InputBorderSlate.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NavyInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSecondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SectionTabChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) SlateNavyPrimary else CrispWhite,
        border = if (selected) null else BorderStroke(1.dp, InputBorderSlate),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
            color = if (selected) CrispWhite else SlateSecondaryInk,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) NavyInk else SoftGrayPill,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) CrispWhite else SlateSecondaryInk,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun MessagePreviewCard(
    message: MockMessage,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("message_card_${message.id}"),
        shape = RoundedCornerShape(22.dp),
        color = CrispWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFE9EEF5)),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SenderAvatar(companyName = message.companyName, sizeDp = 46)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = message.companyName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        DemoPillBadge()
                    }
                    Text(
                        text = "${message.recipientPhone} • ${formatRelativeTime(message.createdAtMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PlaceholderInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.testTag("delete_message_${message.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = RoseDanger.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message.messageBody,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateSecondaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 12.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                CategoryBadge(category = message.category)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.action_open_preview),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = SlateNavyPrimary,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                        contentDescription = null,
                        tint = SlateNavyPrimary,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateItemCard(
    template: SmsTemplate,
    onUseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onUseClick)
            .testTag("template_card_${template.id}"),
        shape = RoundedCornerShape(22.dp),
        color = CrispWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFE9EEF5)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyInk,
                    )
                    Text(
                        text = "${template.companyName} • ${template.samplePhone}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PlaceholderInk,
                    )
                }
                CategoryBadge(category = template.category)
            }
            Text(
                text = template.body,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateSecondaryInk,
            )
        }
    }
}

@Composable
private fun EmptyPreviewsCard(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = CrispWhite,
        border = BorderStroke(1.dp, InputBorderSlate),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = SoftGrayPill,
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.MarkChatUnread,
                        contentDescription = null,
                        tint = SlateNavyPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                text = stringResource(R.string.empty_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = NavyInk,
            )
            Text(
                text = stringResource(R.string.empty_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = SlateSecondaryInk,
            )
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedContent(targetState = true, label = "cta") {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SlateNavyPrimary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onCreateClick),
                ) {
                    Text(
                        text = stringResource(R.string.action_new_message),
                        style = MaterialTheme.typography.labelLarge,
                        color = CrispWhite,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}
