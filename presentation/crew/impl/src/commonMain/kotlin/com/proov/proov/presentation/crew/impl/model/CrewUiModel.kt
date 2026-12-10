package com.proov.proov.presentation.crew.impl.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** 모임 목록에 보여 줄 모임 한 건. [achievementRate]는 모임 평균 달성률(0~100), [memberCount]는 현재 참여 인원이다. */
@Immutable
internal data class CrewUiModel(
    val crewId: String = "",
    val name: String = "",
    val info: String = "",
    val inviteCode: String = "",
    val achievementRate: Int = 0,
    val memberCount: Int = 0,
    val isCompleted: Boolean = false,
) {
    companion object {
        // TODO: 서버 연동 시 모임 목록을 서버 데이터로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 모임 목록. 진행 중과 종료가 섞여 있다. */
        fun fakes(): ImmutableList<CrewUiModel> = persistentListOf(
            CrewUiModel(crewId = "1", name = "푸루루루부", info = "3/8명 · 매일 인증", achievementRate = 30, memberCount = 3),
            CrewUiModel(crewId = "2", name = "아침 러닝", info = "5/6명 · 매일 인증", achievementRate = 72, memberCount = 5),
            CrewUiModel(crewId = "3", name = "독서 모임", info = "4/10명 · 주 5회 인증", achievementRate = 55, memberCount = 4),
            CrewUiModel(
                crewId = "4",
                name = "영어 스터디",
                info = "6/8명 · 주 3회 인증",
                achievementRate = 100,
                memberCount = 6,
                isCompleted = true
            ),
            CrewUiModel(
                crewId = "5",
                name = "알고리즘",
                info = "2/5명 · 매일 인증",
                achievementRate = 88,
                memberCount = 2,
                isCompleted = true
            ),
        )
    }
}
