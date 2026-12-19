package com.proov.proov.presentation.auth.signup.impl

import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class SignupViewModel : ViewModel() {
    private val uiStateFlow = MutableStateFlow(SignupUiState())
    internal val uiState: StateFlow<SignupUiState> = uiStateFlow.asStateFlow()

    internal fun changeImage(
        imageUrl: String,
    ) {
        uiStateFlow.update { it.copy(imageUrl = imageUrl) }
    }

    /** 고른 사진을 지워 기본 마스코트로 되돌린다. */
    internal fun clearImage() {
        uiStateFlow.update { it.copy(imageUrl = "") }
    }
}
