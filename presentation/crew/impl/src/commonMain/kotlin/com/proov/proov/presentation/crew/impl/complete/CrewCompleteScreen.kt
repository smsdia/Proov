package com.proov.proov.presentation.crew.impl.complete

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.text.ProovTitleText
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.complete.component.CrewCompleteInviteCode
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.Res
import proov.core.designsystem.generated.resources.img_mascot_background

@Composable
internal fun CrewCompleteScreen(
    crewName: String,
    crewImageUrl: String,
    inviteCode: String,
    navigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            imageVector = vectorResource(Res.drawable.img_mascot_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        Column(
            modifier = modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(173f))

            AsyncImage(
                model = crewImageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .border(
                        width = 1.dp,
                        color = Proov.colors.neutral.n300,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(20.dp))

            ProovTitleText(
                title = "",
                badgeText = crewName,
                suffix = "모임이 탄생했어요!",
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "함께할 친구들에게 초대 코드를 공유해 주세요.",
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400
            )

            Spacer(modifier = Modifier.weight(70f))

            CrewCompleteInviteCode(
                inviteCode = inviteCode,
                onClickCopy = {},
                onClickShare = {}
            )

            Spacer(modifier = Modifier.weight(100f))

            ProovButton(
                text = "나의 첫 공약 만들기",
                onClick = {}, // Todo: 나의 첫 공약 만들기는 공약 만들기의 상세화면으로 이동해야함
                modifier = Modifier
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "홈으로 돌아가기",
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n300,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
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
            crewName = "",
            crewImageUrl = "",
            inviteCode = "1234567890",
            navigateToHome = {}
        )
    }
}
