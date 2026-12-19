package com.proov.proov.presentation.mypage.impl.setting.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.component.toggle.ProovSwitch
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.mypage.impl.setting.model.MyPageAlarmSettingType
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private val IconBoxSize = 40.dp
private val IconBoxShape = RoundedCornerShape(12.dp)

/**
 * 알림 설정 카드. [MyPageAlarmSettingType] 선언 순서대로 한 줄씩 보여 주고, 스위치를 누르면 [onCheckedChange]를 호출한다.
 *
 * @param checkedTypes 켜져 있는 알림 종류.
 */
@Composable
internal fun MyPageAlarmSettingCard(
    checkedTypes: ImmutableSet<MyPageAlarmSettingType>,
    onCheckedChange: (MyPageAlarmSettingType, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 20.dp, vertical = 4.dp),
    ) {
        MyPageAlarmSettingType.entries.forEach { type ->
            MyPageAlarmSettingItem(
                type = type,
                checked = type in checkedTypes,
                onCheckedChange = { checked -> onCheckedChange(type, checked) },
                showDivider = type != MyPageAlarmSettingType.entries.last(),
            )
        }
    }
}

/**
 * 알림 설정 카드의 한 줄. 왼쪽에 [type] 아이콘, 가운데에 제목과 설명, 오른쪽에 스위치를 둔다.
 *
 * @param showDivider 아래에 구분선을 그릴지 여부. 마지막 줄에서만 끈다.
 */
@Composable
private fun MyPageAlarmSettingItem(
    type: MyPageAlarmSettingType,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (showDivider) Modifier.bottomBorder(color = Proov.colors.neutral.n200) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(IconBoxSize)
                .background(
                    color = Proov.colors.neutral.n150,
                    shape = IconBoxShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(type.icon),
                contentDescription = null,
                tint = Proov.colors.neutral.n700,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(type.title),
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = stringResource(type.description),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        Spacer(modifier = Modifier.width(3.dp))

        ProovSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Preview
@Composable
private fun MyPageAlarmSettingCardPreview() {
    var checkedTypes by remember {
        mutableStateOf(persistentSetOf(MyPageAlarmSettingType.VERIFICATION_DEADLINE, MyPageAlarmSettingType.CREW_NEWS))
    }

    ProovTheme {
        MyPageAlarmSettingCard(
            checkedTypes = checkedTypes,
            onCheckedChange = { type, checked ->
                checkedTypes = if (checked) checkedTypes.adding(type) else checkedTypes.removing(type)
            },
            modifier = Modifier
                .background(Proov.colors.neutral.n50)
                .padding(20.dp),
        )
    }
}
