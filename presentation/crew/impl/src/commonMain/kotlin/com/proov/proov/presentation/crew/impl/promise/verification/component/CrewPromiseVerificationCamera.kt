package com.proov.proov.presentation.crew.impl.promise.verification.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_photo_placeholder
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_photo_title

/**
 * 인증 사진 영역. 사진이 없으면 안내 칸을, 있으면 [image]의 사진을 보여 준다.
 * 인증 화면처럼 사진을 고를 수 있으면 [onClick]을 넘기고, 인증 상세처럼 보기만 하면 생략한다.
 *
 * @param image 보여 줄 사진의 uri 또는 url. 아직 고르지 않았으면 `null`.
 * @param onClick 사진 영역을 눌렀을 때 호출된다. `null`이면 누를 수 없다.
 */
@Composable
internal fun CrewPromiseVerificationCamera(
    image: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val clickableModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.crew_promise_verification_photo_title),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n700,
        )

        if (image == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        color = Proov.colors.neutral.n0,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .border(
                        width = 1.dp,
                        color = Proov.colors.neutral.n150,
                        shape = RoundedCornerShape(12.dp),
                    )
                    .then(clickableModifier)
                    .padding(vertical = 15.dp, horizontal = 20.dp),
            ) {
                Text(
                    text = stringResource(Res.string.crew_promise_verification_photo_placeholder),
                    maxLines = 1,
                    style = Proov.typography.body.b16,
                    color = Proov.colors.neutral.n400,
                )
            }
        } else {
            AsyncImage(
                model = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(320f / 213f)
                    .clip(RoundedCornerShape(12.dp))
                    .then(clickableModifier),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationCameraPreview() {
    ProovTheme {
        CrewPromiseVerificationCamera(
            image = null,
            onClick = {},
        )
    }
}
