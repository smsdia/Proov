package com.proov.proov.domain.promise.model

import com.proov.proov.core.model.paging.CursorPage
import com.proov.proov.domain.promise.cheer.model.CheerType
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

/**
 * 방금 등록한 인증.
 *
 * @property recordedAt 서버가 요청을 받은 시각
 * @property authorLocalDate 작성자 시간대 기준 인증 날짜
 * @property todayVerificationCount 이번 인증을 포함해 오늘 이 공약에 남긴 인증 수
 * @property previousAchievementRate 이번 인증 직전의 공약 달성률(0~100)
 * @property achievementRate 이번 인증을 반영한 공약 달성률(0~100). 목표를 넘긴 인증이면 직전 값과 같을 수 있다
 */
data class RegisteredVerification(
    val verificationId: String,
    val promiseId: String,
    val recordedAt: Instant,
    val authorLocalDate: LocalDate,
    val todayVerificationCount: Int,
    val dailyTargetCount: Int,
    val previousAchievementRate: Int,
    val achievementRate: Int,
)

/**
 * 공약별 인증 기록 한 페이지와 공약 작성자 정보.
 *
 * @property authorNickname 공약 작성자 닉네임. 모든 기록의 작성자다
 * @property isMine 조회한 회원이 작성자인지 여부
 * @property verificationCount 페이지와 관계없는 공약의 전체 인증 수
 */
data class PromiseVerificationPage(
    val records: CursorPage<VerificationRecord>,
    val authorNickname: String,
    val isMine: Boolean,
    val verificationCount: Int,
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
