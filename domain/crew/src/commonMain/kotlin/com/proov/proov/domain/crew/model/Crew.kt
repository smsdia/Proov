package com.proov.proov.domain.crew.model

import com.proov.proov.core.model.paging.CursorPage
import kotlin.time.Instant

/** 내 모임 목록을 진행 상태로 나누는 기준. */
enum class CrewStatus { ONGOING, ENDED }

/**
 * 내 모임 목록의 모임 한 건.
 *
 * @property ownerNickname 모임장 닉네임. 모임장 참여가 없으면 `null`
 * @property memberCount 모임장을 포함한 현재 인원
 * @property averageAchievementRate 진행 중 모임의 공약 달성률 평균(0~100). 종료된 모임은 `null`
 * @property endedAt 종료 시각. 진행 중이면 `null`
 */
data class Crew(
    val id: String,
    val name: String,
    val ownerNickname: String?,
    val memberCount: Int,
    val averageAchievementRate: Int?,
    val endedAt: Instant?,
)

/**
 * 내 모임 목록의 한 페이지와 두 상태의 전체 모임 수. 개수는 조회한 상태와 페이지에 관계없이 전체 수다.
 *
 * @property crews 조회한 상태의 모임 한 페이지
 * @property ongoingCount 참여 중인 진행 중 모임 전체 수
 * @property endedCount 참여 중인 종료된 모임 전체 수
 */
data class CrewPage(val crews: CursorPage<Crew>, val ongoingCount: Int, val endedCount: Int)

/** 모임 생성 결과. [name]은 서버가 공백을 정리해 실제로 저장한 이름이다. */
data class CrewCreated(val id: String, val name: String, val inviteCode: String)

/**
 * 초대 코드로 조회한 입장 전 모임 카드.
 *
 * @property memberCount 모임장을 포함한 현재 인원
 * @property maxMemberCount 모임장을 포함한 정원
 */
data class CrewInvitation(
    val crewId: String,
    val crewName: String,
    val ownerNickname: String,
    val memberCount: Int,
    val maxMemberCount: Int,
    val isAlreadyJoined: Boolean,
    val isFull: Boolean,
)
