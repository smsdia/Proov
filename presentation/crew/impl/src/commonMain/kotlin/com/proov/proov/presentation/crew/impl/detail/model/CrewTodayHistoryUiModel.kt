package com.proov.proov.presentation.crew.impl.detail.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** 모임 상세의 오늘의 인증 내역 한 건. [verificationId]로 인증 상세를 열고, [imageUrl]은 인증 사진 주소다. */
@Immutable
internal data class CrewTodayHistoryUiModel(val verificationId: String = "", val imageUrl: String = "") {
    companion object {
        // TODO: 서버 연동 시 오늘의 인증 내역을 서버 데이터로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 인증 내역. 이미지 주소는 비어 있어 빈 카드로 그려진다. */
        fun fakes(): ImmutableList<CrewTodayHistoryUiModel> = persistentListOf(
            CrewTodayHistoryUiModel(verificationId = "1"),
            CrewTodayHistoryUiModel(verificationId = "2"),
            CrewTodayHistoryUiModel(verificationId = "3"),
            CrewTodayHistoryUiModel(verificationId = "4"),
            CrewTodayHistoryUiModel(verificationId = "5"),
        )
    }
}
