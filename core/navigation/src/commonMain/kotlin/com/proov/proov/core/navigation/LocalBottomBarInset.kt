package com.proov.proov.core.navigation

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * 콘텐츠 위에 떠 있는 바텀 바가 가리는 하단 높이. 탭 화면은 스크롤 영역의 `contentPadding` 끝에 이 값을 더한다.
 * 바텀 바가 없는 화면에서는 0이다.
 */
val LocalBottomBarInset = compositionLocalOf { 0.dp }
