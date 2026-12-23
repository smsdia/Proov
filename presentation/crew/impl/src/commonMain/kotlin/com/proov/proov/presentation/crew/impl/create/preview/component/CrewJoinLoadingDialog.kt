package com.proov.proov.presentation.crew.impl.create.preview.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import org.jetbrains.compose.resources.stringResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_invite_joining_description
import proov.presentation.crew.impl.generated.resources.crew_create_invite_joining_title

private const val LOADING_ANIMATION_PATH = "files/lottie_loading_eyes.json"

/**
 * 모임 입장 요청 중에 띄우는 로딩 다이얼로그. 눈 모양 애니메이션을 반복하며, 바깥 터치로는 닫히지 않는다.
 *
 * @param onDismissRequest 뒤로 가기로 입장을 그만둘 때의 동작
 */
@Composable
internal fun CrewJoinLoadingDialog(
    onDismissRequest: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        CrewJoinLoadingContent()
    }
}

// 다이얼로그 카드 모양은 ProovDialog와 같다
@Composable
private fun CrewJoinLoadingContent(
    modifier: Modifier = Modifier,
) {
    val composition by rememberLottieComposition {
        LottieCompositionSpec.JsonString(Res.readBytes(LOADING_ANIMATION_PATH).decodeToString())
    }

    Column(
        modifier = modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n50,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = rememberLottiePainter(
                composition = composition,
                iterations = Compottie.IterateForever,
            ),
            contentDescription = null,
            modifier = Modifier.size(width = 84.dp, height = 54.dp),
        )

        Text(
            text = stringResource(Res.string.crew_create_invite_joining_title),
            style = Proov.typography.title.t18,
            color = Proov.colors.neutral.n900,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(top = 14.dp),
        )

        Text(
            text = stringResource(Res.string.crew_create_invite_joining_description),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF7A7A75)
@Composable
private fun CrewJoinLoadingContentPreview() {
    ProovTheme {
        CrewJoinLoadingContent()
    }
}
