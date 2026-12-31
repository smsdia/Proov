package com.proov.proov.data.crew.repository

import com.proov.proov.core.common.util.suspendRunCatching
import com.proov.proov.data.crew.remote.dto.request.CreateGroupRequest
import com.proov.proov.data.crew.remote.dto.request.InviteCodeRequest
import com.proov.proov.data.crew.remote.service.GroupService
import com.proov.proov.domain.crew.model.Crew
import com.proov.proov.domain.crew.model.CrewCreated
import com.proov.proov.domain.crew.model.CrewDetail
import com.proov.proov.domain.crew.model.CrewInvitation
import com.proov.proov.domain.crew.model.CrewLeavePreview
import com.proov.proov.domain.crew.model.CrewPage
import com.proov.proov.domain.crew.model.CrewPromises
import com.proov.proov.domain.crew.model.CrewStatus
import com.proov.proov.domain.crew.model.CrewTodayVerification
import com.proov.proov.domain.crew.repository.CrewRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

// 모임 화면은 오늘의 인증을 최신 10건만 보여 준다
private const val TODAY_VERIFICATION_SIZE = 10

// 모임 탭은 서버 기본값으로 한 페이지씩 읽는다
private const val CREW_PAGE_SIZE = 20

// 전체를 모을 때는 요청 수를 줄이려고 서버 최대값으로 읽는다
private const val CREW_ALL_PAGE_SIZE = 100

/** 상태를 갖지 않고 매번 서버에서 읽는다. */
@Inject
@ContributesBinding(AppScope::class)
class CrewRepositoryImpl internal constructor(private val service: GroupService) : CrewRepository {
    override suspend fun getCrews(
        status: CrewStatus,
    ): Result<List<Crew>> = request {
        buildList {
            var cursor: String? = null
            do {
                val page = service.getGroups(status.name, cursor, CREW_ALL_PAGE_SIZE).toDomain().crews
                addAll(page.items)
                // 서버가 같은 커서를 다시 주면 끝나지 않으므로 거기서 멈춘다
                cursor = page.nextCursor?.takeIf { it != cursor }
            } while (cursor != null)
        }
    }

    override suspend fun getCrewPage(
        status: CrewStatus,
        cursor: String?,
    ): Result<CrewPage> = request { service.getGroups(status.name, cursor, CREW_PAGE_SIZE).toDomain() }

    override suspend fun createCrew(
        name: String,
        capacity: Int,
    ): Result<CrewCreated> = request { service.createGroup(CreateGroupRequest(name, capacity)).toDomain() }

    override suspend fun getInvitation(
        inviteCode: String,
    ): Result<CrewInvitation> = request { service.getInvitation(InviteCodeRequest(inviteCode)).toDomain() }

    override suspend fun joinCrew(
        crewId: String,
        inviteCode: String,
    ): Result<String> = request { service.join(crewId, InviteCodeRequest(inviteCode)).groupId }

    override suspend fun getCrewDetail(
        crewId: String,
    ): Result<CrewDetail> = request { service.getDetail(crewId).toDomain() }

    override suspend fun getMyPromises(
        crewId: String,
    ): Result<CrewPromises> = request { service.getMyPromises(crewId).toDomain() }

    override suspend fun getFriendPromises(
        crewId: String,
    ): Result<CrewPromises> = request { service.getFriendPromises(crewId).toDomain() }

    override suspend fun getTodayVerifications(
        crewId: String,
    ): Result<List<CrewTodayVerification>> = request {
        service.getTodayVerifications(crewId, TODAY_VERIFICATION_SIZE).toDomain()
    }

    override suspend fun getInviteCode(
        crewId: String,
    ): Result<String> = request { service.getInviteCode(crewId).inviteCode }

    override suspend fun reissueInviteCode(
        crewId: String,
    ): Result<String> = request { service.reissueInviteCode(crewId).inviteCode }

    override suspend fun getLeavePreview(
        crewId: String,
    ): Result<CrewLeavePreview> = request { service.getLeavePreview(crewId).toDomain() }

    override suspend fun endCrew(
        crewId: String,
    ): Result<Unit> = request { service.endGroup(crewId) }

    override suspend fun leaveCrew(
        crewId: String,
    ): Result<Unit> = request { service.leaveGroup(crewId) }

    // 새 초대 코드는 초대 시트가 열 때마다 다시 받으므로 읽지 않는다
    override suspend fun kickMember(
        crewId: String,
        memberId: String,
    ): Result<Unit> = request { service.kickMember(crewId, memberId) }

    private suspend inline fun <T> request(
        crossinline block: suspend () -> T,
    ): Result<T> = suspendRunCatching { mapCrewErrors { block() } }
}
