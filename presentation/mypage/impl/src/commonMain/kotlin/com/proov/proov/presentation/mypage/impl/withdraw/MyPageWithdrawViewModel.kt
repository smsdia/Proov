package com.proov.proov.presentation.mypage.impl.withdraw

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.mypage.impl.withdraw.model.MyPageWithdrawReason
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/** 탈퇴 화면의 사유와 안내 확인을 관리하고 탈퇴를 요청하는 ViewModel. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class MyPageWithdrawViewModel : ViewModel() {
    private val uiStateFlow = MutableStateFlow(MyPageWithdrawUiState())
    internal val uiState: StateFlow<MyPageWithdrawUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<MyPageWithdrawSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<MyPageWithdrawSideEffect> = sideEffectChannel.receiveAsFlow()

    /** 탈퇴 사유를 [reason]으로 정한다. 기타에서 다른 사유로 바꿔도 적어 둔 내용은 남긴다. */
    internal fun selectReason(
        reason: MyPageWithdrawReason,
    ) {
        uiStateFlow.update { it.copy(selectedReason = reason) }
    }

    /** 안내 확인 체크를 켜거나 끈다. */
    internal fun toggleNoticeCheck() {
        uiStateFlow.update { it.copy(isNoticeChecked = !it.isNoticeChecked) }
    }

    /** 탈퇴를 요청한다. 버튼이 꺼져 있을 조건이면 무시한다. */
    internal fun withdraw() {
        if (!uiStateFlow.value.isWithdrawEnabled) return
        // TODO: 서버 연동 시 사유와 기타 사유를 담아 탈퇴 API를 호출하고 저장된 토큰을 지운 뒤 실패를 처리
        sideEffectChannel.trySend(MyPageWithdrawSideEffect.Withdrawn)
    }
}
