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
