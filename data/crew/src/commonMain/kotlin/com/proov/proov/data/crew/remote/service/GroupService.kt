package com.proov.proov.data.crew.remote.service

import com.proov.proov.core.network.di.AuthHttpClient
import com.proov.proov.core.network.model.BaseResponse
import com.proov.proov.data.crew.remote.dto.request.CreateGroupRequest
import com.proov.proov.data.crew.remote.dto.request.InviteCodeRequest
import com.proov.proov.data.crew.remote.dto.response.CreateGroupResponse
import com.proov.proov.data.crew.remote.dto.response.GroupDetailResponse
import com.proov.proov.data.crew.remote.dto.response.GroupIdResponse
import com.proov.proov.data.crew.remote.dto.response.GroupInvitationResponse
import com.proov.proov.data.crew.remote.dto.response.GroupPromisesResponse
import com.proov.proov.data.crew.remote.dto.response.GroupVerificationsResponse
import com.proov.proov.data.crew.remote.dto.response.GroupsResponse
import com.proov.proov.data.crew.remote.dto.response.InviteCodeResponse
import com.proov.proov.data.crew.remote.dto.response.LeavePreviewResponse
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/** 모임(서버 용어 group) 엔드포인트. 모두 로그인 후 호출하므로 `@AuthHttpClient`를 쓴다. 계약은 `docs/server/crew.md`. */
@Inject
internal class GroupService(@AuthHttpClient private val client: HttpClient) {
    suspend fun getGroups(
        status: String,
        cursor: String?,
        size: Int,
    ): GroupsResponse = client.get("api/v1/groups") {
        parameter("status", status)
        parameter("cursor", cursor)
        parameter("size", size)
    }
        .body<BaseResponse<GroupsResponse>>()
        .requireData()

    suspend fun createGroup(
        request: CreateGroupRequest,
    ): CreateGroupResponse = client.post("api/v1/groups") { setBody(request) }
        .body<BaseResponse<CreateGroupResponse>>()
        .requireData()

    suspend fun getInvitation(
        request: InviteCodeRequest,
    ): GroupInvitationResponse = client.post("api/v1/groups/invitations") { setBody(request) }
        .body<BaseResponse<GroupInvitationResponse>>()
        .requireData()

    suspend fun join(
        groupId: String,
        request: InviteCodeRequest,
    ): GroupIdResponse = client.post("api/v1/groups/$groupId/members") { setBody(request) }
        .body<BaseResponse<GroupIdResponse>>()
        .requireData()

    suspend fun getDetail(
        groupId: String,
    ): GroupDetailResponse = client.get("api/v1/groups/$groupId")
        .body<BaseResponse<GroupDetailResponse>>()
        .requireData()

    suspend fun getMyPromises(
        groupId: String,
    ): GroupPromisesResponse = client.get("api/v1/groups/$groupId/promises/me")
        .body<BaseResponse<GroupPromisesResponse>>()
        .requireData()

    suspend fun getFriendPromises(
        groupId: String,
    ): GroupPromisesResponse = client.get("api/v1/groups/$groupId/promises/friends")
        .body<BaseResponse<GroupPromisesResponse>>()
        .requireData()

    suspend fun getTodayVerifications(
        groupId: String,
        size: Int,
    ): GroupVerificationsResponse = client.get("api/v1/groups/$groupId/verifications") { parameter("size", size) }
        .body<BaseResponse<GroupVerificationsResponse>>()
        .requireData()

    suspend fun getInviteCode(
        groupId: String,
    ): InviteCodeResponse = client.get("api/v1/groups/$groupId/invite-code")
        .body<BaseResponse<InviteCodeResponse>>()
        .requireData()

    suspend fun reissueInviteCode(
        groupId: String,
    ): InviteCodeResponse = client.post("api/v1/groups/$groupId/invite-code")
        .body<BaseResponse<InviteCodeResponse>>()
        .requireData()

    suspend fun getLeavePreview(
        groupId: String,
    ): LeavePreviewResponse = client.get("api/v1/groups/$groupId/leave-preview")
        .body<BaseResponse<LeavePreviewResponse>>()
        .requireData()

    suspend fun endGroup(
        groupId: String,
    ) {
        client.post("api/v1/groups/$groupId/end")
    }

    suspend fun leaveGroup(
        groupId: String,
    ) {
        client.delete("api/v1/groups/$groupId/members/me")
    }

    suspend fun kickMember(
        groupId: String,
        groupMemberId: String,
    ) {
        client.delete("api/v1/groups/$groupId/members/$groupMemberId")
    }
}
