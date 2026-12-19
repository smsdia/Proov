package com.proov.proov.presentation.mypage.impl.setting.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_alarm_setting_topbar_title

@Composable
internal fun MyPageAlarmSettingTopbar(
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovTopbar(
        topBarTitle = stringResource(Res.string.mypage_alarm_setting_topbar_title),
        onClickBack = navigateUp,
        modifier = modifier
            .fillMaxWidth(),
    )
}

@Preview(showBackground = true)
@Composable
private fun MyPageAlarmSettingTopbarPreview() {
    ProovTheme {
        MyPageAlarmSettingTopbar(
            navigateUp = {},
        )
    }
}
