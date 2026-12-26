package com.proov.proov.presentation.crew.impl.detail.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.crew.model.CrewTodayVerification
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** 모임 상세의 오늘의 인증 내역 한 건. [verificationId]로 인증 상세를 열고, [imageUrl]은 인증 사진 주소다. */
@Immutable
internal data class CrewTodayHistoryUiModel(val verificationId: String = "", val imageUrl: String = "") {
    companion object {
        /** 미리보기에 쓰는 예시 인증 내역. 이미지 주소는 비어 있어 빈 카드로 그려진다. */
        fun fakes(): ImmutableList<CrewTodayHistoryUiModel> = persistentListOf(
            CrewTodayHistoryUiModel(verificationId = "1"),
            CrewTodayHistoryUiModel(verificationId = "2"),
            CrewTodayHistoryUiModel(verificationId = "3"),
            CrewTodayHistoryUiModel(verificationId = "4"),
            CrewTodayHistoryUiModel(verificationId = "5"),
        )
    }
}

/** 사진이 없으면 빈 주소로 두어 빈 카드로 그린다. */
internal fun CrewTodayVerification.toUiModel(): CrewTodayHistoryUiModel = CrewTodayHistoryUiModel(
    verificationId = verificationId,
    imageUrl = photoUrl.orEmpty(),
)
