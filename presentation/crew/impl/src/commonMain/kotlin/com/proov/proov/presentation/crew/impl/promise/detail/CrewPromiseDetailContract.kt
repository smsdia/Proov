@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.crew.impl.promise.detail

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailVerificationUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap

/**
 * @property achievementRate 공약 달성률(0~100).
 * @property isMine 내 공약인지 여부. 내 공약일 때만 상단 더보기 아이콘을 보여 준다.
 * @property cheers 응원 종류별 받은 횟수.
 */
@Immutable
internal data class CrewPromiseDetailUiState(
    val crewName: String,
    val promiseName: String,
    val achievementRate: Int,
    val verifiedCount: Int,
    val streakDays: Int,
    val goalCount: Int,
    val isMine: Boolean,
    val info: CrewPromiseDetailInfoUiModel,
    val verifications: ImmutableList<CrewPromiseDetailVerificationUiModel>,
    val cheers: ImmutableMap<CrewCheerType, Int>,
) {
    /** 받은 응원의 전체 횟수. 받은 응원 탭의 개수 표시에 쓴다. */
    val cheerTotalCount: Int
        get() = cheers.values.sum()
}
