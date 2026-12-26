package com.proov.proov.presentation.crew.impl.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * 모임 목록에 보여 줄 모임 한 건. [achievementRate]는 모임 평균 달성률(0~100), [memberCount]는 현재 참여 인원이다.
 *
 * @property memberSummary 진행 중 카드의 "○○○ 외 N명" 문구 재료
 * @property endedDate 종료일. 값이 있으면 종료된 모임이다
 */
@Immutable
internal data class CrewUiModel(
    val crewId: String = "",
    val name: String = "",
    val memberSummary: CrewMemberSummary = CrewMemberSummary.MemberCount(0),
    val achievementRate: Int = 0,
    val memberCount: Int = 0,
    val endedDate: CrewEndedDate? = null,
) {
    val isCompleted: Boolean
        get() = endedDate != null

    companion object {
        // TODO: 서버 연동 시 공약 만들기의 모임 선택과 공약 상세를 서버 데이터로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 모임 목록. 진행 중과 종료가 섞여 있다. */
        fun fakes(): ImmutableList<CrewUiModel> = persistentListOf(
            CrewUiModel(
                crewId = "1",
                name = "푸루루루부",
                memberSummary = CrewMemberSummary.OwnerWithOthers("날아다니는 후라이드치킨", 2),
                achievementRate = 30,
                memberCount = 3,
            ),
            CrewUiModel(
                crewId = "2",
                name = "아침 러닝",
                memberSummary = CrewMemberSummary.OwnerWithOthers("성실한 수달", 4),
                achievementRate = 72,
                memberCount = 5,
            ),
            CrewUiModel(
                crewId = "3",
                name = "독서 모임",
                memberSummary = CrewMemberSummary.OwnerOnly("다정한 여우"),
                achievementRate = 55,
                memberCount = 1,
            ),
            CrewUiModel(
                crewId = "4",
                name = "영어 스터디",
                memberCount = 6,
                endedDate = CrewEndedDate(year = null, month = 8, day = 31),
            ),
            CrewUiModel(
                crewId = "5",
                name = "알고리즘",
                memberCount = 2,
                endedDate = CrewEndedDate(year = 2025, month = 12, day = 24),
            ),
        )
    }
}

/** 진행 중 모임 카드의 인원 문구. 모임장 유무와 인원에 따라 형태가 달라진다. */
@Immutable
internal sealed interface CrewMemberSummary {
    /** 모임장 혼자인 모임. 닉네임만 보여 준다. */
    data class OwnerOnly(val ownerNickname: String) : CrewMemberSummary

    /** "○○○ 외 N명". [otherCount]는 모임장을 뺀 인원이다. */
    data class OwnerWithOthers(val ownerNickname: String, val otherCount: Int) : CrewMemberSummary

    /** 모임장 정보가 없을 때 인원수만 보여 준다. */
    data class MemberCount(val count: Int) : CrewMemberSummary
}

/** 기기 시간대 기준 모임 종료일. 올해 종료됐으면 [year]가 `null`이라 연도를 생략한다. */
@Immutable
internal data class CrewEndedDate(val year: Int?, val month: Int, val day: Int)
