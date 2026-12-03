package com.proov.proov.presentation.home.impl.model.crew

import androidx.compose.runtime.Immutable

@Immutable
data class HomeCrewUiModel(
    val crewId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val isCompleted: Boolean = false,
)
