package com.proov.proov.presentation.crew.impl.model

import org.jetbrains.compose.resources.StringResource

/** 초대 바텀시트 안에 띄울 안내 문구. 모달 시트가 전역 토스트를 가려 시트가 직접 띄우며, 같은 문구도 다시 띄우도록 인스턴스로 구분한다. */
internal class CrewInviteSheetMessage(val message: StringResource)
