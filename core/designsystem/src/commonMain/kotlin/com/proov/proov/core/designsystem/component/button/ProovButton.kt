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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme

private val SmallShape = RoundedCornerShape(8.dp)
private val LargeShape = RoundedCornerShape(12.dp)

/** [ProovButton]의 시각 위계. 색상 의미는 [ProovButtonTone], 사용 가능 여부는 `enabled`가 따로 정한다. */
enum class ProovButtonAppearance {
    /** 면을 채운 가장 강한 버튼. 화면의 주요 행동에 쓴다. */
    Filled,

    /** 테두리가 있는 보조 버튼. */
    Outlined,

    /** 연한 회색 면에 올린 버튼. enable=false용 취소처럼 한 발 물러난 행동에 쓴다. */
    Tonal,

    /** 어두운 면 위에 얹는, 테두리 없는 흰 배경 버튼. 스낵바처럼 어두운 배경 안에서 쓴다. */
    Inverted,

    /** 어두운 면 위에 얹는, 흰 테두리와 흰 글자의 투명 배경 버튼. 어두운 배경에서 [Inverted] 아래의 보조 행동에 쓴다. */
    InvertedOutlined,
}

/** [ProovButton]의 색상 의미. 위험하거나 되돌릴 수 없는 행동에는 [Danger]를 쓴다. */
enum class ProovButtonTone {
    Default,
    Danger,
}

/** [ProovButton]의 크기. 크기는 고정 값이 아니라 글자와 여백으로 정해진다. */
enum class ProovButtonSize {
    /** 보조 영역에 쓰는 작은 버튼. */
    Small,

    /** 화면의 주요 행동에 쓰는 큰 버튼. */
    Large,
}

private data class ProovButtonColors(val container: Color, val content: Color, val border: Color? = null)

@Composable
private fun proovButtonColors(
    appearance: ProovButtonAppearance,
    tone: ProovButtonTone,
    enabled: Boolean,
): ProovButtonColors {
    val neutral = Proov.colors.neutral
    val system = Proov.colors.system
    if (!enabled) return ProovButtonColors(container = neutral.n300, content = neutral.n500)

    val isDanger = tone == ProovButtonTone.Danger
    return when (appearance) {
        ProovButtonAppearance.Filled ->
            ProovButtonColors(if (isDanger) system.danger600 else neutral.n900, neutral.n0)
        ProovButtonAppearance.Outlined ->
            if (isDanger) {
                ProovButtonColors(system.danger50, system.danger600, system.danger200)
            } else {
                ProovButtonColors(neutral.n0, neutral.n900, neutral.n300)
            }
        ProovButtonAppearance.Tonal ->
            if (isDanger) {
                ProovButtonColors(system.danger50, system.danger600)
            } else {
                ProovButtonColors(neutral.n150, neutral.n900)
            }
        ProovButtonAppearance.Inverted ->
            ProovButtonColors(neutral.n0, if (isDanger) system.danger600 else neutral.n900)
        ProovButtonAppearance.InvertedOutlined -> {
            val content = if (isDanger) system.danger600 else neutral.n0
            ProovButtonColors(Color.Transparent, content, content)
        }
    }
}

/**
 * 한 줄 텍스트 버튼. 크기는 [text]와 여백으로 정해져 글자 크기 설정에 따라 함께 커진다.
 *
 * @param text 버튼에 표시할 문자열
 * @param onClick 버튼을 눌렀을 때의 동작. [enabled]가 false이면 호출되지 않는다.
 * @param appearance 시각 위계
 * @param tone 색상 의미
 * @param size 버튼 크기
 * @param enabled false이면 [appearance]와 [tone]에 상관없이 회색 비활성 모양이 되고 눌러도 반응하지 않는다.
 */
@Composable
fun ProovButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    appearance: ProovButtonAppearance = ProovButtonAppearance.Filled,
    tone: ProovButtonTone = ProovButtonTone.Default,
    size: ProovButtonSize = ProovButtonSize.Small,
    enabled: Boolean = true,
) {
    val isLarge = size == ProovButtonSize.Large
    val shape = if (isLarge) LargeShape else SmallShape
    val colors = proovButtonColors(appearance, tone, enabled)

    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.container)
            .then(
                if (colors.border != null) Modifier.border(BorderStroke(1.dp, colors.border), shape) else Modifier,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(
                horizontal = if (isLarge) 28.dp else 15.dp,
                vertical = if (isLarge) 17.dp else 8.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = if (isLarge) Proov.typography.label.l16 else Proov.typography.label.l14,
            color = colors.content,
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
                size = ProovButtonSize.Large,
                enabled = false,
            )
            ProovButton(
                text = "내보내기",
                onClick = {},
                appearance = ProovButtonAppearance.Outlined,
                tone = ProovButtonTone.Danger,
            )
        }
    }
}
