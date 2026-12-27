package com.proov.proov.presentation.crew.impl.promise.verification.model

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalTime

/**
 * 인증 완료 화면의 요약 카드가 그리는 값. 인증 등록이 끝난 뒤에만 만든다.
 *
 * @property verificationId 방금 등록한 인증의 id. 내 인증 보러 가기에서 인증 상세를 열 때 쓴다.
 * @property verifiedTime 인증을 등록한 오늘의 시각.
 * @property todayVerifiedCount 이번 인증을 포함해 오늘 인증한 횟수.
 * @property dailyGoalCount 하루에 인증해야 하는 횟수.
 * @property previousAchievementRate 이번 인증 전 공약 달성률(%).
 * @property achievementRate 이번 인증을 반영한 공약 달성률(%).
 */
@Immutable
internal data class CrewPromiseVerificationCompleteUiModel(
    val verificationId: String,
    val verifiedTime: LocalTime,
    val todayVerifiedCount: Int,
    val dailyGoalCount: Int,
    val previousAchievementRate: Int,
    val achievementRate: Int,
) {
    companion object {
        // TODO: 공약 상세 조회 배포 후 오늘 인증 수, 하루 목표, 달성률을 상세 응답으로 채우고 제거
        /** 미리보기와 공약 상세 조회 배포 전 화면 확인에 쓰는 임시 인증 결과. [verifiedTime]에 등록한 것으로 만든다. */
        fun fake(
            verifiedTime: LocalTime,
        ): CrewPromiseVerificationCompleteUiModel = CrewPromiseVerificationCompleteUiModel(
            verificationId = "1",
            verifiedTime = verifiedTime,
            todayVerifiedCount = 2,
            dailyGoalCount = 2,
            previousAchievementRate = 88,
            achievementRate = 92,
        )
    }
}
