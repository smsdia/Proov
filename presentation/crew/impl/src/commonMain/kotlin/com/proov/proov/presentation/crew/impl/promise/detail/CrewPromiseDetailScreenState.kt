package com.proov.proov.presentation.crew.impl.promise.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailTab

/**
 * 공약 상세 화면에서 ViewModel 없이 화면 안에서만 쓰는 UI 상태.
 * 선택한 탭, 더보기 시트의 표시 여부, 삭제 확인 체크를 가지며, 값은 선택하거나 여닫는 함수로만 바꾼다.
 * 삭제 시트는 삭제 미리보기를 받아 온 뒤 ViewModel 상태로 연다.
 * [rememberCrewPromiseDetailScreenState]로 만든다.
 */
@Stable
internal class CrewPromiseDetailScreenState {
    var selectedTab by mutableStateOf(CrewPromiseDetailTab.INFO)
        private set
    var isMoreSheetVisible by mutableStateOf(false)
        private set

    /** 삭제 바텀시트에서 삭제 내용을 확인했는지 여부. 시트를 열 때마다 해제한다. */
    var isDeleteChecked by mutableStateOf(false)
        private set

    fun selectTab(
        tab: CrewPromiseDetailTab,
    ) {
        selectedTab = tab
    }

    fun openMoreSheet() {
        isMoreSheetVisible = true
    }

    fun closeMoreSheet() {
        isMoreSheetVisible = false
    }

    fun resetDeleteCheck() {
        isDeleteChecked = false
    }

    fun toggleDeleteCheck() {
        isDeleteChecked = !isDeleteChecked
    }
}

@Composable
internal fun rememberCrewPromiseDetailScreenState(): CrewPromiseDetailScreenState =
    remember { CrewPromiseDetailScreenState() }
