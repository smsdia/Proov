package com.proov.proov.presentation.crew.impl.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.core.designsystem.generated.resources.Res as DesignRes

/**
 * 왼쪽에 이미지, 가운데에 [name]과 [description], 오른쪽에 [trailing]을 두는 정보 아이템.
 * 모임장과 멤버처럼 같은 구성을 쓰는 목록에 공통으로 쓰고, 오른쪽 버튼 같은 차이는 [trailing]으로 넘긴다.
 * 배경과 안쪽 여백은 쓰는 곳마다 달라서 [modifier]로 정하고, 글자색과 이미지 간격은 [nameColor], [descriptionColor], [imageSpacing]으로 바꾼다. [description]이 `null`이면 [name]만 보여 준다.
 */
@Composable
internal fun CrewInfoItem(
    imageUrl: String,
    name: String,
    description: String?,
    modifier: Modifier = Modifier,
    descriptionStyle: TextStyle = Proov.typography.caption.c12,
    descriptionColor: Color = Proov.colors.neutral.n400,
    nameColor: Color = Proov.colors.neutral.n900,
    imageSpacing: Dp = 12.dp,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(imageSpacing),
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 1.dp,
                    color = Proov.colors.neutral.n300,
                    shape = RoundedCornerShape(16.dp),
                ),
        ) {
            if (imageUrl.isBlank()) {
                Image(
                    imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                )
            } else {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = name,
                style = Proov.typography.label.l16,
                color = nameColor,
            )

            if (description != null) {
                Text(
                    text = description,
                    style = descriptionStyle,
                    color = descriptionColor,
                )
            }
        }

        trailing?.invoke()
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewInfoItemPreview() {
    ProovTheme {
        CrewInfoItem(
            imageUrl = "",
            name = "푸루",
            description = "나 (모임장)",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewInfoItemWithTrailingPreview() {
    ProovTheme {
        CrewInfoItem(
            imageUrl = "",
            name = "민성",
            description = "멤버",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            trailing = { ProovButton(text = "내보내기", onClick = {}) },
        )
    }
}
