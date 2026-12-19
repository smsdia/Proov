package com.proov.proov.presentation.mypage.impl.profile.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_image_a11y
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_image_change
import proov.core.designsystem.generated.resources.Res as DesignRes

/**
 * 프로필 사진 영역. 사진이 없으면 기본 마스코트를, 있으면 [profileImage]를 보여 주고
 * 사진 여부와 상관없이 아래에 프로필 변경 라벨을 붙인다. 누르면 [onClick]을 호출한다.
 *
 * @param profileImage 보여 줄 사진의 url 또는 uri. 기본 마스코트를 쓰면 `null`.
 */
@Composable
internal fun MyPageProfileImage(
    profileImage: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(IntrinsicSize.Min)
            .clip(RoundedCornerShape(40.dp))
            .clickable(onClick = onClick),
    ) {
        // 사진이 있어도 마스코트를 밑에 두어 사진 영역의 크기를 마스코트에 맞춘다
        Image(
            imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
            contentDescription = null,
            contentScale = ContentScale.Fit,
        )

        if (profileImage != null) {
            AsyncImage(
                model = profileImage,
                contentDescription = stringResource(Res.string.mypage_profile_edit_image_a11y),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }

        Text(
            text = stringResource(Res.string.mypage_profile_edit_image_change),
            color = Proov.colors.neutral.n0,
            style = Proov.typography.caption.c12,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(color = Proov.colors.neutral.n700)
                .padding(top = 4.dp, bottom = 6.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageProfileImagePreview() {
    ProovTheme {
        MyPageProfileImage(
            profileImage = null,
            onClick = {},
        )
    }
}
