package com.proov.proov.presentation.crew.impl.promise.detail.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.promise.model.VerificationRecord
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.toCheerCounts
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * 공약 상세 화면의 인증 내역 탭에서 한 건의 인증이 그리는 값. 작성자는 공약 주인이라 화면 상태의 닉네임을 쓴다.
 *
 * @property recordedAt 보는 사람의 기기 시간대로 바꾼 인증 시각.
 * @property content 글로 남긴 인증. 사진만 올렸으면 `null`이다.
 * @property imageUrl 인증 사진. 서버가 사진을 내려주기 전까지 `null`이다.
 * @property cheers 응원 종류별 받은 횟수.
 */
@Immutable
internal data class CrewPromiseDetailVerificationUiModel(
    val verificationId: String,
    val recordedAt: LocalDateTime,
    val content: String?,
    val imageUrl: String?,
    val cheers: ImmutableMap<CrewCheerType, Int> = persistentMapOf(),
) {
    companion object {
        /** 미리보기에 쓰는 인증 내역. */
        fun fakes(): ImmutableList<CrewPromiseDetailVerificationUiModel> = persistentListOf(
            CrewPromiseDetailVerificationUiModel(
                verificationId = "1",
                recordedAt = LocalDateTime(2026, 11, 9, 8, 12),
                content = "오늘도 30분 읽었어요",
                imageUrl = null,
            ),
            CrewPromiseDetailVerificationUiModel(
                verificationId = "2",
                recordedAt = LocalDateTime(2026, 11, 8, 21, 40),
                content = "책 한 챕터 완료",
                imageUrl = null,
            ),
        )
    }
}

internal fun VerificationRecord.toDetailUiModel(
    timeZone: TimeZone,
): CrewPromiseDetailVerificationUiModel = CrewPromiseDetailVerificationUiModel(
    verificationId = verificationId,
    recordedAt = recordedAt.toLocalDateTime(timeZone),
    content = content,
    imageUrl = photoUrl,
    cheers = cheers.toCheerCounts(),
)
