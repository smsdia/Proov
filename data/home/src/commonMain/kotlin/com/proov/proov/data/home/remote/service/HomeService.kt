package com.proov.proov.data.home.remote.service

import com.proov.proov.core.network.di.AuthHttpClient
import com.proov.proov.core.network.model.BaseResponse
import com.proov.proov.data.home.remote.dto.response.AverageAchievementResponse
import com.proov.proov.data.home.remote.dto.response.CalendarResponse
import com.proov.proov.data.home.remote.dto.response.OnboardingResponse
import com.proov.proov.data.home.remote.dto.response.TodayPromisesResponse
import com.proov.proov.data.home.remote.dto.response.TodayVerificationResponse
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

/** 홈 엔드포인트. 모두 로그인 후 호출하므로 `@AuthHttpClient`를 쓴다. 계약은 `docs/server/home.md`. */
@Inject
internal class HomeService(@AuthHttpClient private val client: HttpClient) {
    /** 온보딩 상태 조회. */
    suspend fun getOnboarding(): OnboardingResponse = client.get("api/v1/home/onboarding")
        .body<BaseResponse<OnboardingResponse>>()
        .requireData()

    /** 오늘의 내 공약 전체 조회. `status`는 보내지 않는다. */
    suspend fun getTodayPromises(): TodayPromisesResponse = client.get("api/v1/home/today-promises")
        .body<BaseResponse<TodayPromisesResponse>>()
        .requireData()

    /** 오늘 인증 현황 조회. */
    suspend fun getTodayVerification(): TodayVerificationResponse = client.get("api/v1/home/today-verification")
        .body<BaseResponse<TodayVerificationResponse>>()
        .requireData()

    /** [startDate]부터 [endDate]까지(`YYYY-MM-DD`, 최대 31일) 날짜별 달성률 조회. */
    suspend fun getCalendar(
        startDate: String,
        endDate: String,
    ): CalendarResponse = client.get("api/v1/home/calendar") {
        parameter("startDate", startDate)
        parameter("endDate", endDate)
    }
        .body<BaseResponse<CalendarResponse>>()
        .requireData()

    /** [startDate]부터 [endDate]까지(`YYYY-MM-DD`, 최대 31일) 평균 달성률 조회. */
    suspend fun getAverageAchievements(
        startDate: String,
        endDate: String,
    ): AverageAchievementResponse = client.get("api/v1/home/average-achievements") {
        parameter("startDate", startDate)
        parameter("endDate", endDate)
    }
        .body<BaseResponse<AverageAchievementResponse>>()
        .requireData()
}
