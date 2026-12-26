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
import com.proov.proov.domain.crew.model.CrewPromises
import com.proov.proov.domain.crew.model.CrewStatus
import com.proov.proov.domain.crew.model.CrewTodayVerification
import com.proov.proov.domain.crew.repository.CrewRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

// 모임 화면은 오늘의 인증을 최신 10건만 보여 준다
private const val TODAY_VERIFICATION_SIZE = 10

/** 상태를 갖지 않고 매번 서버에서 읽는다. */
@Inject
@ContributesBinding(AppScope::class)
class CrewRepositoryImpl internal constructor(private val service: GroupService) : CrewRepository {
    override suspend fun getCrews(
        status: CrewStatus,
    ): Result<List<Crew>> = request { service.getGroups(status.name).toDomain() }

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

    private suspend inline fun <T> request(
        crossinline block: suspend () -> T,
    ): Result<T> = suspendRunCatching { mapCrewErrors { block() } }
}
