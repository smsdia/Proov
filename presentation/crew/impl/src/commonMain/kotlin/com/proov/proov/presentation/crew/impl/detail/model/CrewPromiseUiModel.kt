package com.proov.proov.presentation.crew.impl.detail.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * 모임 상세에 보여 줄 공약 한 건. [achievementRate]는 공약 달성률(0~100)이다.
 *
 * @property filter 공약의 주인. 내 공약인지 친구 공약인지에 따라 목록을 나눈다.
 */
@Immutable
internal data class CrewPromiseUiModel(
    val promiseId: String = "",
    val title: String = "",
    val info: String = "",
    val achievementRate: Int = 0,
    val filter: CrewDetailPromiseFilter = CrewDetailPromiseFilter.MINE,
) {
    companion object {
        // TODO: 서버 연동 시 공약 목록을 서버 데이터로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 공약 목록. 내 공약과 친구 공약이 섞여 있다. */
        fun fakes(): ImmutableList<CrewPromiseUiModel> = persistentListOf(
            CrewPromiseUiModel(
                promiseId = "1",
                title = "매일 30분 독서",
                info = "매일 인증",
                achievementRate = 60,
            ),
            CrewPromiseUiModel(
                promiseId = "2",
                title = "아침 6시 기상",
                info = "주 5회 인증",
                achievementRate = 25,
            ),
            CrewPromiseUiModel(
                promiseId = "3",
                title = "하루 한 문제 풀기",
                info = "매일 인증",
                achievementRate = 80,
                filter = CrewDetailPromiseFilter.FRIEND,
            ),
            CrewPromiseUiModel(
                promiseId = "4",
                title = "물 2리터 마시기",
                info = "매일 인증",
                achievementRate = 45,
                filter = CrewDetailPromiseFilter.FRIEND,
            ),
        )
    }
}
