package com.proov.proov.presentation.crew.impl.promise.create.model

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.model.CrewUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/** 공약을 걸 모임으로 고를 수 있는 모임 한 건. [memberCount]는 현재 참여 인원이다. */
@Immutable
internal data class CrewPromiseSelectCrewUiModel(
    val crewId: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val memberCount: Int = 0,
) {
    companion object {
        /** 미리보기에 쓰는 진행 중 모임 목록. */
        fun fakes(): ImmutableList<CrewPromiseSelectCrewUiModel> = CrewUiModel.fakes()
            .filterNot { it.isCompleted }
            .map { CrewPromiseSelectCrewUiModel(crewId = it.crewId, name = it.name, memberCount = it.memberCount) }
            .toImmutableList()
    }
}
