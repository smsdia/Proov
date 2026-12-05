package com.proov.proov.presentation.notification.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.notification.impl.component.NotificationListItem
import com.proov.proov.presentation.notification.impl.component.NotificationTopbar
import com.proov.proov.presentation.notification.impl.model.NotificationUiModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import proov.presentation.notification.impl.generated.resources.Res
import proov.presentation.notification.impl.generated.resources.notification_retention_notice
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
internal fun NotificationRoute(
    onBack: () -> Unit,
    viewModel: NotificationViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // 화면에 들어온 시각을 기준으로 상대 시간을 표시한다
    val now = remember { Clock.System.now() }

    NotificationScreen(
        uiState = uiState,
        now = now,
        onClickBack = onBack,
        onClickReadAll = viewModel::readAll,
        onClickNotification = viewModel::readNotification,
    )
}

@Composable
private fun NotificationScreen(
    uiState: NotificationUiState,
    now: Instant,
    onClickBack: () -> Unit,
    onClickReadAll: () -> Unit,
    onClickNotification: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Proov.colors.neutral.n70),
    ) {
        NotificationTopbar(
            onClickBack = onClickBack,
            onClickAllRead = onClickReadAll,
        )

        // 알림이 적으면 남는 공간을 비우고, 많으면 리스트가 스크롤된다
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(
                items = uiState.notifications,
                key = { it.id },
            ) { notification ->
                NotificationListItem(
                    notification = notification,
                    now = now,
                    onClick = { onClickNotification(notification.id) },
                )
            }
        }

        Text(
            text = stringResource(Res.string.notification_retention_notice),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
        )
    }
}

@Composable
@Preview
private fun NotificationScreenPreview() {
    val now = Clock.System.now()

    ProovTheme {
        NotificationScreen(
            uiState = NotificationUiState(
                notifications = NotificationUiModel.fakes(now),
            ),
            now = now,
            onClickBack = {},
            onClickReadAll = {},
            onClickNotification = {},
        )
    }
}
