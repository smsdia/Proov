package com.proov.proov.presentation.mypage.impl.model

import androidx.compose.runtime.Immutable

/**
 * 마이페이지 상단 내 정보 카드가 그리는 사용자 정보.
 *
 * @property profileImageUrl 프로필 사진. 등록하지 않았으면 `null`.
 * @property crewCount 참여 중인 모임 수.
 * @property streakDays 지금까지 이어 온 연속 인증 일수.
 * @property maxStreakDays 가장 길게 이어 간 연속 인증 일수.
 * @property reminderPromiseCount 알림을 켠 공약 수. 메뉴 카드의 알림 설정 옆에 보여 준다.
 */
@Immutable
internal data class MyPageUserUiModel(
    val nickname: String = "",
    val profileImageUrl: String? = null,
    val crewCount: Int = 0,
    val streakDays: Int = 0,
    val maxStreakDays: Int = 0,
    val reminderPromiseCount: Int = 0,
) {
    companion object {
        // TODO: 서버 연동 시 내 정보 응답으로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 사용자. */
        fun fake(): MyPageUserUiModel = MyPageUserUiModel(
            nickname = "가나디 안경 빡빡빡 닦아주기",
            profileImageUrl = null,
            crewCount = 3,
            streakDays = 10,
            maxStreakDays = 20,
            reminderPromiseCount = 3,
        )

        // TODO: 서버 연동 시 닉네임 중복 검사 API로 교체하고 제거
        /** 서버 연동 전 프로필 수정의 중복 검사에 쓰는 임시 사용 중 닉네임 목록. */
        fun fakeTakenNicknames(): Set<String> = setOf("달리는 판다", "느긋한 거북")
    }
}
