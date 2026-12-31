package com.proov.proov.domain.user.repository

import com.proov.proov.domain.user.model.UserProfile
import com.proov.proov.domain.user.model.VerificationStreak

/**
 * 로그인한 회원의 정보 계약. 캐시 없이 매번 서버에서 읽는다. 실패는
 * [UserException][com.proov.proov.domain.user.model.UserException]과 `ProovException`으로 전달한다.
 */
interface UserRepository {
    /** 내 회원 ID와 닉네임. */
    suspend fun getMyProfile(): Result<UserProfile>

    /**
     * 내 닉네임을 [nickname]으로 바꾸고 저장된 정보를 돌려준다. 가입과 같은 정책을 따른다.
     * 다른 회원이 쓰면 `UserException.NicknameTaken`, 정책에 맞지 않으면 `UserException.InvalidNickname`.
     */
    suspend fun updateNickname(
        nickname: String,
    ): Result<UserProfile>

    /** 현재와 최고 연속 인증 일수. */
    suspend fun getVerificationStreak(): Result<VerificationStreak>
}
