package com.proov.proov.presentation.mypage.impl.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonAppearance
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_user_card_crew_count
import proov.presentation.mypage.impl.generated.resources.mypage_user_card_edit
import proov.core.designsystem.generated.resources.Res as DesignRes

/**
 * 마이페이지 상단의 내 정보 카드. 프로필 사진, [nickname], 참여 중인 모임 수를 보여 주고
 * 수정 버튼을 누르면 [onClickEdit]을 호출한다.
 *
 * @param profileImageUrl 프로필 사진. 등록하지 않았으면 `null`이고 기본 마스코트를 보여 준다.
 * @param crewCount 참여 중인 모임 수.
 */
@Composable
internal fun MyPageUserCard(
    nickname: String,
    crewCount: Int,
    profileImageUrl: String?,
    onClickEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n800,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(ProfileShape)
                .border(
                    width = 1.dp,
                    color = Proov.colors.neutral.n300,
                    shape = ProfileShape,
                ),
        ) {
            if (profileImageUrl != null) {
                AsyncImage(
                    model = profileImageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize(),
                )
            } else {
                Image(
                    imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
                    contentDescription = null,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f),
        ) {
            Text(
                text = nickname,
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n0,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )

            Text(
                text = stringResource(Res.string.mypage_user_card_crew_count, crewCount),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n400,
            )
        }

        Spacer(modifier = Modifier.width(3.dp))

        ProovButton(
            text = stringResource(Res.string.mypage_user_card_edit),
            onClick = onClickEdit,
            appearance = ProovButtonAppearance.Inverted,
        )
    }
}

private val ProfileShape = RoundedCornerShape(16.dp)

@Preview(showBackground = true)
@Composable
private fun MyPageUserCardPreview() {
    ProovTheme {
        MyPageUserCard(
            nickname = "가나디 안경 빡빡빡 닦아주기",
            crewCount = 3,
            profileImageUrl = null,
            onClickEdit = {},
        )
    }
}
