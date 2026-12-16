package com.proov.proov.presentation.crew.impl.promise.detail.model

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * 공약 상세 화면의 인증 내역 탭에서 한 건의 인증이 그리는 값.
 *
 * @property verificationDate 서버가 내려 주는 인증 일시 문구.
 * @property verificationContent 글로 남긴 인증. 사진만 올렸으면 `null`이다.
 * @property verificationImageUrl 사진으로 남긴 인증. 글만 남겼으면 `null`이다.
 * @property isMe 인증한 사람이 화면을 보는 사용자인지 여부. 이름 뒤에 `(나)`를 붙인다.
 */
@Immutable
internal data class CrewPromiseDetailVerificationUiModel(
    val verificationId: String,
    val profileImageUrl: String?,
    val profileName: String,
    val isMe: Boolean,
    val verificationDate: String,
    val verificationContent: String?,
    val verificationImageUrl: String?,
    val cheerType: CrewCheerType,
) {
    companion object {
        // TODO: 서버 연동 시 인증 내역 응답으로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 인증 내역. */
        fun fakes(): ImmutableList<CrewPromiseDetailVerificationUiModel> = persistentListOf(
            CrewPromiseDetailVerificationUiModel(
                verificationId = "1",
                profileImageUrl = null,
                profileName = "달리는 판다",
                isMe = true,
                verificationDate = "11월 9일(월) 오전 8:12",
                verificationContent = "오늘도 30분 읽었어요",
                verificationImageUrl = null,
                cheerType = CrewCheerType.GREAT,
            ),
            CrewPromiseDetailVerificationUiModel(
                verificationId = "2",
                profileImageUrl = null,
                profileName = "느긋한 거북",
                isMe = false,
                verificationDate = "11월 8일(일) 오후 9:40",
                verificationContent = "책 한 챕터 완료",
                verificationImageUrl = null,
                cheerType = CrewCheerType.GREAT,
            ),
        )
    }
}
