package com.proov.proov.presentation.splash.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.auth.repository.AuthRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 스플래시가 끝난 뒤 갈 곳. */
internal enum class SplashDestination { HOME, LOGIN }

/** 스플래시 애니메이션과 함께 자동 로그인 가능 여부를 확인한다. 서버를 부르지 않으므로 오프라인에서도 바로 끝난다. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SplashViewModel(authRepository: AuthRepository) : ViewModel() {
    private val destinationFlow = MutableStateFlow<SplashDestination?>(null)

    /** 확인이 끝나기 전에는 `null`. */
    internal val destination: StateFlow<SplashDestination?> = destinationFlow.asStateFlow()

    init {
        viewModelScope.launch {
            destinationFlow.value =
                if (authRepository.hasValidSession()) SplashDestination.HOME else SplashDestination.LOGIN
        }
    }
}
