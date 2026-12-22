package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MockMessage
import com.example.data.SampleTemplates
import com.example.ui.DemoNotificationHelper
import com.example.ui.MainViewModel
import com.example.ui.components.ComposeMessageModal
import com.example.ui.components.HelpLinePill
import com.example.ui.components.HelpSheetDialog
import com.example.ui.components.SimulatedNotificationBanner
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SmsPreviewScreen
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.MessageStudioTheme
import com.example.ui.theme.NavyInk
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.SlateNavyPrimary
import com.example.ui.theme.SlateSecondaryInk

class MainActivity : ComponentActivity() {
    private val deepLinkMessageId = mutableLongStateOf(0L)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DemoNotificationHelper.ensureChannel(this)
        extractDeepLink(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.light(
                Color.Transparent.toArgb(),
                Color.Transparent.toArgb(),
            ),
        )
        setContent {
            MessageStudioTheme {
                MessageStudioApp(
                    deepLinkId = deepLinkMessageId.longValue,
                    onDeepLinkConsumed = { deepLinkMessageId.longValue = 0L },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLink(intent)
    }

    private fun extractDeepLink(intent: Intent?) {
        val id = intent?.getLongExtra(DemoNotificationHelper.EXTRA_MESSAGE_ID, 0L) ?: 0L
        if (id > 0L) {
            deepLinkMessageId.longValue = id
        }
    }
}

@Composable
private fun MessageStudioApp(
    deepLinkId: Long,
    onDeepLinkConsumed: () -> Unit,
    viewModel: MainViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val copiedText = stringResource(R.string.toast_copied)
    val deletedText = stringResource(R.string.toast_deleted)
    val notifSentText = stringResource(R.string.toast_notif_sent)
    val notifDeniedText = stringResource(R.string.toast_notif_permission_denied)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)

    var pendingNotifRequest by remember { mutableStateOf<Pair<MockMessage, Int>?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val pending = pendingNotifRequest
        pendingNotifRequest = null
        if (pending != null) {
            if (granted) {
                viewModel.scheduleLocalSystemNotification(pending.first, pending.second)
            } else {
                viewModel.notifyPermissionDeniedFallback(pending.first)
            }
        }
    }

    fun triggerDeviceNotification(message: MockMessage, delaySeconds: Int) {
        if (DemoNotificationHelper.hasNotificationPermission(context)) {
            viewModel.scheduleLocalSystemNotification(message, delaySeconds)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingNotifRequest = message to delaySeconds
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.notifyPermissionDeniedFallback(message)
        }
    }

    LaunchedEffect(deepLinkId) {
        if (deepLinkId > 0L) {
            viewModel.openMessageById(deepLinkId)
            onDeepLinkConsumed()
        }
    }

    LaunchedEffect(state.snackbarEvent) {
        val event = state.snackbarEvent ?: return@LaunchedEffect
        when {
            event == "copied" -> snackbarHostState.showSnackbar(copiedText)
            event == "deleted" -> snackbarHostState.showSnackbar(deletedText)
            event == "notif_sent" -> snackbarHostState.showSnackbar(notifSentText)
            event == "notif_denied" -> snackbarHostState.showSnackbar(notifDeniedText)
            event.startsWith("scheduled:") -> {
                val secs = event.removePrefix("scheduled:").toIntOrNull() ?: 5
                snackbarHostState.showSnackbar(
                    context.getString(R.string.toast_notif_scheduled, secs)
                )
            }
        }
        viewModel.consumeSnackbar()
    }

    val isOverlayOpen = state.isComposeModalVisible || state.isHelpVisible
    val blurModifier = if (isOverlayOpen && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(12.dp)
    } else {
        Modifier
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize()) {
        // Primary Background Screen (Dashboard or SMS Preview)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier),
        ) {
            val preview = state.previewMessage
            if (preview != null) {
                SmsPreviewScreen(
                    message = preview,
                    isDarkPreview = state.isPreviewDarkTheme,
                    onBack = viewModel::closePreview,
                    onToggleTheme = viewModel::togglePreviewTheme,
                    onReplayNotification = { triggerDeviceNotification(preview, 0) },
                    onEdit = { viewModel.openComposeForEdit(preview) },
                    onCopy = {
                        copyMessageToClipboard(context, preview)
                        viewModel.notifyCopied()
                    },
                    onShare = { shareMockMessage(context, preview, shareChooserTitle) },
                    onDelete = { viewModel.requestDelete(preview) },
                )
            } else {
                DashboardScreen(
                    state = state,
                    onNewMessageClick = viewModel::openComposeNew,
                    onSectionChange = viewModel::setSection,
                    onCategoryFilterChange = viewModel::setCategoryFilter,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onMessageClick = viewModel::openPreview,
                    onDeleteClick = viewModel::requestDelete,
                    onTemplateClick = viewModel::openComposeFromTemplate,
                )
            }
        }

        // Compose Modal matching reference screenshot style
        AnimatedVisibility(
            visible = state.isComposeModalVisible,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
        ) {
            ComposeMessageModal(
                form = state.composeForm,
                onPhoneChange = viewModel::updatePhone,
                onCompanyChange = viewModel::updateCompany,
                onBodyChange = viewModel::updateBody,
                onCategoryChange = viewModel::updateCategory,
                onDelayChange = viewModel::updateDelaySeconds,
                onSubmit = {
                    viewModel.submitComposeForm { saved, delaySeconds ->
                        triggerDeviceNotification(saved, delaySeconds)
                    }
                },
                onDismiss = viewModel::dismissComposeModal,
            )
        }

        // Help & Safety Guide Modal
        AnimatedVisibility(
            visible = state.isHelpVisible,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
        ) {
            HelpSheetDialog(
                onTrySample = {
                    val sample = SampleTemplates.items.first()
                    viewModel.openComposeFromTemplate(sample)
                },
                onDismiss = viewModel::dismissHelp,
            )
        }

        // Floating Help Line Pill (stays visible bottom-right just like reference screenshot)
        if (!state.isHelpVisible) {
            HelpLinePill(
                onClick = viewModel::openHelp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = navBottom + 16.dp),
            )
        }

        // Animated Top Simulated Notification Banner (fallback & in-app preview)
        SimulatedNotificationBanner(
            message = state.notificationBannerMessage,
            onOpen = { item -> viewModel.openPreview(item) },
            onDismiss = viewModel::dismissNotificationBanner,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = statusTop + 6.dp),
        )

        // Snackbar Host
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBottom + 86.dp, start = 16.dp, end = 16.dp),
        )

        // Delete Confirmation Dialog
        state.pendingDeleteMessage?.let { target ->
            AlertDialog(
                onDismissRequest = viewModel::cancelDelete,
                containerColor = CrispWhite,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = stringResource(R.string.delete_confirm_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = NavyInk,
                    )
                },
                text = {
                    Text(
                        text = "${target.companyName} — ${stringResource(R.string.delete_confirm_body)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateSecondaryInk,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = viewModel::confirmDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = RoseDanger),
                    ) {
                        Text(stringResource(R.string.btn_confirm_delete))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::cancelDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = SlateNavyPrimary),
                    ) {
                        Text(stringResource(R.string.btn_cancel))
                    }
                },
            )
        }
    }
}

private fun copyMessageToClipboard(context: Context, message: MockMessage) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    val formatted = "${message.companyName} (${message.recipientPhone})\n${message.messageBody}"
    clipboard.setPrimaryClip(ClipData.newPlainText("Demo SMS", formatted))
}

private fun shareMockMessage(context: Context, message: MockMessage, chooserTitle: String) {
    val text = buildString {
        append("[Demo SMS Preview]\n")
        append(message.companyName)
        append(" -> ")
        append(message.recipientPhone)
        append("\n\n")
        append(message.messageBody)
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
}
