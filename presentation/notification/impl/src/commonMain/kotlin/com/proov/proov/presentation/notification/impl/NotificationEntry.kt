package com.proov.proov.presentation.notification.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.proov.proov.core.navigation.Navigator
import com.proov.proov.presentation.notification.api.Notification

fun EntryProviderScope<NavKey>.notificationEntry(
    navigator: Navigator,
) {
    entry<Notification> {
        NotificationRoute(
            onBack = navigator::goBack,
        )
    }
}
