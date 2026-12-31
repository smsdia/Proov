package com.proov.proov.core.designsystem.component.text

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import kotlinx.collections.immutable.persistentMapOf

private const val BADGE_ID = "titleBadge"
private val BadgeHorizontalPadding = 3.dp
private val BadgeBackgroundHeight = 32.dp
private val BadgeTrailingGap = 4.dp

/**
 * 문장 중간에 배지가 들어가는 제목. 배지는 글자처럼 흐르며, 한 줄보다 길어지면 다음 줄로 내려가 말줄임 처리된다.
 *
 * @param title 배지 앞에 표시할 문자열. 줄바꿈은 `
`으로 지정하며, 배지와 이어지도록 끝에 공백을 포함한다.
 * @param badgeText 배지에 표시할 문자열
 * @param suffix 배지 뒤에 이어 붙일 문자열
 * @param color 배지를 뺀 글자색. 어두운 배경에서는 밝은 색을 넘긴다
 * @param textAlign 줄 안의 정렬. 기본은 왼쪽 정렬이다
 */
@Composable
fun ProovTitleText(
    title: String,
    badgeText: String,
    modifier: Modifier = Modifier,
    suffix: String = "",
    color: Color = Proov.colors.neutral.n900,
    textAlign: TextAlign = TextAlign.Unspecified,
) {
    val textStyle = Proov.typography.point.p28

    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val slotWidthSp = remember(badgeText, textStyle, density, constraints.maxWidth) {
            with(density) {
                val textWidthPx = textMeasurer.measure(
                    text = badgeText,
                    style = textStyle,
                    maxLines = 1,
                    softWrap = false,
                ).size.width
                val wantedPx = textWidthPx + (BadgeHorizontalPadding * 2 + BadgeTrailingGap).toPx()
                minOf(wantedPx, constraints.maxWidth.toFloat()).toSp()
            }
        }

        val annotatedText = remember(title, badgeText, suffix) {
            buildAnnotatedString {
                append(title)
                appendInlineContent(id = BADGE_ID, alternateText = badgeText)
                append(suffix)
            }
        }

        val inlineContent = remember(badgeText, slotWidthSp, textStyle) {
            persistentMapOf(
                BADGE_ID to InlineTextContent(
                    placeholder = Placeholder(
                        width = slotWidthSp,
                        height = textStyle.lineHeight,
                        placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
                    ),
                    children = {
                        ProovBadge(
                            badgeText = badgeText,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(end = BadgeTrailingGap),
                            textStyle = textStyle,
                            containerHeight = BadgeBackgroundHeight,
                        )
                    },
                ),
            )
        }

        ProovOutlinedText(
            text = annotatedText,
            style = textStyle,
            color = color,
            inlineContent = inlineContent,
            textAlign = textAlign,
            modifier = if (textAlign == TextAlign.Unspecified) Modifier else Modifier.fillMaxWidth(),
        )
    }
}

@Preview
@Composable
private fun ProovTitleTextPreview() {
    ProovTheme {
        ProovTitleText(
            title = "프루부를 시작하기 위해\n다음 ",
            badgeText = "접근 권한 허용",
            suffix = "이 필요합니다.",
        )
    }
}
