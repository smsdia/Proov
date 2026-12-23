package com.proov.proov.presentation.mypage.impl.profile.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.component.bottomsheet.ProovBottomSheet
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.mypage.impl.profile.model.MyPageProfileImageSource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** 프로필 사진을 앨범, 카메라, 기본 이미지 중 어디서 가져올지 묻는 바텀시트. 항목을 고르면 [onSourceClick]을 호출한다. */
@Composable
internal fun MyPageProfileImageBottomSheet(
    onSourceClick: (MyPageProfileImageSource) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        MyPageProfileImageContent(
            onSourceClick = onSourceClick,
        )
    }
}

@Composable
private fun MyPageProfileImageContent(
    onSourceClick: (MyPageProfileImageSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 30.dp),
    ) {
        MyPageProfileImageSource.entries.forEach { source ->
            MyPageProfileImageSourceItem(
                source = source,
                onClick = { onSourceClick(source) },
            )
        }
    }
}

@Composable
private fun MyPageProfileImageSourceItem(
    source: MyPageProfileImageSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 아이콘 원본 크기가 달라도 글자가 같은 위치에서 시작하도록 크기를 고정한다
        Icon(
            imageVector = vectorResource(source.icon),
            contentDescription = null,
            tint = Proov.colors.neutral.n900,
            modifier = Modifier.size(24.dp),
        )

        Text(
            text = stringResource(source.label),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MyPageProfileImageBottomSheetPreview() {
    ProovTheme {
        MyPageProfileImageContent(
            onSourceClick = {},
        )
    }
}
