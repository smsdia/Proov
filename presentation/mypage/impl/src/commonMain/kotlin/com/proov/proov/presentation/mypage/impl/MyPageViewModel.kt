package com.proov.proov.presentation.mypage.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.core.common.di.APP_VERSION
import com.proov.proov.domain.auth.repository.AuthRepository
import com.proov.proov.domain.user.repository.UserRepository
import com.proov.proov.presentation.mypage.impl.model.toMyPageErrorMessage
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Named
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 마이페이지 화면의 내 정보를 관리하는 ViewModel. [appVersion]은 설치된 앱 버전이다. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class MyPageViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    @Named(APP_VERSION) appVersion: String,
) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(MyPageUiState(appVersion = appVersion))
    internal val uiState: StateFlow<MyPageUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<MyPageSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<MyPageSideEffect> = sideEffectChannel.receiveAsFlow()

    private var loadJob: Job? = null

    /**
     * 내 정보와 연속 인증 일수를 함께 다시 불러온다. 각각 받은 값만 반영하고, 실패하면 받았던 값을 그대로 둔 채 한 번만 안내한다.
     * TODO: 내 정보 조회에 진행 중 모임 수(ongoingGroupCount, 서버 PR #106)가 추가되면 crewCount에 연결한다
     * TODO: 서버가 프로필 사진(profileImage, 서버 PR #48)을 내려주면 profileImageUrl에 연결한다
     * TODO: 공약별 알림을 세는 저장소가 생기면 reminderPromiseCount를 채운다
     */
    internal fun loadUser() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val profile = async { userRepository.getMyProfile() }
            val streak = async { userRepository.getVerificationStreak() }
            val profileResult = profile.await()
            val streakResult = streak.await()

            uiStateFlow.update { state ->
                val user = state.user
                state.copy(
                    user = user.copy(
                        nickname = profileResult.getOrNull()?.nickname ?: user.nickname,
                        streakDays = streakResult.getOrNull()?.currentDays ?: user.streakDays,
                        maxStreakDays = streakResult.getOrNull()?.longestDays ?: user.maxStreakDays,
                    ),
                )
            }
            val error = profileResult.exceptionOrNull() ?: streakResult.exceptionOrNull() ?: return@launch
            sideEffectChannel.send(MyPageSideEffect.ShowToast(error.toMyPageErrorMessage()))
        }
    }

    /** 서버 로그아웃 결과와 관계없이 기기의 토큰을 지우므로 항상 로그인 화면으로 이동한다. */
    internal fun logout() {
        if (uiStateFlow.value.isLoggingOut) return
        uiStateFlow.update { it.copy(isLoggingOut = true) }
        viewModelScope.launch {
            authRepository.logout()
            // 로그인 화면으로 백스택을 비우므로 로그아웃 중으로 둔 채 이동한다
            sideEffectChannel.send(MyPageSideEffect.LoggedOut)
        }
    }
}
