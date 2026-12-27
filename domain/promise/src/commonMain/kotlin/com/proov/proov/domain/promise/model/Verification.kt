package com.proov.proov.domain.promise.model

import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/** 인증에 보낼 수 있는 응원 종류. */
enum class CheerType { GREAT_JOB, CONGRATULATIONS, KEEP_GOING, CHEER_UP }

/**
 * 방금 등록한 인증.
 *
 * @property recordedAt 서버가 요청을 받은 시각
 * @property authorLocalDate 작성자 시간대 기준 인증 날짜
 */
data class RegisteredVerification(
    val verificationId: String,
    val promiseId: String,
    val recordedAt: Instant,
    val authorLocalDate: LocalDate,
)

/**
 * 공약에 남긴 인증 한 건.
 *
 * @property content 인증 글. 사진만 올린 인증이면 `null`
 * @property photoUrl 인증 사진 주소. 서버가 사진을 내려주기 전까지 항상 `null`
 * @property authorLocalDate 작성자 시간대 기준 인증 날짜. 보는 사람의 시간대로 바꾸지 않는다
 * @property cheers 응원 종류별 받은 횟수. 받은 적 없는 종류는 빠진다
 */
data class VerificationRecord(
    val verificationId: String,
    val content: String?,
    val photoUrl: String?,
    val recordedAt: Instant,
    val authorLocalDate: LocalDate,
    val cheers: Map<CheerType, Int>,
)

/** 커서로 이어 읽는 목록의 한 페이지. [nextCursor]가 `null`이면 마지막 페이지다. */
data class CursorPage<T>(val items: List<T>, val nextCursor: String?)

/**
 * 인증 상세.
 *
 * @property isMine 내 인증인지 여부
 * @property cheered 내가 이 인증에 응원을 보냈는지 여부
 */
data class VerificationDetail(
    val verificationId: String,
    val promiseId: String,
    val promiseTitle: String,
    val crewId: String,
    val crewName: String,
    val ownerNickname: String,
    val isMine: Boolean,
    val content: String?,
    val photoUrl: String?,
    val recordedAt: Instant,
    val authorLocalDate: LocalDate,
    val cheers: Map<CheerType, Int>,
    val cheered: Boolean,
)

/**
 * 나의 인증 기록에서 공약 하나로 묶은 인증.
 *
 * @property records 최신순 인증. 공약마다 일부만 담긴다
 * @property nextRecordsCursor 이 공약의 인증을 이어 읽을 커서. 공약별 인증 기록 조회에 넘긴다
 */
data class PromiseVerificationGroup(
    val promiseId: String,
    val promiseTitle: String,
    val crewId: String,
    val crewName: String,
    val verificationCount: Int,
    val records: List<VerificationRecord>,
    val nextRecordsCursor: String?,
)
