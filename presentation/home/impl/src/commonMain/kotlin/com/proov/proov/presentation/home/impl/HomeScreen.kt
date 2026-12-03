package com.proov.proov.presentation.home.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.home.impl.component.HomeTopbar
import com.proov.proov.presentation.home.impl.component.HomeUserPromiseInfoCard
import com.proov.proov.presentation.home.impl.model.promiseinfo.HomeUserPromiseInfoUiModel
import com.proov.proov.presentation.home.impl.model.promiseinfo.PromiseType

@Composable
internal fun HomeRoute() {
    HomeScreen()
}

@Composable
private fun HomeScreen(

) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeTopbar(
            isNotificationActive = true,
            onClickNotification = {}
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 높이는 두 카드 중 큰 쪽에 맞춰 같아진다
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PromiseType.entries.forEach { type ->
                HomeUserPromiseInfoCard(
                    promiseType = type,
                    userPromiseInfoUiModel = HomeUserPromiseInfoUiModel(),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
@Preview
private fun HomeScreenPreview() {
    ProovTheme {
        HomeScreen()
    }
}
