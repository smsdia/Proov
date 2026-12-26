package com.proov.proov.presentation.crew.impl.create.complete

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.text.ProovTitleText
import com.proov.proov.core.designsystem.platform.rememberTextCopier
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.core.trigger.LocalGlobalUiEventTrigger
import com.proov.proov.presentation.crew.impl.create.complete.component.CrewCompleteInviteCode
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_background
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_complete_description
import proov.presentation.crew.impl.generated.resources.crew_create_complete_first_promise_action
import proov.presentation.crew.impl.generated.resources.crew_create_complete_home_action
import proov.presentation.crew.impl.generated.resources.crew_create_complete_title_suffix
import proov.presentation.crew.impl.generated.resources.crew_create_image_a11y
import proov.presentation.crew.impl.generated.resources.crew_invite_code_copied
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun CrewCompleteScreen(
    crewName: String,
    crewImageUri: String,
    inviteCode: String,
    navigateToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textCopier = rememberTextCopier()
    val globalUiEventTrigger = LocalGlobalUiEventTrigger.current
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            imageVector = vectorResource(DesignRes.drawable.img_mascot_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(173f))

            AsyncImage(
                model = crewImageUri,
                contentDescription = stringResource(Res.string.crew_create_image_a11y),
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
                suffix = stringResource(Res.string.crew_create_complete_title_suffix),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(Res.string.crew_create_complete_description),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400
            )

            Spacer(modifier = Modifier.weight(70f))

            CrewCompleteInviteCode(
                inviteCode = inviteCode,
                onClickCopy = {
                    textCopier.copy(inviteCode)
                    if (!textCopier.showsSystemFeedback) {
                        coroutineScope.launch {
                            globalUiEventTrigger.showToast(getString(Res.string.crew_invite_code_copied))
                        }
                    }
                },
                // TODO: 초대 코드 공유 시트 연결
                onClickShare = {},
            )

            Spacer(modifier = Modifier.weight(100f))

            ProovButton(
                text = stringResource(Res.string.crew_create_complete_first_promise_action),
                // TODO: 나의 첫 공약 만들기는 공약 만들기의 상세화면으로 이동해야함
                onClick = {},
                modifier = Modifier
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(Res.string.crew_create_complete_home_action),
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
            crewImageUri = "",
            inviteCode = "1234567890",
            navigateToHome = {}
        )
    }
}
