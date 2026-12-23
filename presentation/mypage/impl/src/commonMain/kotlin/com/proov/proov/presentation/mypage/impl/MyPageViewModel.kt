package com.proov.proov.presentation.mypage.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.auth.repository.AuthRepository
import com.proov.proov.presentation.mypage.impl.model.MyPageUserUiModel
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
import kotlinx.coroutines.launch

/** 마이페이지 화면의 내 정보를 관리하는 ViewModel. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class MyPageViewModel(private val authRepository: AuthRepository) : ViewModel() {
    // TODO: 서버 연동 시 내 정보를 조회해 초기값을 만들고, 앱 버전은 플랫폼 빌드 정보에서 읽는다
    private val uiStateFlow = MutableStateFlow(
        MyPageUiState(user = MyPageUserUiModel.fake(), appVersion = "1.0.0"),
    )
    internal val uiState: StateFlow<MyPageUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<MyPageSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<MyPageSideEffect> = sideEffectChannel.receiveAsFlow()

    /** 서버 로그아웃 결과와 관계없이 기기의 토큰을 지우므로 항상 로그인 화면으로 이동한다. */
    internal fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            sideEffectChannel.send(MyPageSideEffect.LoggedOut)
        }
    }
}
