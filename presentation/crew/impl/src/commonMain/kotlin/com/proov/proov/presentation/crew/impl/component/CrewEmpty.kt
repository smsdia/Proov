package com.proov.proov.presentation.crew.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.ic_empty

private val IconSize = 44.dp
private val IconShape = RoundedCornerShape(12.dp)

/**
 * 모임 화면들이 함께 쓰는 빈 상태. 가운데 정렬이라 높이가 정해진 곳에 놓으면 세로 가운데에 보인다.
 *
 * @param description 제목 아래 설명. `null`이면 그리지 않는다.
 * @param actionText 하단 버튼 문구. [onClickAction]과 함께 주어야 버튼을 그리고, 하나라도 `null`이면 그리지 않는다.
 */
@Composable
internal fun CrewEmpty(
    title: String,
    modifier: Modifier = Modifier,
    icon: DrawableResource = Res.drawable.ic_empty,
    description: String? = null,
    actionText: String? = null,
    onClickAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(IconSize)
                .background(Proov.colors.neutral.n200, IconShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(icon),
                contentDescription = null,
                tint = Color.Unspecified,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = title,
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
        )

        if (description != null) {
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400,
            )
        }

        if (actionText != null && onClickAction != null) {
            Spacer(modifier = Modifier.height(20.dp))

            ProovButton(
                text = actionText,
                onClick = onClickAction,
                size = ProovButtonSize.Large,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewEmptyPreview() {
    ProovTheme {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            CrewEmpty(title = "인증 내역이 없어요")
            CrewEmpty(
                title = "아직 공약이 없어요",
                description = "첫 공약을 만들어 보세요",
                actionText = "공약 만들기",
                onClickAction = {},
            )
        }
    }
}
