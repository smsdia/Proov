package com.proov.proov.presentation.crew.impl.create.model

import androidx.compose.runtime.Immutable

/** 생성 완료 화면에 보여 줄 모임 정보. */
@Immutable
internal data class CrewCreatedUiModel(val name: String, val imageUri: String, val inviteCode: String) {
    companion object {
        /**
         * 임시 값. 서버가 초대 코드를 발급하기 전까지 고정 코드를 사용한다.
         */
        // TODO: 서버 연동 시 생성 응답의 초대 코드로 교체하고 제거
        fun fake(
            name: String,
            imageUri: String,
        ) = CrewCreatedUiModel(name = name, imageUri = imageUri, inviteCode = "ABCD1234")
    }
}
