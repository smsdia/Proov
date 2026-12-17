package com.proov.proov.presentation.crew.impl.promise.detail.reminder

import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalTime

/** 인증 알림 설정 화면의 입력을 관리하는 ViewModel. 저장하기 전까지는 [CrewPromiseReminderStore]를 바꾸지 않는다. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CrewPromiseReminderViewModel(private val store: CrewPromiseReminderStore) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(
        store.reminderTime.value.let {
            CrewPromiseReminderUiState(
                isReminderEnabled = it != null,
                reminderTime = it ?: DEFAULT_TIME,
            )
        },
    )
    internal val uiState: StateFlow<CrewPromiseReminderUiState> = uiStateFlow.asStateFlow()

    internal fun toggleReminder(
        enabled: Boolean,
    ) {
        uiStateFlow.update { it.copy(isReminderEnabled = enabled) }
    }

    internal fun changeReminderTime(
        time: LocalTime,
    ) {
        uiStateFlow.update { it.copy(reminderTime = time) }
    }

    /** 입력한 알림 설정을 저장소에 반영해 다른 화면에도 보이게 한다. */
    internal fun save() {
        val state = uiStateFlow.value
        store.save(state.reminderTime.takeIf { state.isReminderEnabled })
    }

    private companion object {
        val DEFAULT_TIME = LocalTime(hour = 8, minute = 0)
    }
}
