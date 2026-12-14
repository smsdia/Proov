package com.proov.proov.presentation.crew.impl.promise.create.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * STEP1(모임 선택) 본문이 그리는 값.
 *
 * @property crews 고를 수 있는 모임. 최근 생성하거나 참가한 순으로 담는다.
 * @property selectedCrewId 선택한 모임의 id. 하나만 고를 수 있고, 아무것도 고르지 않았으면 `null`이다.
 */
@Immutable
internal data class CrewPromiseSelectUiModel(
    val crews: ImmutableList<CrewPromiseSelectCrewUiModel> = persistentListOf(),
    val selectedCrewId: String? = null,
) {
    val isNextEnabled: Boolean
        get() = selectedCrewId != null
}
