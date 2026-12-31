package com.proov.proov.domain.crew.repository

import com.proov.proov.domain.crew.model.Crew
import com.proov.proov.domain.crew.model.CrewCreated
import com.proov.proov.domain.crew.model.CrewDetail
import com.proov.proov.domain.crew.model.CrewInvitation
import com.proov.proov.domain.crew.model.CrewLeavePreview
import com.proov.proov.domain.crew.model.CrewPage
import com.proov.proov.domain.crew.model.CrewPromises
import com.proov.proov.domain.crew.model.CrewStatus
import com.proov.proov.domain.crew.model.CrewTodayVerification

/**
 * 모임 계약. 캐시 없이 매번 서버에서 읽는다. 실패는 [CrewException][com.proov.proov.domain.crew.model.CrewException]과
 * `ProovException`으로 전달한다. 현재 참여자가 아니면 조회 계열은 `CrewException.NotFound`로 실패한다.
 */
interface CrewRepository {
    /** [status]에 해당하는 내 모임 전체. 모든 페이지를 이어 읽으므로 고르기 목록처럼 전체가 필요할 때만 쓴다. */
    suspend fun getCrews(
        status: CrewStatus,
    ): Result<List<Crew>>

    /** [status]에 해당하는 내 모임을 [cursor]부터 한 페이지 읽는다. `null`이면 첫 페이지다. */
    suspend fun getCrewPage(
        status: CrewStatus,
        cursor: String?,
    ): Result<CrewPage>

    /** [name]과 모임장을 포함한 정원 [capacity]로 모임을 만들고 모임장으로 참여한다. */
    suspend fun createCrew(
        name: String,
        capacity: Int,
    ): Result<CrewCreated>

    /** 초대 코드로 입장 전 카드를 조회한다. 일치하는 진행 중 모임이 없으면 `CrewException.InviteCodeNotFound`. */
    suspend fun getInvitation(
        inviteCode: String,
    ): Result<CrewInvitation>

    /**
     * 모임에 입장하고 모임 ID를 돌려준다. 이미 참여 중이어도 성공한다.
     * 거절되면 `CrewException.Ended`, `InviteCodeChanged`, `CapacityReached`, `NotFound` 중 하나로 실패한다.
     */
    suspend fun joinCrew(
        crewId: String,
        inviteCode: String,
    ): Result<String>

    /** 모임 정보와 구성원. 종료된 모임도 참여 정보가 남아 있으면 조회된다. */
    suspend fun getCrewDetail(
        crewId: String,
    ): Result<CrewDetail>

    /** 모임에서 내가 만든 공약. 생성 최신순이다. */
    suspend fun getMyPromises(
        crewId: String,
    ): Result<CrewPromises>

    /** 같은 모임 친구들의 공약과 오늘 응원 여부. 생성 최신순이다. */
    suspend fun getFriendPromises(
        crewId: String,
    ): Result<CrewPromises>

    /** 조회하는 회원 시간대 기준 오늘의 인증. 모임 화면에 보여 줄 최신 10건만 읽는다. */
    suspend fun getTodayVerifications(
        crewId: String,
    ): Result<List<CrewTodayVerification>>

    /** 현재 초대 코드. 종료된 모임이면 `CrewException.Ended`. */
    suspend fun getInviteCode(
        crewId: String,
    ): Result<String>

    /** 모임장만 초대 코드를 새로 발급한다. 이전 코드로는 더 이상 입장할 수 없다. */
    suspend fun reissueInviteCode(
        crewId: String,
    ): Result<String>

    /** 모임 나가기 확인 전에 보여 줄 내 기록 수. 모임장이거나 종료된 모임이면 실패한다. */
    suspend fun getLeavePreview(
        crewId: String,
    ): Result<CrewLeavePreview>

    /** 모임장이 모임을 종료한다. 이미 종료된 모임도 성공한다. */
    suspend fun endCrew(
        crewId: String,
    ): Result<Unit>

    /** 일반 참여자가 모임에서 나가며 이 모임의 내 기록을 지운다. 종료된 모임이면 `CrewException.Ended`. */
    suspend fun leaveCrew(
        crewId: String,
    ): Result<Unit>

    /**
     * 모임장이 [memberId] 참여자를 내보낸다. [memberId]는 회원 ID가 아니라 모임 참여 ID다. 초대 코드는 서버가 새로 바꾼다.
     * 이미 나간 멤버면 `CrewException.MemberNotFound`, 종료된 모임이면 `CrewException.Ended`.
     */
    suspend fun kickMember(
        crewId: String,
        memberId: String,
    ): Result<Unit>
}
