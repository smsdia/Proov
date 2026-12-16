@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.crew.impl.promise.detail.edit

import androidx.compose.runtime.Stable
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseInputUiModel

/**
 * 공약 수정 화면이 그리는 값.
 *
 * @property input 수정 중인 공약 입력값. 생성 화면과 같은 입력 컴포넌트가 그린다.
 * @property remainingCount 이 공약을 더 고칠 수 있는 횟수.
 */
@Stable
internal data class CrewPromiseEditUiState(
    val input: CrewPromiseInputUiModel = CrewPromiseInputUiModel(),
    val remainingCount: Int = 0,
)
