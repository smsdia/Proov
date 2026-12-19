package com.proov.proov.presentation.crew.impl.detail.model

import androidx.compose.runtime.Immutable

/**
 * 모임 나가기 바텀시트에서 사라질 기록을 안내하는 요약. 서버 연동 후에는 모임 상세 조회 응답의 값을 모아 만든다.
 *
 * @property nextLeaderNickname 모임장이 나갈 때 권한을 넘겨받을 멤버의 닉네임. 일반 멤버가 나가면 `null`이다.
 */
@Immutable
internal data class CrewLeaveSummaryUiModel(
    val promiseCount: Int = 0,
    val verificationCount: Int = 0,
    val cheerCount: Int = 0,
    val nextLeaderNickname: String? = null,
) {
    companion object {
        // TODO: 서버 연동 시 모임 상세 조회 응답으로 교체하고 제거
        /** 서버 연동 전 화면 확인에 쓰는 임시 요약. */
        fun fake(
            nextLeaderNickname: String?,
        ) = CrewLeaveSummaryUiModel(
            promiseCount = 2,
            verificationCount = 34,
            cheerCount = 5,
            nextLeaderNickname = nextLeaderNickname
        )
    }
}
