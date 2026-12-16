package com.proov.proov.presentation.crew.impl.promise.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.component.bottomsheet.ProovBottomSheet
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailMoreMenu
import com.proov.proov.presentation.crew.impl.promise.input.util.crewPromiseFrequencyText
import com.proov.proov.presentation.crew.impl.promise.input.util.crewPromiseReminderText
import com.proov.proov.presentation.crew.impl.promise.input.util.toMonthDayText
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_right_16
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_close
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_history_count
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_more_summary
import proov.core.designsystem.generated.resources.Res as DesignRes

/**
 * 공약 더보기 바텀시트. 헤더에는 [promiseName]과 [info]의 인증 주기, 종료일을 보여 주고 메뉴를 선택하면 [onClickMenu]를 호출한다.
 *
 * @param verificationCount 인증 기록 메뉴 옆에 보여 줄 인증 횟수.
 */
@Composable
internal fun CrewPromiseDetailInfoMoreBottomSheet(
    promiseName: String,
    info: CrewPromiseDetailInfoUiModel,
    verificationCount: Int,
    onClickMenu: (CrewPromiseDetailMoreMenu) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        CrewPromiseDetailInfoMoreContent(
            promiseName = promiseName,
            frequencyText = crewPromiseFrequencyText(info.frequency, info.weeklyDays, info.dailyCount),
            endDateText = info.period.end.toMonthDayText(),
            historyCount = verificationCount,
            reminderText = crewPromiseReminderText(info.reminderTime),
            onClickMenu = onClickMenu,
            onDismiss = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
    }
}

@Composable
private fun CrewPromiseDetailInfoMoreContent(
    promiseName: String,
    frequencyText: String,
    endDateText: String,
    historyCount: Int,
    reminderText: String,
    onClickMenu: (CrewPromiseDetailMoreMenu) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val historyText = stringResource(Res.string.crew_promise_detail_more_history_count, historyCount)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CrewPromiseDetailInfoMoreHeader(
            promiseName = promiseName,
            frequencyText = frequencyText,
            endDateText = endDateText,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Proov.colors.neutral.n0,
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = Proov.colors.neutral.n300,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 20.dp),
        ) {
            CrewPromiseDetailMoreMenu.entries.forEach { menu ->
                CrewPromiseDetailInfoMoreMenuItem(
                    menu = menu,
                    menuValue = when (menu) {
                        CrewPromiseDetailMoreMenu.HISTORY -> historyText
                        CrewPromiseDetailMoreMenu.REMINDER -> reminderText
                        CrewPromiseDetailMoreMenu.EDIT,
                        CrewPromiseDetailMoreMenu.DELETE,
                            -> null
                    },
                    onClickMenu = onClickMenu,
                )
            }
        }

        ProovButton(
            text = stringResource(Res.string.crew_promise_detail_more_close),
            onClick = onDismiss,
            size = ProovButtonSize.Large,
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}

@Composable
private fun CrewPromiseDetailInfoMoreHeader(
    promiseName: String,
    frequencyText: String,
    endDateText: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = promiseName,
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        Text(
            text = stringResource(Res.string.crew_promise_detail_more_summary, frequencyText, endDateText),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n500,
        )
    }
}

@Composable
private fun CrewPromiseDetailInfoMoreMenuItem(
    menu: CrewPromiseDetailMoreMenu,
    menuValue: String?,
    onClickMenu: (CrewPromiseDetailMoreMenu) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDeleteMenu = menu == CrewPromiseDetailMoreMenu.DELETE

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClickMenu(menu) }
            .then(
                if (!isDeleteMenu) {
                    Modifier.bottomBorder(color = Proov.colors.neutral.n200)
                } else {
                    Modifier
                },
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(menu.label),
            style = Proov.typography.label.l14,
            color = if (isDeleteMenu) Proov.colors.system.danger600 else Proov.colors.neutral.n900,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (menuValue != null) {
                Text(
                    text = menuValue,
                    style = Proov.typography.body.b14,
                    color = Proov.colors.neutral.n400,
                )
            }

            Icon(
                imageVector = vectorResource(DesignRes.drawable.ic_right_16),
                contentDescription = null,
                tint = Proov.colors.neutral.n500,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseDetailInfoMoreContentPreview() {
    ProovTheme {
        CrewPromiseDetailInfoMoreContent(
            promiseName = "매일 30분 독서",
            frequencyText = "주 3일",
            endDateText = "12월 6일(일)",
            historyCount = 12,
            reminderText = "오전 8:00",
            onClickMenu = {},
            onDismiss = {},
        )
    }
}
