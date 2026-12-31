package com.proov.proov.presentation.crew.impl.create.complete

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.component.text.ProovTitleText
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.create.complete.component.CrewCompleteInviteCode
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_background
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_complete_description
import proov.presentation.crew.impl.generated.resources.crew_create_complete_first_promise_action
import proov.presentation.crew.impl.generated.resources.crew_create_complete_home_action
import proov.presentation.crew.impl.generated.resources.crew_create_complete_title_suffix
import proov.presentation.crew.impl.generated.resources.crew_create_image_a11y
import kotlin.math.max
import proov.core.designsystem.generated.resources.Res as DesignRes

// 마스코트 배경 벡터의 캔버스 크기. 로그인 화면과 같이 비율을 지켜 화면을 빈틈없이 채운다
private const val CANVAS_WIDTH = 402f
private const val CANVAS_HEIGHT = 874f

private val CrewImageShape = RoundedCornerShape(32.dp)
private val HorizontalPadding = 20.dp

/**
 * 모임 생성 완료 화면. [crewImageUri]가 비어 있으면 머리 자리에 기본 초록 마스코트를 그린다.
 *
 * @param onClickCopyInviteCode 초대 코드 복사를 눌렀을 때. 복사와 안내는 부르는 쪽이 맡는다.
 * @param onClickShareInviteCode 초대 코드 공유를 눌렀을 때. 공유 시트는 부르는 쪽이 연다.
 * @param onClickFirstPromise 나의 첫 공약 만들기를 눌렀을 때. 방금 만든 모임의 공약 만들기로 간다.
 */
@Composable
internal fun CrewCompleteScreen(
    crewName: String,
    crewImageUri: String,
    inviteCode: String,
    onClickCopyInviteCode: () -> Unit,
    onClickShareInviteCode: () -> Unit,
    onClickFirstPromise: () -> Unit,
    navigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Proov.colors.neutral.n50),
    ) {
        val scale = max(maxWidth.value / CANVAS_WIDTH, maxHeight.value / CANVAS_HEIGHT)

        Image(
            imageVector = vectorResource(DesignRes.drawable.img_mascot_background),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .requiredSize(width = (CANVAS_WIDTH * scale).dp, height = (CANVAS_HEIGHT * scale).dp),
            contentScale = ContentScale.FillBounds,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(173f))

            if (crewImageUri.isBlank()) {
                Image(
                    imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
                    contentDescription = stringResource(Res.string.crew_create_image_a11y),
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CrewImageShape),
                )
            } else {
                AsyncImage(
                    model = crewImageUri,
                    contentDescription = stringResource(Res.string.crew_create_image_a11y),
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CrewImageShape)
                        .border(width = 1.dp, color = Proov.colors.neutral.n300, shape = CrewImageShape),
                    contentScale = ContentScale.Crop,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            ProovTitleText(
                title = "",
                badgeText = crewName,
                suffix = stringResource(Res.string.crew_create_complete_title_suffix),
                color = Proov.colors.neutral.n0,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = HorizontalPadding),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(Res.string.crew_create_complete_description),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = HorizontalPadding),
            )

            Spacer(modifier = Modifier.weight(70f))

            CrewCompleteInviteCode(
                inviteCode = inviteCode,
                onClickCopy = onClickCopyInviteCode,
                onClickShare = onClickShareInviteCode,
                modifier = Modifier.padding(horizontal = HorizontalPadding),
            )

            Spacer(modifier = Modifier.weight(100f))

            ProovButton(
                text = stringResource(Res.string.crew_create_complete_first_promise_action),
                onClick = onClickFirstPromise,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HorizontalPadding),
                appearance = ProovButtonAppearance.Inverted,
                size = ProovButtonSize.Large,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(Res.string.crew_create_complete_home_action),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n300,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HorizontalPadding)
                    .clickable(
                        onClick = navigateToHome
                    ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
private fun CrewCompleteScreenPreview() {
    ProovTheme {
        CrewCompleteScreen(
            crewName = "15글자테스트를위한방을만들고",
            crewImageUri = "",
            inviteCode = "1234567890",
            onClickCopyInviteCode = {},
            onClickShareInviteCode = {},
            onClickFirstPromise = {},
            navigateToHome = {}
        )
    }
}
