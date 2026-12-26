package com.proov.proov.presentation.crew.impl.component

import androidx.compose.runtime.Composable
import com.proov.proov.presentation.crew.impl.model.CrewEndedDate
import com.proov.proov.presentation.crew.impl.model.CrewMemberSummary
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_ended_date
import proov.presentation.crew.impl.generated.resources.crew_ended_date_with_year
import proov.presentation.crew.impl.generated.resources.crew_member_summary_count
import proov.presentation.crew.impl.generated.resources.crew_member_summary_with_others

/** 모임 인원을 `○○○ 외 N명`, `○○○`, `N명 참여 중` 중 하나로 만든다. 목록 카드와 모임 상세가 함께 쓴다. */
@Composable
internal fun crewMemberSummaryText(
    summary: CrewMemberSummary,
): String = when (summary) {
    is CrewMemberSummary.OwnerOnly -> summary.ownerNickname
    is CrewMemberSummary.OwnerWithOthers ->
        stringResource(Res.string.crew_member_summary_with_others, summary.ownerNickname, summary.otherCount)
    is CrewMemberSummary.MemberCount -> stringResource(Res.string.crew_member_summary_count, summary.count)
}

/** 종료일을 `M월 d일에 종료됐어요.` 형식으로 만든다. 다른 해면 연도를 앞에 붙인다. */
@Composable
internal fun crewEndedDateText(
    date: CrewEndedDate,
): String = when (val year = date.year) {
    null -> stringResource(Res.string.crew_ended_date, date.month, date.day)
    else -> stringResource(Res.string.crew_ended_date_with_year, year, date.month, date.day)
}
