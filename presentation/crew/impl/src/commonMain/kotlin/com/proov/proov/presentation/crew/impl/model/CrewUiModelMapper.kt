package com.proov.proov.presentation.crew.impl.model

import com.proov.proov.domain.crew.model.Crew
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** 목록 카드로 바꾼다. 종료일은 [timeZone]의 날짜로 바꾸고, [today]와 같은 해면 연도를 생략한다. */
internal fun Crew.toUiModel(
    timeZone: TimeZone,
    today: LocalDate,
): CrewUiModel = CrewUiModel(
    crewId = id,
    name = name,
    memberSummary = crewMemberSummary(ownerNickname, memberCount),
    achievementRate = averageAchievementRate ?: 0,
    memberCount = memberCount,
    endedDate = endedAt?.toEndedDate(timeZone, today),
)

/** 진행 중 모임 카드와 모임 상세가 함께 쓰는 "○○○ 외 N명" 문구 재료. */
internal fun crewMemberSummary(
    ownerNickname: String?,
    memberCount: Int,
): CrewMemberSummary = when {
    ownerNickname == null -> CrewMemberSummary.MemberCount(memberCount)
    memberCount <= 1 -> CrewMemberSummary.OwnerOnly(ownerNickname)
    else -> CrewMemberSummary.OwnerWithOthers(ownerNickname, memberCount - 1)
}

private fun Instant.toEndedDate(
    timeZone: TimeZone,
    today: LocalDate,
): CrewEndedDate = toLocalDateTime(timeZone).date.toEndedDate(today)

/** 종료일 표시로 바꾼다. [today]와 같은 해면 연도를 생략한다. */
internal fun LocalDate.toEndedDate(
    today: LocalDate,
): CrewEndedDate = CrewEndedDate(
    year = year.takeIf { it != today.year },
    month = month.number,
    day = day,
)
