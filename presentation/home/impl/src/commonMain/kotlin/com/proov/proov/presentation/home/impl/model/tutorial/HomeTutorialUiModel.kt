package com.proov.proov.presentation.home.impl.model.tutorial

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/** 튜토리얼 단계의 진행 상태. */
internal enum class HomeTutorialStatus { DONE, CURRENT, LOCKED }

@Immutable
internal data class HomeTutorialUiModel(val step: HomeTutorialStep, val status: HomeTutorialStatus) {
    companion object {
        /** [currentStep]보다 앞 단계는 완료, 같으면 진행 중, 뒤는 잠김이다. null이면 튜토리얼이 끝난 것이므로 빈 목록이다. */
        fun listFrom(
            currentStep: HomeTutorialStep?,
        ): ImmutableList<HomeTutorialUiModel> {
            if (currentStep == null) return persistentListOf()

            return HomeTutorialStep.entries.map { step ->
                HomeTutorialUiModel(
                    step = step,
                    status = when {
                        step < currentStep -> HomeTutorialStatus.DONE
                        step == currentStep -> HomeTutorialStatus.CURRENT
                        else -> HomeTutorialStatus.LOCKED
                    },
                )
            }.toImmutableList()
        }
    }
}
