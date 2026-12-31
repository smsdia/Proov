package com.proov.proov.core.designsystem.component.text

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf

/**
 * 글자 외곽선이 있는 텍스트. 외곽선은 글자 경계의 중앙에 그려지며 채움 색 위에 겹친다.
 *
 * @param text 표시할 문자열
 * @param style 글자 크기와 굵기를 정하는 텍스트 스타일
 * @param color 글자 채움 색
 * @param outlineColor 외곽선 색
 * @param outlineWidth 외곽선 두께
 */
@Composable
fun ProovOutlinedText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    outlineWidth: Dp = 0.5.dp,
    outlineColor: Color = Proov.colors.neutral.n900,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    ProovOutlinedText(
        text = AnnotatedString(text),
        style = style,
        color = color,
        modifier = modifier,
        outlineWidth = outlineWidth,
        outlineColor = outlineColor,
        maxLines = maxLines,
        overflow = overflow,
    )
}

/**
 * 문장 중간에 인라인 콘텐츠(배지 등)가 들어가는 외곽선 텍스트. 외곽선 레이어에는 인라인 콘텐츠를 그리지 않고 자리만 맞춘다.
 *
 * @param text 표시할 문자열. 인라인 콘텐츠 자리는 `appendInlineContent`로 표시한다
 * @param inlineContent `text`의 인라인 콘텐츠 id별 자리와 내용
 * @param maxLines 최대 줄 수
 * @param overflow 넘치는 글자 처리 방식
 * @param textAlign 줄 안의 정렬. 지정하면 글자가 [modifier]의 너비를 채운 뒤 그 안에서 정렬된다
 */
@Composable
fun ProovOutlinedText(
    text: AnnotatedString,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    outlineWidth: Dp = 0.5.dp,
    outlineColor: Color = Proov.colors.neutral.n900,
    inlineContent: ImmutableMap<String, InlineTextContent> = persistentMapOf(),
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign = TextAlign.Unspecified,
) {
    val outlineWidthPx = with(LocalDensity.current) { outlineWidth.toPx() }
    val textModifier = if (textAlign == TextAlign.Unspecified) Modifier else Modifier.fillMaxWidth()
    val outlineInlineContent = remember(inlineContent) {
        inlineContent.mapValues { (_, content) -> InlineTextContent(content.placeholder) {} }
    }

    Box(modifier = modifier) {
        Text(
            text = text,
            style = style,
            color = color,
            inlineContent = inlineContent,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign,
            modifier = textModifier,
        )
        Text(
            text = text,
            style = style.copy(drawStyle = Stroke(width = outlineWidthPx)),
            color = outlineColor,
            inlineContent = outlineInlineContent,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign,
            modifier = textModifier.clearAndSetSemantics {},
        )
    }
}

@Preview
@Composable
private fun ProovOutlinedTextPreview() {
    ProovTheme {
        ProovOutlinedText(
            text = "999개",
            style = Proov.typography.point.p32,
            color = Proov.colors.primary.green400,
            outlineColor = Proov.colors.neutral.n900,
        )
    }
}
