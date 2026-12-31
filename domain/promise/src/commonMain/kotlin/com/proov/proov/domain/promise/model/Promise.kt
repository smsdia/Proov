package com.proov.proov.domain.promise.model

import kotlinx.datetime.LocalDate

/** 공약을 인증하는 방식. 공약마다 하나 이상 고른다. */
enum class VerificationMethod { TEXT, PHOTO }

/**
 * 공약을 만들거나 고칠 때 보내는 설정.
 *
 * @property weeklyTargetDays 일주일 중 인증할 날 수(1~7). 7이면 매일이다
 * @property dailyTargetCount 인증하는 날마다 인증할 횟수(1~10)
 * @property startsOn 시작일(포함). 수정할 때는 처음 저장된 시작일을 그대로 보낸다
 * @property endsOn 마지막 인증일(포함)
 */
data class PromiseSettings(
    val title: String,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val startsOn: LocalDate,
    val endsOn: LocalDate,
    val verificationMethods: Set<VerificationMethod>,
)

/**
 * 서버가 저장한 공약. 생성과 수정 응답이 같은 모양이다.
 *
 * @property title 서버가 공백을 정리해 저장한 제목
 * @property startsOn 첫 주 보정을 반영해 실제로 저장된 시작일
 * @property remainingRevisionCount 남은 수정 횟수
 */
data class SavedPromise(
    val promiseId: String,
    val crewId: String,
    val crewName: String,
    val title: String,
    val verificationMethods: Set<VerificationMethod>,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val startsOn: LocalDate,
    val endsOn: LocalDate,
    val revisionCount: Int,
    val remainingRevisionCount: Int,
)

/** 공약 삭제 확인 전에 보여 줄, 함께 사라질 기록 수. [receivedCheerCount]는 공약과 그 인증이 받은 응원 수다. */
data class PromiseDeletionPreview(val title: String, val verificationCount: Int, val receivedCheerCount: Int)

/**
 * 작성자만 보는 공약 설정과 이번 주 진행 상황. 공약 상세의 상세 정보 탭, 수정 화면, 인증 화면이 쓴다.
 *
 * @property startsOn 처음 저장된 시작일. 수정할 때 그대로 보낸다
 * @property thisWeekAchievedDays 이번 주(월~일)에 하루 목표 횟수를 채운 날 수. [weeklyTargetDays]를 넘지 않는다
 * @property todayVerificationCount 작성자 시간대의 오늘 남긴 인증 수
 */
data class PromiseDetail(
    val verificationMethods: Set<VerificationMethod>,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val startsOn: LocalDate,
    val endsOn: LocalDate,
    val thisWeekAchievedDays: Int,
    val todayVerificationCount: Int,
)

/**
 * 공약 상세 상단 카드의 요약. 같은 모임의 현재 참여자가 볼 수 있다.
 *
 * @property endsOn 마지막 인증일
 * @property isEnded 종료일 다음 날부터 `true`. 오늘은 작성자 시간대로 판단한다
 * @property progress 진행 중인 공약의 달성 현황. 종료된 공약이면 `null`
 * @property remainingRevisionCount 남은 수정 횟수. 작성자가 아니면 `null`
 */
data class PromiseSummary(
    val title: String,
    val crewId: String,
    val crewName: String,
    val isMine: Boolean,
    val endsOn: LocalDate,
    val isEnded: Boolean,
    val progress: PromiseProgress?,
    val remainingRevisionCount: Int?,
)

/**
 * 진행 중인 공약의 달성 현황.
 *
 * @property achievementRate 달성률(0~100). 종료된 모임의 공약이면 `null`
 * @property verificationCount 수정 전 기록을 포함한 누적 인증 수
 * @property currentStreakDays 오늘 또는 어제까지 이어진 연속 인증 날짜 수
 * @property targetVerificationCount 기간 전체의 목표 인증 수
 */
data class PromiseProgress(
    val achievementRate: Int?,
    val verificationCount: Int,
    val currentStreakDays: Int,
    val targetVerificationCount: Int,
)
