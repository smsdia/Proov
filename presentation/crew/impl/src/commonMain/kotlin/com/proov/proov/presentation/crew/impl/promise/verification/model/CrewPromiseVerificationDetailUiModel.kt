package com.proov.proov.presentation.crew.impl.promise.verification.model

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf

/**
 * 인증 상세 화면이 그리는 인증 한 건.
 *
 * @property isMe 인증한 사람이 화면을 보는 사용자인지 여부. 닉네임 뒤에 `(나)`를 붙이고 응원 보내기 버튼을 숨긴다.
 * @property promiseDate 인증을 올린 날짜. 화면에 그대로 보여 준다.
 * @property imageUrl 서버에 올라간 인증 사진. 인증에는 사진이 항상 있다.
 * @property cheers 이 인증이 받은 응원 종류별 횟수.
 * @property isCheerSent 화면을 보는 사용자가 이 인증에 이미 응원을 보냈는지 여부.
 */
@Immutable
internal data class CrewPromiseVerificationDetailUiModel(
    val nickname: String = "",
    val isMe: Boolean = false,
    val promiseDate: String = "",
    val promiseName: String = "",
    val imageUrl: String = "",
    val verificationText: String = "",
    val cheers: ImmutableMap<CrewCheerType, Int> = persistentMapOf(),
    val isCheerSent: Boolean = false,
) {
    companion object {
        // TODO: 서버 연동 시 인증 상세 응답으로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 친구 인증. */
        fun fake(): CrewPromiseVerificationDetailUiModel = CrewPromiseVerificationDetailUiModel(
            nickname = "성실한 수달",
            isMe = false,
            promiseDate = "12월 18일",
            promiseName = "매일 30분 독서",
            imageUrl = "",
            verificationText = "오늘은 데미안 3장까지 읽었어요.",
            cheers = persistentMapOf(
                CrewCheerType.GREAT to 3,
                CrewCheerType.CONGRATULATION to 1,
                CrewCheerType.FIGHTING to 5,
            ),
        )
    }
}
