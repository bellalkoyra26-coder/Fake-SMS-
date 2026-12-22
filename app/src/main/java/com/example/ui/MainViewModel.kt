package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.MessageCategory
import com.example.data.MessageRepository
import com.example.data.MockMessage
import com.example.data.SampleTemplates
import com.example.data.SmsTemplate
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DashboardSection {
    PREVIEWS,
    TEMPLATES,
}

data class ComposeFormState(
    val editingId: Long? = null,
    val recipientPhone: String = "",
    val companyName: String = "",
    val messageBody: String = "",
    val category: MessageCategory = MessageCategory.NOTICE,
    val delaySeconds: Int = 0,
    val phoneError: Boolean = false,
    val phoneInvalid: Boolean = false,
    val companyError: Boolean = false,
    val messageError: Boolean = false,
)

data class MainUiState(
    val messages: List<MockMessage> = emptyList(),
    val filteredMessages: List<MockMessage> = emptyList(),
    val templates: List<SmsTemplate> = SampleTemplates.items,
    val selectedCategoryFilter: MessageCategory? = null,
    val searchQuery: String = "",
    val activeSection: DashboardSection = DashboardSection.PREVIEWS,
    val isComposeModalVisible: Boolean = true,
    val isHelpVisible: Boolean = false,
    val previewMessage: MockMessage? = null,
    val isPreviewDarkTheme: Boolean = false,
    val composeForm: ComposeFormState = ComposeFormState(),
    val pendingDeleteMessage: MockMessage? = null,
    val notificationBannerMessage: MockMessage? = null,
    val snackbarEvent: String? = null,
)

private data class LocalControls(
    val selectedCategoryFilter: MessageCategory? = null,
    val searchQuery: String = "",
    val activeSection: DashboardSection = DashboardSection.PREVIEWS,
    val isComposeModalVisible: Boolean = true,
    val isHelpVisible: Boolean = false,
    val previewMessageId: Long? = null,
    val isPreviewDarkTheme: Boolean = false,
    val composeForm: ComposeFormState = ComposeFormState(),
    val pendingDeleteMessage: MockMessage? = null,
    val notificationBannerMessage: MockMessage? = null,
    val snackbarEvent: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MessageRepository(
        AppDatabase.getInstance(application).mockMessageDao()
    )

    private val controls = MutableStateFlow(LocalControls())
    private val allMessages = repository.allMessages

    val uiState: StateFlow<MainUiState> = combine(allMessages, controls) { messages, state ->
        val query = state.searchQuery.trim()
        val filtered = messages.filter { item ->
            val matchesCat = state.selectedCategoryFilter == null || item.category == state.selectedCategoryFilter
            val matchesQuery = query.isEmpty() ||
                item.companyName.contains(query, ignoreCase = true) ||
                item.recipientPhone.contains(query, ignoreCase = true) ||
                item.messageBody.contains(query, ignoreCase = true)
            matchesCat && matchesQuery
        }
        val currentPreview = state.previewMessageId?.let { id ->
            messages.firstOrNull { it.id == id }
        }
        MainUiState(
            messages = messages,
            filteredMessages = filtered,
            templates = SampleTemplates.items,
            selectedCategoryFilter = state.selectedCategoryFilter,
            searchQuery = state.searchQuery,
            activeSection = state.activeSection,
            isComposeModalVisible = state.isComposeModalVisible,
            isHelpVisible = state.isHelpVisible,
            previewMessage = currentPreview,
            isPreviewDarkTheme = state.isPreviewDarkTheme,
            composeForm = state.composeForm,
            pendingDeleteMessage = state.pendingDeleteMessage,
            notificationBannerMessage = state.notificationBannerMessage,
            snackbarEvent = state.snackbarEvent,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    init {
        viewModelScope.launch {
            repository.seedDefaultsIfEmpty()
        }
    }

    fun openComposeNew() {
        controls.update {
            it.copy(
                isComposeModalVisible = true,
                composeForm = ComposeFormState(),
                isHelpVisible = false,
            )
        }
    }

    fun openComposeFromTemplate(template: SmsTemplate) {
        controls.update {
            it.copy(
                isComposeModalVisible = true,
                isHelpVisible = false,
                composeForm = ComposeFormState(
                    recipientPhone = template.samplePhone,
                    companyName = template.companyName,
                    messageBody = template.body,
                    category = template.category,
                ),
            )
        }
    }

    fun openComposeForEdit(message: MockMessage) {
        controls.update {
            it.copy(
                isComposeModalVisible = true,
                composeForm = ComposeFormState(
                    editingId = message.id,
                    recipientPhone = message.recipientPhone,
                    companyName = message.companyName,
                    messageBody = message.messageBody,
                    category = message.category,
                ),
            )
        }
    }

    fun dismissComposeModal() {
        controls.update { it.copy(isComposeModalVisible = false) }
    }

    fun updatePhone(value: String) {
        val cleaned = value.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }.take(18)
        controls.update {
            it.copy(
                composeForm = it.composeForm.copy(
                    recipientPhone = cleaned,
                    phoneError = false,
                    phoneInvalid = false,
                )
            )
        }
    }

    fun updateCompany(value: String) {
        controls.update {
            it.copy(
                composeForm = it.composeForm.copy(
                    companyName = value.take(28),
                    companyError = false,
                )
            )
        }
    }

    fun updateBody(value: String) {
        controls.update {
            it.copy(
                composeForm = it.composeForm.copy(
                    messageBody = value.take(480),
                    messageError = false,
                )
            )
        }
    }

    fun updateCategory(category: MessageCategory) {
        controls.update {
            it.copy(composeForm = it.composeForm.copy(category = category))
        }
    }

    fun updateDelaySeconds(seconds: Int) {
        controls.update {
            it.copy(composeForm = it.composeForm.copy(delaySeconds = seconds))
        }
    }

    fun submitComposeForm(onSavedForNotification: (MockMessage, Int) -> Unit) {
        val form = controls.value.composeForm
        val digitsOnly = form.recipientPhone.filter { it.isDigit() }
        val phoneEmpty = form.recipientPhone.trim().isEmpty()
        val phoneBad = !phoneEmpty && digitsOnly.length < 8
        val companyEmpty = form.companyName.trim().isEmpty()
        val bodyEmpty = form.messageBody.trim().isEmpty()

        if (phoneEmpty || phoneBad || companyEmpty || bodyEmpty) {
            controls.update {
                it.copy(
                    composeForm = form.copy(
                        phoneError = phoneEmpty,
                        phoneInvalid = phoneBad,
                        companyError = companyEmpty,
                        messageError = bodyEmpty,
                    )
                )
            }
            return
        }

        val delaySec = form.delaySeconds
        viewModelScope.launch {
            val savedMessage = if (form.editingId != null) {
                val updated = MockMessage(
                    id = form.editingId,
                    recipientPhone = form.recipientPhone.trim(),
                    companyName = form.companyName.trim(),
                    messageBody = form.messageBody.trim(),
                    categoryKey = form.category.key,
                    createdAtMillis = System.currentTimeMillis(),
                )
                repository.update(updated)
                updated
            } else {
                val fresh = MockMessage(
                    recipientPhone = form.recipientPhone.trim(),
                    companyName = form.companyName.trim(),
                    messageBody = form.messageBody.trim(),
                    categoryKey = form.category.key,
                    createdAtMillis = System.currentTimeMillis(),
                )
                val newId = repository.insert(fresh)
                fresh.copy(id = newId)
            }

            controls.update {
                it.copy(
                    isComposeModalVisible = false,
                    previewMessageId = savedMessage.id,
                    composeForm = ComposeFormState(),
                    notificationBannerMessage = if (delaySec == 0) savedMessage else null,
                    activeSection = DashboardSection.PREVIEWS,
                )
            }
            onSavedForNotification(savedMessage, delaySec)
            if (delaySec == 0) {
                autoDismissBanner(savedMessage.id)
            }
        }
    }

    fun scheduleLocalSystemNotification(message: MockMessage, delaySeconds: Int) {
        val appContext = getApplication<Application>()
        if (delaySeconds > 0) {
            controls.update { it.copy(snackbarEvent = "scheduled:$delaySeconds") }
            viewModelScope.launch {
                delay(delaySeconds * 1_000L)
                val posted = DemoNotificationHelper.postDemoNotification(appContext, message)
                controls.update {
                    it.copy(
                        notificationBannerMessage = message,
                        snackbarEvent = if (posted) "notif_sent" else "notif_denied",
                    )
                }
                autoDismissBanner(message.id)
            }
        } else {
            val posted = DemoNotificationHelper.postDemoNotification(appContext, message)
            controls.update {
                it.copy(
                    notificationBannerMessage = message,
                    snackbarEvent = if (posted) "notif_sent" else "notif_denied",
                )
            }
            viewModelScope.launch {
                autoDismissBanner(message.id)
            }
        }
    }

    fun notifyPermissionDeniedFallback(message: MockMessage) {
        controls.update {
            it.copy(
                notificationBannerMessage = message,
                snackbarEvent = "notif_denied",
            )
        }
        viewModelScope.launch {
            autoDismissBanner(message.id)
        }
    }

    fun openMessageById(messageId: Long) {
        if (messageId > 0L) {
            controls.update {
                it.copy(
                    previewMessageId = messageId,
                    isComposeModalVisible = false,
                    isHelpVisible = false,
                    notificationBannerMessage = null,
                )
            }
        }
    }

    fun replayNotification(message: MockMessage) {
        controls.update { it.copy(notificationBannerMessage = message) }
        viewModelScope.launch {
            autoDismissBanner(message.id)
        }
    }

    fun dismissNotificationBanner() {
        controls.update { it.copy(notificationBannerMessage = null) }
    }

    private suspend fun autoDismissBanner(messageId: Long) {
        delay(4_500L)
        controls.update { state ->
            if (state.notificationBannerMessage?.id == messageId) {
                state.copy(notificationBannerMessage = null)
            } else {
                state
            }
        }
    }

    fun openPreview(message: MockMessage) {
        controls.update {
            it.copy(
                previewMessageId = message.id,
                isComposeModalVisible = false,
                notificationBannerMessage = null,
            )
        }
    }

    fun closePreview() {
        controls.update { it.copy(previewMessageId = null) }
    }

    fun togglePreviewTheme() {
        controls.update { it.copy(isPreviewDarkTheme = !it.isPreviewDarkTheme) }
    }

    fun setSection(section: DashboardSection) {
        controls.update { it.copy(activeSection = section) }
    }

    fun setCategoryFilter(category: MessageCategory?) {
        controls.update { it.copy(selectedCategoryFilter = category) }
    }

    fun setSearchQuery(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun openHelp() {
        controls.update { it.copy(isHelpVisible = true) }
    }

    fun dismissHelp() {
        controls.update { it.copy(isHelpVisible = false) }
    }

    fun requestDelete(message: MockMessage) {
        controls.update { it.copy(pendingDeleteMessage = message) }
    }

    fun cancelDelete() {
        controls.update { it.copy(pendingDeleteMessage = null) }
    }

    fun confirmDelete() {
        val target = controls.value.pendingDeleteMessage ?: return
        viewModelScope.launch {
            repository.deleteById(target.id)
            controls.update {
                it.copy(
                    pendingDeleteMessage = null,
                    previewMessageId = if (it.previewMessageId == target.id) null else it.previewMessageId,
                    snackbarEvent = "deleted",
                )
            }
        }
    }

    fun notifyCopied() {
        controls.update { it.copy(snackbarEvent = "copied") }
    }

    fun consumeSnackbar() {
        controls.update { it.copy(snackbarEvent = null) }
    }
}
