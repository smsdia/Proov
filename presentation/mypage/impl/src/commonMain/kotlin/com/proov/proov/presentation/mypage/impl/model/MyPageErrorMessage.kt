package com.proov.proov.presentation.mypage.impl.model

import com.proov.proov.core.model.exception.ProovException
import org.jetbrains.compose.resources.StringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_error_failed
import proov.presentation.mypage.impl.generated.resources.mypage_error_network

/** 마이페이지 화면이 따로 반응하지 않는 실패의 안내 문구. 오프라인이면 네트워크 문구, 그 외에는 [fallback]이다. */
internal fun Throwable.toMyPageErrorMessage(
    fallback: StringResource = Res.string.mypage_error_failed,
): StringResource = if (this is ProovException.NetworkUnavailable) Res.string.mypage_error_network else fallback
