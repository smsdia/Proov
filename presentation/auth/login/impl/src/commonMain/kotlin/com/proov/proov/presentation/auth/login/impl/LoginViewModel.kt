package com.proov.proov.presentation.auth.login.impl

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.auth.login.impl.model.LoginProviderSupport
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class LoginViewModel(providerSupport: LoginProviderSupport) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(LoginUiState(providers = providerSupport.providers))
    internal val uiState: StateFlow<LoginUiState> = uiStateFlow.asStateFlow()
}
