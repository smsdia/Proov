package com.proov.proov.data.user

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.user.model.UserException
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class UserRepositoryImplTest {
    @Test
    fun 내_정보는_id와_닉네임을_매핑하고_아직_없는_필드는_무시한다() = runTest {
        var path = ""
        val repository = userRepository { request ->
            path = request.url.encodedPath
            ok("""{"id":"U1","nickname":"성실한 수달","timeZone":"Asia/Seoul"}""")
        }

        val profile = repository.getMyProfile().getOrThrow()

        assertEquals("/api/v1/users/me", path)
        assertEquals("U1", profile.id)
        assertEquals("성실한 수달", profile.nickname)
    }

    @Test
    fun 닉네임_수정은_PATCH로_닉네임만_보낸다() = runTest {
        var method = HttpMethod.Get
        var body = ""
        val repository = userRepository { request ->
            method = request.method
            body = request.bodyText
            ok("""{"id":"U1","nickname":"다정한 수달"}""")
        }

        val profile = repository.updateNickname("다정한 수달").getOrThrow()

        assertEquals(HttpMethod.Patch, method)
        assertEquals("""{"nickname":"다정한 수달"}""", body)
        assertEquals("다정한 수달", profile.nickname)
    }

    @Test
    fun 연속_인증_일수는_현재와_최고를_매핑한다() = runTest {
        var path = ""
        val repository = userRepository { request ->
            path = request.url.encodedPath
            ok("""{"currentStreakDays":2,"longestStreakDays":7}""")
        }

        val streak = repository.getVerificationStreak().getOrThrow()

        assertEquals("/api/v1/users/me/verification-streak", path)
        assertEquals(2, streak.currentDays)
        assertEquals(7, streak.longestDays)
    }

    @Test
    fun 닉네임_거절은_UserException으로_바꾼다() = runTest {
        val cases = mapOf(
            "NICKNAME_TAKEN" to UserException.NicknameTaken::class,
            "NICKNAME_LENGTH" to UserException.InvalidNickname::class,
            "NICKNAME_INVALID_CHAR" to UserException.InvalidNickname::class,
            "NICKNAME_EMOJI_NOT_ALLOWED" to UserException.InvalidNickname::class,
        )
        cases.forEach { (code, type) ->
            val repository = userRepository { fail(HttpStatusCode.BadRequest, code) }

            val error = repository.updateNickname("닉네임").exceptionOrNull()

            assertTrue(type.isInstance(error), "$code → $error")
        }
    }

    @Test
    fun 화면이_분기하지_않는_코드는_Api로_남긴다() = runTest {
        val repository = userRepository { fail(HttpStatusCode.BadRequest, "INVALID_INPUT") }

        assertIs<ProovException.Api>(repository.updateNickname("닉네임").exceptionOrNull())
    }
}
