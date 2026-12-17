package com.proov.proov.presentation.crew.impl.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect

/**
 * 모임 상세 화면에서 ViewModel 없이 화면 안에서만 쓰는 UI 상태.
 * 시트, 다이얼로그, 메뉴의 표시 여부를 가지며, 값은 여닫는 함수로만 바꾼다.
 * [rememberCrewDetailScreenState]로 만든다.
 */
@Stable
internal class CrewDetailScreenState {
    var isInviteSheetVisible by mutableStateOf(false)
        private set
    var isEndDialogVisible by mutableStateOf(false)
        private set
    var isLeaveSheetVisible by mutableStateOf(false)
        private set

    /** 나가기 바텀시트에서 기록이 사라지는 것을 확인했는지 여부. 시트를 열고 닫을 때마다 해제한다. */
    var isLeaveChecked by mutableStateOf(false)
        private set
    var isShareMenuVisible by mutableStateOf(false)
        private set

    /** 더보기 아이콘의 화면상 위치. 더보기 메뉴를 이 아래에 붙일 때 쓴다. */
    var moreIconBounds by mutableStateOf<Rect?>(null)
        private set

    fun openInviteSheet() {
        isInviteSheetVisible = true
    }

    fun closeInviteSheet() {
        isInviteSheetVisible = false
    }

    fun openEndDialog() {
        isEndDialogVisible = true
    }

    fun closeEndDialog() {
        isEndDialogVisible = false
    }

    fun openLeaveSheet() {
        isLeaveSheetVisible = true
        isLeaveChecked = false
    }

    fun closeLeaveSheet() {
        isLeaveSheetVisible = false
        isLeaveChecked = false
    }

    fun toggleLeaveCheck() {
        isLeaveChecked = !isLeaveChecked
    }

    fun openShareMenu() {
        isShareMenuVisible = true
    }

    fun closeShareMenu() {
        isShareMenuVisible = false
    }

    fun updateMoreIconBounds(
        bounds: Rect,
    ) {
        moreIconBounds = bounds
    }
}

@Composable
internal fun rememberCrewDetailScreenState(): CrewDetailScreenState = remember { CrewDetailScreenState() }
