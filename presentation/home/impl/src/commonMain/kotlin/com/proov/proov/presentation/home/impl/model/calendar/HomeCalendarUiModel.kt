package com.proov.proov.presentation.home.impl.model.calendar

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import kotlinx.datetime.plus

private const val DAYS_IN_WEEK = 7
private const val THURSDAY_OFFSET = 3

@Immutable
internal data class HomeCalendarDayUiModel(val dayOfMonth: Int, val level: ActivityLevel, val isToday: Boolean)

/**
 * 월요일에 시작하는 한 주의 캘린더 표시 모델. 월과 주차는 그 주의 목요일이 속한 달을 기준으로 정한다.
 */
@Immutable
internal data class HomeCalendarUiModel(
    val month: Int,
    val weekOfMonth: Int,
    val days: ImmutableList<HomeCalendarDayUiModel>,
) {
    companion object {
        fun from(
            today: LocalDate,
        ): HomeCalendarUiModel {
            val monday = today.plus(-(today.dayOfWeek.ordinal), DateTimeUnit.DAY)
            val thursday = monday.plus(THURSDAY_OFFSET, DateTimeUnit.DAY)

            return HomeCalendarUiModel(
                month = thursday.month.number,
                weekOfMonth = (thursday.day - 1) / DAYS_IN_WEEK + 1,
                days = List(DAYS_IN_WEEK) { index ->
                    val date = monday.plus(index, DateTimeUnit.DAY)
                    HomeCalendarDayUiModel(
                        dayOfMonth = date.day,
                        level = ActivityLevel.fromVerificationCount(
                            count = 0,
                            isFuture = date > today,
                        ),
                        isToday = date == today,
                    )
                }.toImmutableList(),
            )
        }
    }
}
