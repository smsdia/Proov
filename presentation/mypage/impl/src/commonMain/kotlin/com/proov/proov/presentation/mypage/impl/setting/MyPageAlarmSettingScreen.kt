package com.proov.proov.presentation.mypage.impl.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.mypage.impl.setting.component.MyPageAlarmSettingCard
import com.proov.proov.presentation.mypage.impl.setting.component.MyPageAlarmSettingTopbar
import com.proov.proov.presentation.mypage.impl.setting.model.MyPageAlarmSettingType
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.collections.immutable.persistentSetOf
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_alarm_setting_promise_notice

@Composable
internal fun MyPageAlarmSettingRoute(
    navigateUp: () -> Unit,
    viewModel: MyPageAlarmSettingViewModel = metroViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MyPageAlarmSettingScreen(
        uiState = uiState,
        onClickBack = navigateUp,
        onCheckedChange = viewModel::changeChecked,
    )
}

@Composable
private fun MyPageAlarmSettingScreen(
    uiState: MyPageAlarmSettingUiState,
    onClickBack: () -> Unit,
    onCheckedChange: (MyPageAlarmSettingType, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Proov.colors.neutral.n70)
            .navigationBarsPadding(),
    ) {
        MyPageAlarmSettingTopbar(
            navigateUp = onClickBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            MyPageAlarmSettingCard(
                checkedTypes = uiState.checkedTypes,
                onCheckedChange = onCheckedChange,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(Res.string.mypage_alarm_setting_promise_notice),
                style = Proov.typography.caption.c12,
                color = Proov.colors.neutral.n400,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageAlarmSettingScreenPreview() {
    ProovTheme {
        MyPageAlarmSettingScreen(
            uiState = MyPageAlarmSettingUiState(
                checkedTypes = persistentSetOf(
                    MyPageAlarmSettingType.VERIFICATION_DEADLINE,
                    MyPageAlarmSettingType.CREW_NEWS,
                ),
            ),
            onClickBack = {},
            onCheckedChange = { _, _ -> },
        )
    }
}
