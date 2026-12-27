package com.proov.proov.presentation.crew.impl.promise.detail.history

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.promise.detail.history.model.CrewPromiseHistoryGroupUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource

/**
 * 나의 인증 기록 화면이 그리는 값.
 *
 * @property groups 인증이 있는 내 공약. 최근 인증순이다.
 * @property isLoadingMore 공약 묶음의 다음 페이지를 받는 중인지 여부.
 */
@Immutable
internal data class CrewPromiseHistoryUiState(
    val groups: ImmutableList<CrewPromiseHistoryGroupUiModel> = persistentListOf(),
    val isLoadingMore: Boolean = false,
)

/** 나의 인증 기록 화면에서 Route로 올라가는 사용자 입력. */
internal sealed interface CrewPromiseHistoryAction {
    data object BackClick : CrewPromiseHistoryAction

    /** [promiseId] 그룹의 헤더를 눌러 펼치거나 접을 때. */
    data class GroupClick(val promiseId: String) : CrewPromiseHistoryAction

    /** 공약 묶음 목록이 끝에 가까워졌을 때. */
    data object LoadMore : CrewPromiseHistoryAction

    /** 펼친 [promiseId] 그룹의 마지막 기록이 보였을 때. */
    data class GroupLoadMore(val promiseId: String) : CrewPromiseHistoryAction
}

/** 나의 인증 기록 화면에 한 번만 전달하는 이벤트. */
internal sealed interface CrewPromiseHistorySideEffect {
    data class ShowToast(val message: StringResource) : CrewPromiseHistorySideEffect
}
