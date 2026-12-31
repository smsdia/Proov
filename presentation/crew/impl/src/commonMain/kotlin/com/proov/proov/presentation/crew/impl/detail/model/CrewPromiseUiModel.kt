package com.proov.proov.presentation.crew.impl.detail.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.crew.model.CrewPromise
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * 모임 상세에 보여 줄 공약 한 건. [achievementRate]는 공약 달성률(0~100)이다.
 *
 * @property filter 공약의 주인. 내 공약인지 친구 공약인지에 따라 목록을 나눈다.
 * @property isEnded 기간이 끝난 공약이면 `true`. 종료된 공약 카드로 그리고 인증이나 응원 버튼을 두지 않는다
 * @property isCheeredToday 오늘 이미 응원한 친구 공약이면 `true`. 응원 버튼을 비활성으로 보여 준다
 */
@Immutable
internal data class CrewPromiseUiModel(
    val promiseId: String = "",
    val title: String = "",
    val weeklyDays: Int = 7,
    val dailyCount: Int = 1,
    val achievementRate: Int = 0,
    val filter: CrewDetailPromiseFilter = CrewDetailPromiseFilter.MINE,
    val isEnded: Boolean = false,
    val isCheeredToday: Boolean = false,
) {
    /** [weeklyDays]와 [dailyCount]로 되짚은 인증 주기. 카드의 주기 문구에 쓴다. */
    val frequency: CrewPromiseFrequency
        get() = CrewPromiseFrequency.from(weeklyDays, dailyCount)

    /** 카드 아래에 보여 줄 버튼. 내 공약은 인증, 친구 공약은 오늘 응원 여부에 따라 응원 또는 응원 완료다. */
    val action: CrewPromiseAction
        get() = when {
            filter == CrewDetailPromiseFilter.MINE -> CrewPromiseAction.VERIFY
            isCheeredToday -> CrewPromiseAction.CHEERED
            else -> CrewPromiseAction.CHEER
        }

    companion object {
        /** 미리보기에 쓰는 공약 목록. 내 공약과 친구 공약이 섞여 있다. */
        fun fakes(): ImmutableList<CrewPromiseUiModel> = persistentListOf(
            CrewPromiseUiModel(promiseId = "1", title = "매일 30분 독서", achievementRate = 60),
            CrewPromiseUiModel(
                promiseId = "2",
                title = "아침 6시 기상",
                weeklyDays = 5,
                achievementRate = 25,
            ),
            CrewPromiseUiModel(
                promiseId = "3",
                title = "매일 코딩 문제 2개 풀기",
                dailyCount = 2,
                achievementRate = 88,
                filter = CrewDetailPromiseFilter.FRIEND,
                isCheeredToday = true,
            ),
            CrewPromiseUiModel(
                promiseId = "4",
                title = "물 2리터 마시기",
                weeklyDays = 3,
                dailyCount = 2,
                achievementRate = 45,
                filter = CrewDetailPromiseFilter.FRIEND,
            ),
        )
    }
}

/** 공약 카드 아래 버튼의 종류. */
internal enum class CrewPromiseAction {
    /** 내 공약을 인증한다. */
    VERIFY,

    /** 친구 공약에 응원을 보낸다. */
    CHEER,

    /** 오늘 이미 응원한 친구 공약. 비활성 버튼으로 보여 준다. */
    CHEERED,
}

/** 모임 상세 공약 탭의 카드로 바꾼다. */
internal fun CrewPromise.toUiModel(
    filter: CrewDetailPromiseFilter,
): CrewPromiseUiModel = CrewPromiseUiModel(
    promiseId = promiseId,
    title = title,
    weeklyDays = weeklyTargetDays,
    dailyCount = dailyTargetCount,
    achievementRate = achievementRate ?: 0,
    filter = filter,
    isEnded = isEnded,
    isCheeredToday = cheeredToday,
)
