@file:Suppress("ktlint:standard:filename")

package com.proov.proov.presentation.notification.impl

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.notification.impl.model.NotificationUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class NotificationUiState(val notifications: ImmutableList<NotificationUiModel> = persistentListOf())
