package com.proov.proov.presentation.notification.impl

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.notification.impl.model.NotificationUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Clock

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class NotificationViewModel : ViewModel() {
    private val uiStateFlow = MutableStateFlow(
        NotificationUiState(notifications = NotificationUiModel.fakes(Clock.System.now())),
    )
    internal val uiState: StateFlow<NotificationUiState> = uiStateFlow.asStateFlow()

    // TODO: 서버 연동 시 읽음 처리를 서버에 반영하고, 알림 종류에 맞는 화면으로 이동
    internal fun readNotification(
        id: String,
    ) {
        updateNotifications { if (it.id == id) it.copy(isRead = true) else it }
    }

    // TODO: 서버 연동 시 모두 읽음을 서버에 반영
    internal fun readAll() {
        updateNotifications { it.copy(isRead = true) }
    }

    private fun updateNotifications(
        transform: (NotificationUiModel) -> NotificationUiModel,
    ) {
        uiStateFlow.update { state ->
            state.copy(notifications = state.notifications.map(transform).toImmutableList())
        }
    }
}
