package com.proov.proov.presentation.crew.impl.detail.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.crew.model.CrewLeavePreview

/**
 * 모임 나가기 바텀시트에서 사라질 기록을 안내하는 요약.
 *
 * @property cheerCount 내 공약과 인증이 친구들에게 받은 응원 수
 */
@Immutable
internal data class CrewLeaveSummaryUiModel(
    val promiseCount: Int = 0,
    val verificationCount: Int = 0,
    val cheerCount: Int = 0,
) {
    companion object {
        /** 미리보기에 쓰는 예시 요약. */
        fun fake() = CrewLeaveSummaryUiModel(
            promiseCount = 2,
            verificationCount = 34,
            cheerCount = 5,
        )
    }
}

internal fun CrewLeavePreview.toUiModel(): CrewLeaveSummaryUiModel = CrewLeaveSummaryUiModel(
    promiseCount = promiseCount,
    verificationCount = verificationCount,
    cheerCount = receivedCheerCount,
)
