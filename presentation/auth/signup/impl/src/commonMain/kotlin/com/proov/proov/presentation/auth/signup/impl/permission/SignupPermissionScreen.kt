package com.proov.proov.presentation.auth.signup.impl.permission

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.badge.ProovBadge
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.text.ProovOutlinedText
import com.proov.proov.core.designsystem.component.topbar.ProovTopbar
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import kotlinx.collections.immutable.persistentMapOf
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_notification_default
import proov.presentation.auth.signup.impl.generated.resources.Res
import proov.presentation.auth.signup.impl.generated.resources.img_mascot_eyes
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_confirm_action
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_notice
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_notification_description
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_notification_title
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_subtitle
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_title_badge
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_title_line1
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_title_line2_prefix
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_title_suffix
import proov.presentation.auth.signup.impl.generated.resources.signup_permission_topbar_title
import proov.core.designsystem.generated.resources.Res as DesignRes

private const val BADGE_ID = "permissionBadge"
private val BadgeHorizontalPadding = 3.dp
private val BadgeBackgroundHeight = 32.dp
private val BadgeTrailingGap = 4.dp

@Composable
internal fun SignupPermissionScreen(
    onClickConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Proov.colors.neutral.n70)
            .statusBarsPadding(),
    ) {
        ProovTopbar(
            topBarTitle = stringResource(Res.string.signup_permission_topbar_title),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            PermissionInfo()
            NotificationPermissionItem()
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(Res.string.signup_permission_notice),
                style = Proov.typography.caption.c12,
                color = Proov.colors.neutral.n500,
            )

            ProovButton(
                text = stringResource(Res.string.signup_permission_confirm_action),
                onClick = onClickConfirm,
                modifier = Modifier.fillMaxWidth(),
                size = ProovButtonSize.Large,
            )
        }
    }
}

@Composable
private fun PermissionInfo(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PermissionTitle()

            Text(
                text = stringResource(Res.string.signup_permission_subtitle),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )
        }

        Image(
            painter = painterResource(Res.drawable.img_mascot_eyes),
            contentDescription = null,
        )
    }
}

/**
 * 문장 중간에 배지가 들어가는 제목. 배지는 글자처럼 흐르며, 한 줄보다 길어지면 다음 줄로 내려가 말줄임 처리된다.
 */
@Composable
private fun PermissionTitle(
    modifier: Modifier = Modifier,
) {
    val textStyle = Proov.typography.point.p28
    val badgeText = stringResource(Res.string.signup_permission_title_badge)
    val line1 = stringResource(Res.string.signup_permission_title_line1)
    val line2Prefix = stringResource(Res.string.signup_permission_title_line2_prefix)
    val suffix = stringResource(Res.string.signup_permission_title_suffix)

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

        val annotatedText = remember(line1, line2Prefix, suffix) {
            buildAnnotatedString {
                append(line1)
                append('\n')
                append(line2Prefix)
                append(' ')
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
            color = Proov.colors.neutral.n900,
            inlineContent = inlineContent,
        )
    }
}

@Composable
private fun NotificationPermissionItem(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Proov.colors.neutral.n0)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = vectorResource(DesignRes.drawable.ic_notification_default),
            contentDescription = null,
            tint = Color.Unspecified,
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(Res.string.signup_permission_notification_title),
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n700,
            )
            Text(
                text = stringResource(Res.string.signup_permission_notification_description),
                style = Proov.typography.caption.c12,
                color = Proov.colors.neutral.n700,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun SignupPermissionScreenPreview() {
    ProovTheme {
        SignupPermissionScreen(onClickConfirm = {})
    }
}
