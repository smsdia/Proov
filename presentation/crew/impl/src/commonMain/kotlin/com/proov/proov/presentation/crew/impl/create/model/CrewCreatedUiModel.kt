package com.proov.proov.presentation.crew.impl.create.model

import androidx.compose.runtime.Immutable

/**
 * 생성 완료 화면에 보여 줄 모임 정보.
 *
 * @property crewId 만든 모임의 id. 나의 첫 공약 만들기로 이 모임을 고른 채 넘어갈 때 쓴다
 * @property name 서버가 공백을 정리해 실제로 저장한 이름
 * @property imageUri 사용자가 고른 사진. 서버에 보내지 않고 이 화면에만 보여 준다
 */
@Immutable
internal data class CrewCreatedUiModel(
    val crewId: String,
    val name: String,
    val imageUri: String,
    val inviteCode: String,
)
