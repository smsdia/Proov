package com.proov.proov.presentation.home.impl.model.crew

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class HomeCrewUiModel(
    val crewId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val isCompleted: Boolean = false,
) {
    companion object {
        // TODO: 서버 연동 시 크루 목록을 서버 데이터로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 크루 목록. 완료와 미완료가 섞여 있다. */
        fun fakes(): ImmutableList<HomeCrewUiModel> = persistentListOf(
            HomeCrewUiModel(crewId = "1", title = "푸루루루부", subtitle = "개발하는 방"),
            HomeCrewUiModel(crewId = "2", title = "아침 러닝", subtitle = "매일 6시 기상", isCompleted = true),
            HomeCrewUiModel(crewId = "3", title = "독서 모임", subtitle = "하루 30분 독서"),
            HomeCrewUiModel(crewId = "4", title = "영어 스터디", subtitle = "주 3회 인증", isCompleted = true),
            HomeCrewUiModel(crewId = "5", title = "알고리즘", subtitle = "하루 한 문제"),
            HomeCrewUiModel(crewId = "6", title = "물 마시기", subtitle = "하루 2리터", isCompleted = true),
        )
    }
}
