package com.proov.proov.presentation.crew.impl.promise.detail.model

import androidx.compose.runtime.Immutable
import com.proov.proov.domain.promise.cheer.model.ReceivedCheer
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.toCrewCheerType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/** 받은 응원 탭의 한 줄. [count]는 [type] 응원을 받은 횟수다. */
@Immutable
internal data class CrewReceivedCheerUiModel(val type: CrewCheerType, val count: Int) {
    companion object {
        /** 미리보기에 쓰는 받은 응원. */
        fun fakes(): ImmutableList<CrewReceivedCheerUiModel> = persistentListOf(
            CrewReceivedCheerUiModel(type = CrewCheerType.FIGHTING, count = 12),
            CrewReceivedCheerUiModel(type = CrewCheerType.GREAT, count = 3),
        )
    }
}

/** 서버가 정한 순서(최근에 받은 종류가 앞)를 그대로 지킨다. */
internal fun List<ReceivedCheer>.toUiModels(): ImmutableList<CrewReceivedCheerUiModel> =
    map { CrewReceivedCheerUiModel(type = it.type.toCrewCheerType(), count = it.count) }.toImmutableList()
