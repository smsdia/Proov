@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.auth.login.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.auth.login.impl.model.SocialLoginProvider
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class LoginUiState(val providers: ImmutableList<SocialLoginProvider> = persistentListOf())
