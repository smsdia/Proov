package com.proov.proov.presentation.mypage.impl.component

import androidx.compose.foundation.background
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
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.mypage.impl.model.MyPageMenu
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_right_16
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_menu_notification_count
import proov.core.designsystem.generated.resources.Res as DesignRes

/**
 * 마이페이지 메뉴 카드. [MyPageMenu] 선언 순서대로 한 줄씩 보여 주고, 메뉴를 누르면 [onClickMenu]를 호출한다.
 *
 * @param reminderPromiseCount 알림을 켠 공약 수. 알림 설정 메뉴 옆에 보여 준다.
 */
@Composable
internal fun MyPageMenuCard(
    reminderPromiseCount: Int,
    onClickMenu: (MyPageMenu) -> Unit,
    modifier: Modifier = Modifier,
) {
    val notificationText = stringResource(Res.string.mypage_menu_notification_count, reminderPromiseCount)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 20.dp, vertical = 4.dp),
    ) {
        MyPageMenu.entries.forEach { menu ->
            MyPageMenuItem(
                menu = menu,
                menuValue = when (menu) {
                    MyPageMenu.NOTIFICATION -> notificationText
                    MyPageMenu.INQUIRY,
                    MyPageMenu.LOGOUT,
                    MyPageMenu.WITHDRAW,
                    -> null
                },
                onClick = { onClickMenu(menu) },
                showDivider = menu != MyPageMenu.entries.last(),
            )
        }
    }
}

/**
 * 메뉴 카드의 한 줄. 왼쪽에 [menu] 이름, 오른쪽에 [menuValue]와 화살표를 둔다.
 *
 * @param menuValue 화살표 앞에 보여 줄 값. 없으면 `null`.
 * @param showDivider 아래에 구분선을 그릴지 여부. 마지막 줄에서만 끈다.
 */
@Composable
private fun MyPageMenuItem(
    menu: MyPageMenu,
    menuValue: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(if (showDivider) Modifier.bottomBorder(color = Proov.colors.neutral.n200) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(menu.label),
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n900,
            modifier = Modifier
                .weight(1f),
        )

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
            tint = Proov.colors.neutral.n700,
        )
    }
}

@Preview
@Composable
private fun MyPageMenuCardPreview() {
    ProovTheme {
        MyPageMenuCard(
            reminderPromiseCount = 3,
            onClickMenu = {},
            modifier = Modifier
                .background(Proov.colors.neutral.n50)
                .padding(20.dp),
        )
    }
}
