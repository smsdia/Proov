package com.proov.proov.presentation.crew.impl.promise.detail.history.model

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList

/** 인증 내역 그룹 한 개: 공약 이름과 그 공약의 인증 기록 목록. */
@Immutable
internal data class CrewPromiseHistoryGroupUiModel(
    val id: String,
    val promiseName: String,
    val entries: ImmutableList<CrewPromiseHistoryEntryUiModel>,
) {
    companion object {
        fun fakes(): ImmutableList<CrewPromiseHistoryGroupUiModel> = persistentListOf(
            CrewPromiseHistoryGroupUiModel("g1", "매일 30분 독서", CrewPromiseHistoryEntryUiModel.fakes()),
            CrewPromiseHistoryGroupUiModel(
                id = "g2",
                promiseName = "주 3회 러닝",
                entries = CrewPromiseHistoryEntryUiModel.fakes().take(1).toImmutableList(),
            ),
        )
    }
}

/** 인증 기록 한 건: 날짜, 내용, 응원 종류별 받은 개수. */
@Immutable
internal data class CrewPromiseHistoryEntryUiModel(
    val id: String,
    val date: String,
    val content: String,
    val cheers: ImmutableMap<CrewCheerType, Int>,
) {
    companion object {
        fun fakes(): ImmutableList<CrewPromiseHistoryEntryUiModel> = persistentListOf(
            CrewPromiseHistoryEntryUiModel(
                id = "e1",
                date = "12월 15일",
                content = "오늘은 에세이 두 챕터를 읽었어요.",
                cheers = persistentMapOf(CrewCheerType.GREAT to 3, CrewCheerType.FIGHTING to 1),
            ),
            CrewPromiseHistoryEntryUiModel(
                id = "e2",
                date = "12월 14일",
                content = "출근길에 30분 읽었어요.",
                cheers = persistentMapOf(),
            ),
        )
    }
}
