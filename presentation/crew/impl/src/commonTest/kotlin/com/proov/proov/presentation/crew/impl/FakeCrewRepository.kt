package com.proov.proov.presentation.crew.impl

import com.proov.proov.core.model.paging.CursorPage
import com.proov.proov.domain.crew.model.Crew
import com.proov.proov.domain.crew.model.CrewCreated
import com.proov.proov.domain.crew.model.CrewDetail
import com.proov.proov.domain.crew.model.CrewInvitation
import com.proov.proov.domain.crew.model.CrewLeavePreview
import com.proov.proov.domain.crew.model.CrewMember
import com.proov.proov.domain.crew.model.CrewPage
import com.proov.proov.domain.crew.model.CrewPromise
import com.proov.proov.domain.crew.model.CrewPromises
import com.proov.proov.domain.crew.model.CrewRole
import com.proov.proov.domain.crew.model.CrewStatus
import com.proov.proov.domain.crew.model.CrewTodayVerification
import com.proov.proov.domain.crew.repository.CrewRepository
import kotlinx.coroutines.CompletableDeferred
import kotlin.time.Clock
import kotlin.time.Instant

internal val fixedNow: Instant = Instant.parse("2026-12-25T03:00:00Z")

internal val fixedClock = object : Clock {
    override fun now(): Instant = fixedNow
}

internal fun crew(
    id: String,
    endedAt: Instant? = null,
) = Crew(
    id = id,
    name = "모임 $id",
    ownerNickname = "성실한 수달",
    memberCount = 3,
    averageAchievementRate = if (endedAt == null) 50 else null,
    endedAt = endedAt,
)

internal fun invitation(
    isAlreadyJoined: Boolean = false,
    isFull: Boolean = false,
) = CrewInvitation(
    crewId = "G1",
    crewName = "백엔드 취준방",
    ownerNickname = "씩씩한 호랑이",
    memberCount = 3,
    maxMemberCount = 10,
    isAlreadyJoined = isAlreadyJoined,
    isFull = isFull,
)

internal fun crewDetail(
    myRole: CrewRole = CrewRole.OWNER,
    endedAt: Instant? = null,
) = CrewDetail(
    id = "G1",
    name = "매일 한 걸음",
    ownerNickname = "꾸준한 너구리",
    memberCount = 2,
    maxMemberCount = 4,
    averageAchievementRate = 50,
    endedAt = endedAt,
    myRole = myRole,
    myMemberId = if (myRole == CrewRole.OWNER) "M1" else "M2",
    members = listOf(
        CrewMember(memberId = "M1", nickname = "꾸준한 너구리", role = CrewRole.OWNER),
        CrewMember(memberId = "M2", nickname = "성실한 수달", role = CrewRole.MEMBER),
    ),
)

internal fun crewPromise(
    id: String,
    cheeredToday: Boolean = false,
    isEnded: Boolean = false,
) = CrewPromise(
    promiseId = id,
    title = "공약 $id",
    authorNickname = "다정한 여우",
    weeklyTargetDays = 7,
    dailyTargetCount = 1,
    achievementRate = 25,
    isEnded = isEnded,
    cheeredToday = cheeredToday,
)

/** 함수마다 돌려줄 결과를 바꿔 끼우는 [CrewRepository]. 호출 인자를 기록한다. */
internal class FakeCrewRepository : CrewRepository {
    var crews: (CrewStatus) -> Result<List<Crew>> = { Result.success(emptyList()) }

    /** 모임 탭이 읽는 페이지. 기본값은 [crews]를 한 페이지로 돌려주고 개수도 그 크기로 채운다. */
    var crewPage: (CrewStatus, String?) -> Result<CrewPage> = { status, _ ->
        crews(status).map { list ->
            val ongoing = crews(CrewStatus.ONGOING).getOrNull()?.size ?: 0
            val ended = crews(CrewStatus.ENDED).getOrNull()?.size ?: 0
            CrewPage(crews = CursorPage(list, nextCursor = null), ongoingCount = ongoing, endedCount = ended)
        }
    }
    var created: Result<CrewCreated> = Result.success(CrewCreated(id = "G1", name = "매일 한 걸음", inviteCode = "K7QX2M9P"))
    var invitation: Result<CrewInvitation> = Result.success(invitation())
    var joined: Result<String> = Result.success("G1")
    var detail: Result<CrewDetail> = Result.success(crewDetail())
    var myPromises: Result<CrewPromises> = Result.success(CrewPromises(emptyList(), 0))
    var friendPromises: Result<CrewPromises> = Result.success(CrewPromises(emptyList(), 0))
    var todayVerifications: Result<List<CrewTodayVerification>> = Result.success(emptyList())
    var inviteCode: Result<String> = Result.success("K7QX2M9P")
    var reissued: Result<String> = Result.success("N3WC0D3X")
    var reissueGate: CompletableDeferred<Unit>? = null
    var reissueCount = 0
    var leavePreview: Result<CrewLeavePreview> = Result.success(
        CrewLeavePreview(crewName = "매일 한 걸음", promiseCount = 2, verificationCount = 4, receivedCheerCount = 5),
    )

    var ended: Result<Unit> = Result.success(Unit)
    var left: Result<Unit> = Result.success(Unit)
    var kicked: Result<Unit> = Result.success(Unit)

    /** 값이 있으면 종료, 나가기, 내보내기가 이 신호를 받을 때까지 멈춘다. 요청 중 상태를 시험할 때 쓴다. */
    var manageGate: CompletableDeferred<Unit>? = null

    var endCount = 0
        private set
    var leaveCount = 0
        private set
    val kickedMemberIds = mutableListOf<String>()

    var createdWith: Pair<String, Int>? = null
        private set

    /** 값이 있으면 초대 코드 조회가 이 신호를 받을 때까지 멈춘다. 조회 중 상태를 시험할 때 쓴다. */
    var invitationGate: CompletableDeferred<Unit>? = null

    var invitationCode: String? = null
        private set
    var joinedWith: Pair<String, String>? = null
        private set

    override suspend fun getCrews(
        status: CrewStatus,
    ): Result<List<Crew>> = crews(status)

    override suspend fun getCrewPage(
        status: CrewStatus,
        cursor: String?,
    ): Result<CrewPage> = crewPage(status, cursor)

    override suspend fun createCrew(
        name: String,
        capacity: Int,
    ): Result<CrewCreated> {
        createdWith = name to capacity
        return created
    }

    override suspend fun getInvitation(
        inviteCode: String,
    ): Result<CrewInvitation> {
        invitationCode = inviteCode
        invitationGate?.await()
        return invitation
    }

    override suspend fun joinCrew(
        crewId: String,
        inviteCode: String,
    ): Result<String> {
        joinedWith = crewId to inviteCode
        return joined
    }

    override suspend fun getCrewDetail(
        crewId: String,
    ): Result<CrewDetail> = detail

    override suspend fun getMyPromises(
        crewId: String,
    ): Result<CrewPromises> = myPromises

    override suspend fun getFriendPromises(
        crewId: String,
    ): Result<CrewPromises> = friendPromises

    override suspend fun getTodayVerifications(
        crewId: String,
    ): Result<List<CrewTodayVerification>> = todayVerifications

    override suspend fun getInviteCode(
        crewId: String,
    ): Result<String> = inviteCode

    override suspend fun reissueInviteCode(
        crewId: String,
    ): Result<String> {
        reissueCount++
        reissueGate?.await()
        return reissued
    }

    override suspend fun getLeavePreview(
        crewId: String,
    ): Result<CrewLeavePreview> = leavePreview

    override suspend fun endCrew(
        crewId: String,
    ): Result<Unit> {
        endCount++
        manageGate?.await()
        return ended
    }

    override suspend fun leaveCrew(
        crewId: String,
    ): Result<Unit> {
        leaveCount++
        manageGate?.await()
        return left
    }

    override suspend fun kickMember(
        crewId: String,
        memberId: String,
    ): Result<Unit> {
        kickedMemberIds += memberId
        manageGate?.await()
        return kicked
    }
}
