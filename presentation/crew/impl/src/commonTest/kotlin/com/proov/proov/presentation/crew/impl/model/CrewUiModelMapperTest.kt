package com.proov.proov.presentation.crew.impl.model

import com.proov.proov.domain.crew.model.Crew
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class CrewUiModelMapperTest {
    private val seoul = TimeZone.of("Asia/Seoul")
    private val today = LocalDate(2026, 12, 25)

    private fun crew(
        ownerNickname: String? = "성실한 수달",
        memberCount: Int = 3,
        endedAt: Instant? = null,
    ) = Crew(
        id = "G1",
        name = "매일 한 걸음",
        ownerNickname = ownerNickname,
        memberCount = memberCount,
        averageAchievementRate = null,
        endedAt = endedAt,
    )

    @Test
    fun 모임장과_다른_인원이_있으면_외_N명으로_보여_준다() {
        assertEquals(
            CrewMemberSummary.OwnerWithOthers("성실한 수달", 2),
            crew(memberCount = 3).toUiModel(seoul, today).memberSummary,
        )
    }

    @Test
    fun 모임장_혼자면_닉네임만_보여_준다() {
        assertEquals(
            CrewMemberSummary.OwnerOnly("성실한 수달"),
            crew(memberCount = 1).toUiModel(seoul, today).memberSummary,
        )
    }

    @Test
    fun 모임장이_없으면_인원수만_보여_준다() {
        assertEquals(
            CrewMemberSummary.MemberCount(3),
            crew(ownerNickname = null).toUiModel(seoul, today).memberSummary,
        )
    }

    @Test
    fun 종료일은_기기_시간대의_날짜로_바꾸고_올해면_연도를_생략한다() {
        val ended = crew(endedAt = Instant.parse("2026-08-31T16:00:00Z")).toUiModel(seoul, today)

        assertEquals(CrewEndedDate(year = null, month = 9, day = 1), ended.endedDate)
    }

    @Test
    fun 다른_해에_종료됐으면_연도를_붙인다() {
        val ended = crew(endedAt = Instant.parse("2025-08-31T03:00:00Z")).toUiModel(seoul, today)

        assertEquals(CrewEndedDate(year = 2025, month = 8, day = 31), ended.endedDate)
    }

    @Test
    fun 종료_시각이_없으면_진행_중이고_달성률이_없으면_0이다() {
        val ongoing = crew().toUiModel(seoul, today)

        assertEquals(null, ongoing.endedDate)
        assertEquals(0, ongoing.achievementRate)
    }
}
