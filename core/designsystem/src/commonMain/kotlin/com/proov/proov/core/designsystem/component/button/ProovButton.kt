package com.proov.proov.core.designsystem.component.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

private val SmallShape = RoundedCornerShape(8.dp)
private val LargeShape = RoundedCornerShape(12.dp)

/** [ProovButton]의 모양. */
enum class ProovButtonAppearance {
    /** 어두운 배경에 흰 글자의 기본 버튼. */
    Filled,

    /** 흰 배경에 테두리가 있는 보조 버튼. */
    Outlined,

    /** 어두운 면 위에 얹는, 테두리 없는 흰 배경 버튼. 스낵바처럼 어두운 배경 안에서 쓴다. */
    Inverted,

    /** 회색 배경에 진한 회색 글자의 비활성 버튼. 눌러도 [ProovButton]의 `onClick`이 호출되지 않는다. */
    Disabled,
}

/** [ProovButton]의 크기. 크기는 고정 값이 아니라 글자와 여백으로 정해진다. */
enum class ProovButtonSize {
    /** 보조 영역에 쓰는 작은 버튼. */
    Small,

    /** 화면의 주요 행동에 쓰는 큰 버튼. */
    Large,
}

/**
 * 한 줄 텍스트 버튼. 크기는 [text]와 여백으로 정해져 글자 크기 설정에 따라 함께 커진다.
 *
 * @param text 버튼에 표시할 문자열
 * @param onClick 버튼을 눌렀을 때의 동작
 * @param appearance 버튼 모양
 * @param size 버튼 크기
 */
@Composable
fun ProovButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    appearance: ProovButtonAppearance = ProovButtonAppearance.Filled,
    size: ProovButtonSize = ProovButtonSize.Small,
) {
    val isLarge = size == ProovButtonSize.Large
    val shape = if (isLarge) LargeShape else SmallShape

    Box(
        modifier = modifier
            .clip(shape)
            .then(
                when (appearance) {
                    ProovButtonAppearance.Filled -> Modifier.background(Proov.colors.neutral.n900)
                    ProovButtonAppearance.Outlined ->
                        Modifier
                            .background(Proov.colors.neutral.n0)
                            .border(BorderStroke(1.dp, Proov.colors.neutral.n300), shape)
                    ProovButtonAppearance.Inverted -> Modifier.background(Proov.colors.neutral.n0)
                    ProovButtonAppearance.Disabled -> Modifier.background(Proov.colors.neutral.n300)
                },
            )
            .clickable(enabled = appearance != ProovButtonAppearance.Disabled, onClick = onClick)
            .padding(
                horizontal = if (isLarge) 28.dp else 15.dp,
                vertical = if (isLarge) 17.dp else 8.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = if (isLarge) Proov.typography.label.l16 else Proov.typography.label.l14,
            color = when (appearance) {
                ProovButtonAppearance.Filled -> Proov.colors.neutral.n0
                ProovButtonAppearance.Disabled -> Proov.colors.neutral.n500
                else -> Proov.colors.neutral.n900
            },
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProovButtonPreview() {
    ProovTheme {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            ProovButton(text = "모임 만들기", onClick = {})
            ProovButton(
                text = "초대 코드 입력",
                onClick = {},
                appearance = ProovButtonAppearance.Outlined,
            )
            ProovButton(
                text = "다음으로",
                onClick = {},
                appearance = ProovButtonAppearance.Disabled,
                size = ProovButtonSize.Large,
            )
        }
    }
}
