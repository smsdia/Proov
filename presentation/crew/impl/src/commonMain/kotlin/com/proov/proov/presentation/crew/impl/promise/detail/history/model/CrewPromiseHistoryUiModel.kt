package com.proov.proov.presentation.crew.impl.promise.detail.history.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.promise.model.PromiseVerificationGroup
import com.proov.proov.domain.promise.model.VerificationRecord
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.toCheerCounts
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

/**
 * 인증 내역 그룹 한 개: 공약 이름과 그 공약의 인증 기록 목록.
 *
 * @property id 공약 id.
 * @property verificationCount 이 공약에 남긴 인증 전체 수. 아직 받지 않은 기록도 센다.
 * @property entries 지금까지 받은 인증 기록. 최신순이다.
 * @property isExpanded 헤더를 눌러 기록을 펼쳤는지 여부.
 * @property isLoadingMore 펼친 기록의 다음 페이지를 받는 중인지 여부.
 */
@Immutable
internal data class CrewPromiseHistoryGroupUiModel(
    val id: String,
    val promiseName: String,
    val verificationCount: Int,
    val entries: ImmutableList<CrewPromiseHistoryEntryUiModel>,
    val isExpanded: Boolean = false,
    val isLoadingMore: Boolean = false,
) {
    companion object {
        /** 미리보기에 쓰는 인증 내역 그룹. */
        fun fakes(): ImmutableList<CrewPromiseHistoryGroupUiModel> = persistentListOf(
            CrewPromiseHistoryGroupUiModel(
                id = "g1",
                promiseName = "매일 30분 독서",
                verificationCount = 2,
                entries = CrewPromiseHistoryEntryUiModel.fakes(),
                isExpanded = true,
            ),
            CrewPromiseHistoryGroupUiModel(
                id = "g2",
                promiseName = "주 3회 러닝",
                verificationCount = 1,
                entries = CrewPromiseHistoryEntryUiModel.fakes().take(1).toImmutableList(),
            ),
        )
    }
}

/**
 * 인증 기록 한 건: 날짜, 내용, 응원 종류별 받은 개수.
 *
 * @property date 작성자 시간대 기준 인증 날짜.
 * @property content 글 인증. 사진만 올렸으면 `null`이다.
 */
@Immutable
internal data class CrewPromiseHistoryEntryUiModel(
    val id: String,
    val date: LocalDate,
    val content: String?,
    val cheers: ImmutableMap<CrewCheerType, Int>,
) {
    companion object {
        /** 미리보기에 쓰는 인증 기록. */
        fun fakes(): ImmutableList<CrewPromiseHistoryEntryUiModel> = persistentListOf(
            CrewPromiseHistoryEntryUiModel(
                id = "e1",
                date = LocalDate(2026, 12, 15),
                content = "오늘은 에세이 두 챕터를 읽었어요.",
                cheers = persistentMapOf(CrewCheerType.GREAT to 3, CrewCheerType.FIGHTING to 1),
            ),
            CrewPromiseHistoryEntryUiModel(
                id = "e2",
                date = LocalDate(2026, 12, 14),
                content = "출근길에 30분 읽었어요.",
                cheers = persistentMapOf(),
            ),
        )
    }
}

internal fun PromiseVerificationGroup.toUiModel(): CrewPromiseHistoryGroupUiModel = CrewPromiseHistoryGroupUiModel(
    id = promiseId,
    promiseName = promiseTitle,
    verificationCount = verificationCount,
    entries = records.map { it.toHistoryUiModel() }.toImmutableList(),
)

internal fun VerificationRecord.toHistoryUiModel(): CrewPromiseHistoryEntryUiModel = CrewPromiseHistoryEntryUiModel(
    id = verificationId,
    date = authorLocalDate,
    content = content,
    cheers = cheers.toCheerCounts(),
)
