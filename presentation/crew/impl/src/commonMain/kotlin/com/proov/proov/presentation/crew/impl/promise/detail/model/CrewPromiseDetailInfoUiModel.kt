package com.proov.proov.presentation.crew.impl.promise.detail.model

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriod
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

/**
 * 공약 상세 화면의 상세 정보 탭이 그리는 값.
 *
 * @property currentStatus 서버가 내려 주는 `주 3회 중 1회 달성` 같은 현재 상태 문구.
 * @property verifyMethods 선택지 순서대로 정렬한 인증 방식.
 * @property reminderTime 인증 알림 시간. 알림을 껐으면 `null`이다.
 */
@Immutable
internal data class CrewPromiseDetailInfoUiModel(
    val currentStatus: String,
    val frequency: CrewPromiseFrequency,
    val weeklyDays: Int,
    val dailyCount: Int,
    val period: CrewPromisePeriod,
    val verifyMethods: ImmutableList<CrewPromiseVerifyMethod>,
    val reminderTime: LocalTime?,
) {
    companion object {
        // TODO: 서버 연동 시 공약 상세 응답으로 교체하고 제거
        /** 미리보기와 서버 연동 전 화면 확인에 쓰는 임시 상세 정보. */
        fun fake(): CrewPromiseDetailInfoUiModel = CrewPromiseDetailInfoUiModel(
            currentStatus = "주 3회 중 1회 달성",
            frequency = CrewPromiseFrequency.WEEKLY,
            weeklyDays = 3,
            dailyCount = 1,
            period = CrewPromisePeriod(LocalDate(2026, 11, 9), LocalDate(2026, 12, 6)),
            verifyMethods = persistentListOf(CrewPromiseVerifyMethod.PHOTO),
            reminderTime = LocalTime(hour = 8, minute = 0),
        )
    }
}
