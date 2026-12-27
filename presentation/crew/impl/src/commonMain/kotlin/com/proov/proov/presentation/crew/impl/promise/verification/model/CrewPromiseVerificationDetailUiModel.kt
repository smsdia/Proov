package com.proov.proov.presentation.crew.impl.promise.verification.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.promise.model.VerificationDetail
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.toCheerCounts
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.datetime.LocalDate

/**
 * 인증 상세 화면이 그리는 인증 한 건.
 *
 * @property isMe 인증한 사람이 화면을 보는 사용자인지 여부. 닉네임 뒤에 `(나)`를 붙이고 응원 보내기 버튼을 숨긴다.
 * @property promiseDate 작성자 시간대 기준 인증 날짜. 보는 사람의 시간대로 바꾸지 않는다.
 * @property imageUrl 서버에 올라간 인증 사진. 서버가 사진을 내려주기 전이거나 글만 남겼으면 `null`이다.
 * @property verificationText 글 인증. 사진만 올렸으면 `null`이다.
 * @property cheers 이 인증이 받은 응원 종류별 횟수.
 * @property isCheerSent 화면을 보는 사용자가 이 인증에 이미 응원을 보냈는지 여부.
 */
@Immutable
internal data class CrewPromiseVerificationDetailUiModel(
    val nickname: String = "",
    val isMe: Boolean = false,
    val promiseDate: LocalDate? = null,
    val promiseName: String = "",
    val imageUrl: String? = null,
    val verificationText: String? = null,
    val cheers: ImmutableMap<CrewCheerType, Int> = persistentMapOf(),
    val isCheerSent: Boolean = false,
) {
    companion object {
        /** 미리보기에 쓰는 친구 인증. */
        fun fake(): CrewPromiseVerificationDetailUiModel = CrewPromiseVerificationDetailUiModel(
            nickname = "성실한 수달",
            isMe = false,
            promiseDate = LocalDate(2026, 12, 18),
            promiseName = "매일 30분 독서",
            verificationText = "오늘은 데미안 3장까지 읽었어요.",
            cheers = persistentMapOf(
                CrewCheerType.GREAT to 3,
                CrewCheerType.CONGRATULATION to 1,
                CrewCheerType.FIGHTING to 5,
            ),
        )
    }
}

internal fun VerificationDetail.toUiModel(): CrewPromiseVerificationDetailUiModel =
    CrewPromiseVerificationDetailUiModel(
        nickname = ownerNickname,
        isMe = isMine,
        promiseDate = authorLocalDate,
        promiseName = promiseTitle,
        imageUrl = photoUrl,
        verificationText = content,
        cheers = cheers.toCheerCounts(),
        isCheerSent = cheered,
    )
