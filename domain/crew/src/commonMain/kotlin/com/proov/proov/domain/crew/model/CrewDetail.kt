package com.proov.proov.domain.crew.model

import kotlin.time.Instant

/** 모임 안에서의 역할. */
enum class CrewRole { OWNER, MEMBER }

/**
 * 모임 상세 정보와 구성원.
 *
 * @property ownerNickname 모임장 닉네임. 모임장 참여가 없으면 `null`
 * @property memberCount 모임장을 포함한 현재 인원
 * @property maxMemberCount 모임장을 포함한 정원
 * @property averageAchievementRate 공약 달성률 평균(0~100). 종료된 모임은 `null`
 * @property endedAt 종료 시각. 진행 중이면 `null`
 * @property myMemberId 내 모임 참여 ID. [members]에서 나를 찾을 때 쓴다
 * @property members 모임장이 맨 앞이고 나머지는 참여 순이다
 */
data class CrewDetail(
    val id: String,
    val name: String,
    val ownerNickname: String?,
    val memberCount: Int,
    val maxMemberCount: Int,
    val averageAchievementRate: Int?,
    val endedAt: Instant?,
    val myRole: CrewRole,
    val myMemberId: String,
    val members: List<CrewMember>,
)

/** 모임 구성원 한 명. [memberId]는 회원 ID가 아니라 모임 참여 ID다. */
data class CrewMember(val memberId: String, val nickname: String, val role: CrewRole)

/** 모임 상세 공약 탭의 목록. [promiseCount]는 탭에 보여 줄 개수다. */
data class CrewPromises(val promises: List<CrewPromise>, val promiseCount: Int)

/**
 * 모임 상세 공약 탭의 공약 한 건. 공약 원본이 아니라 모임 화면에 보여 줄 요약이다.
 *
 * @property weeklyTargetDays 일주일 중 인증할 날 수. 7이면 매일이다
 * @property dailyTargetCount 인증하는 날마다 인증할 횟수
 * @property achievementRate 누적 달성률(0~100). 종료된 모임의 공약은 `null`
 * @property isEnded 공약 기간이 끝났는지 여부. 서버가 작성자 시간대로 판단한 값이며 종료일 당일은 `false`
 * @property cheeredToday 내가 오늘 이 공약에 응원했는지 여부. 내 공약은 항상 `false`
 */
data class CrewPromise(
    val promiseId: String,
    val title: String,
    val authorNickname: String,
    val weeklyTargetDays: Int,
    val dailyTargetCount: Int,
    val achievementRate: Int?,
    val isEnded: Boolean,
    val cheeredToday: Boolean,
)

/**
 * 모임의 오늘 인증 한 건.
 *
 * @property content 인증 글. 사진만 올린 인증이면 `null`
 * @property photoUrl 인증 사진 주소. 서버가 사진을 내려주기 전까지 항상 `null`
 */
data class CrewTodayVerification(
    val verificationId: String,
    val promiseId: String,
    val promiseTitle: String,
    val authorNickname: String,
    val content: String?,
    val recordedAt: Instant,
    val photoUrl: String?,
)

/** 모임 나가기 전에 사라질 내 기록 수. [receivedCheerCount]는 내 공약과 인증이 받은 응원 수다. */
data class CrewLeavePreview(
    val crewName: String,
    val promiseCount: Int,
    val verificationCount: Int,
    val receivedCheerCount: Int,
)
