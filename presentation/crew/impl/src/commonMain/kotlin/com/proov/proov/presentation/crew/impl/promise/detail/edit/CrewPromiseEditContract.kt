@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.crew.impl.promise.detail.edit

import androidx.compose.runtime.Stable
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseInputUiModel
import org.jetbrains.compose.resources.StringResource

/**
 * 공약 수정 화면이 그리는 값.
 *
 * @property input 수정 중인 공약 입력값. 생성 화면과 같은 입력 컴포넌트가 그린다. 기간은 처음 저장된 시작일부터 계산한다.
 * @property remainingCount 이 공약을 더 고칠 수 있는 횟수.
 * @property isLoaded 저장된 공약을 받아 [input]을 채웠는지 여부. 받기 전에는 로딩 표시만 보여 준다.
 * @property isSaving 수정 요청 중인지 여부. 요청 중에는 수정 버튼을 끈다.
 */
@Stable
internal data class CrewPromiseEditUiState(
    val input: CrewPromiseInputUiModel = CrewPromiseInputUiModel(),
    val remainingCount: Int = 0,
    val isLoaded: Boolean = false,
    val isSaving: Boolean = false,
) {
    /** 입력이 규칙을 지키고 수정 횟수가 남았을 때만 수정 버튼을 켠다. */
    val isSaveEnabled: Boolean
        get() = isLoaded && !isSaving && remainingCount > 0 && input.isStartEnabled
}

/** 공약 수정 화면에 한 번만 전달하는 이벤트. */
internal sealed interface CrewPromiseEditSideEffect {
    data class ShowToast(val message: StringResource) : CrewPromiseEditSideEffect

    /** 저장을 마쳐 화면을 닫는다. */
    data object Close : CrewPromiseEditSideEffect

    /** [message]를 토스트로 띄우고 화면을 닫는다. 공약이 사라졌거나 불러오지 못했을 때 보낸다. */
    data class CloseWithToast(val message: StringResource) : CrewPromiseEditSideEffect

    /** 더 이상 모임 참여자가 아니어서 안내 스낵바를 띄우고 화면을 닫는다. */
    data object CloseAsNotMember : CrewPromiseEditSideEffect
}
