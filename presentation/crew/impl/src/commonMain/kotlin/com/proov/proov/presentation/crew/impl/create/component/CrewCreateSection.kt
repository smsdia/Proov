package com.proov.proov.presentation.crew.impl.create.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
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
import com.proov.proov.core.common.util.NameInputTransformation
import com.proov.proov.core.common.util.NameLengthError
import com.proov.proov.core.designsystem.component.textfield.ProovTextField
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.create.CREW_MEMBER_MAX_COUNT
import com.proov.proov.presentation.crew.impl.create.CREW_MEMBER_MIN_COUNT
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.ic_down
import proov.core.designsystem.generated.resources.ic_up
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_create_image_a11y
import proov.presentation.crew.impl.generated.resources.crew_create_image_change
import proov.presentation.crew.impl.generated.resources.crew_create_image_description
import proov.presentation.crew.impl.generated.resources.crew_create_member_decrease_a11y
import proov.presentation.crew.impl.generated.resources.crew_create_member_increase_a11y
import proov.presentation.crew.impl.generated.resources.crew_create_member_max_description
import proov.presentation.crew.impl.generated.resources.crew_create_name_count
import proov.presentation.crew.impl.generated.resources.crew_create_name_placeholder
import proov.presentation.crew.impl.generated.resources.crew_create_name_too_long_error
import proov.presentation.crew.impl.generated.resources.crew_create_name_too_short_error
import proov.core.designsystem.generated.resources.Res as DesignRes

@Composable
internal fun CrewCreateSection(
    sectionTitleText: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = sectionTitleText,
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n700,
        )

        content()
    }
}

@Composable
internal fun CrewImageSection(
    imageUri: String,
    onClickImage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(40.dp))
                .clickable(onClick = onClickImage),
        ) {
            if (imageUri.isEmpty()) {
                Image(
                    imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(100.dp),
                )
            } else {
                AsyncImage(
                    model = imageUri,
                    contentDescription = stringResource(Res.string.crew_create_image_a11y),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(100.dp),
                )
            }

            Text(
                text = stringResource(Res.string.crew_create_image_change),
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

        Text(
            text = stringResource(Res.string.crew_create_image_description),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
        )
    }
}

@Composable
internal fun CrewNameSection(
    name: TextFieldState,
    normalizedLength: Int,
    error: NameLengthError?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        ProovTextField(
            state = name,
            placeholder = stringResource(Res.string.crew_create_name_placeholder),
            isError = error != null,
            inputTransformation = NameInputTransformation,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = error?.let { stringResource(it.messageRes()) }.orEmpty(),
                style = Proov.typography.body.b14,
                color = Proov.colors.system.danger800,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )

            Text(
                text = stringResource(Res.string.crew_create_name_count, normalizedLength),
                style = Proov.typography.caption.c12,
                color = if (error == null) Proov.colors.neutral.n300 else Proov.colors.system.danger800,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun CrewMemberSection(
    crewMemberCount: Int,
    onClickPlus: () -> Unit,
    onClickMinus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .width(IntrinsicSize.Min)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    color = Proov.colors.neutral.n0,
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = Proov.colors.neutral.n100,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            val canMinus = crewMemberCount > CREW_MEMBER_MIN_COUNT
            val canPlus = crewMemberCount < CREW_MEMBER_MAX_COUNT

            Icon(
                imageVector = vectorResource(DesignRes.drawable.ic_down),
                contentDescription = stringResource(Res.string.crew_create_member_decrease_a11y),
                tint = if (canMinus) Proov.colors.neutral.n600 else Proov.colors.neutral.n300,
                modifier = Modifier.clickable(enabled = canMinus, onClick = onClickMinus)
            )

            Text(
                text = crewMemberCount.toString(),
                style = Proov.typography.body.b16,
                color = Proov.colors.neutral.n600,
            )

            Icon(
                imageVector = vectorResource(DesignRes.drawable.ic_up),
                contentDescription = stringResource(Res.string.crew_create_member_increase_a11y),
                tint = if (canPlus) Proov.colors.neutral.n600 else Proov.colors.neutral.n300,
                modifier = Modifier.clickable(enabled = canPlus, onClick = onClickPlus)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(Res.string.crew_create_member_max_description, CREW_MEMBER_MAX_COUNT),
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
        )
    }
}

private fun NameLengthError.messageRes(): StringResource = when (this) {
    NameLengthError.TOO_SHORT -> Res.string.crew_create_name_too_short_error
    NameLengthError.TOO_LONG -> Res.string.crew_create_name_too_long_error
}

@Preview(showBackground = true)
@Composable
private fun CrewImageSectionPreview() {
    ProovTheme {
        CrewCreateSection(sectionTitleText = "모임 대표 이미지") {
            CrewImageSection(imageUri = "", onClickImage = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewNameSectionPreview() {
    ProovTheme {
        CrewCreateSection(sectionTitleText = "모임 이름") {
            CrewNameSection(
                name = TextFieldState(initialText = "30분 아침 독서 모임"),
                normalizedLength = 11,
                error = null,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewNameSectionErrorPreview() {
    ProovTheme {
        CrewCreateSection(sectionTitleText = "모임 이름") {
            CrewNameSection(
                name = TextFieldState(initialText = "모임 이름이 열다섯 글자를 넘는 경우"),
                normalizedLength = 20,
                error = NameLengthError.TOO_LONG,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewMemberSectionPreview() {
    ProovTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(CREW_MEMBER_MIN_COUNT, 5, CREW_MEMBER_MAX_COUNT).forEach { count ->
                CrewMemberSection(
                    crewMemberCount = count,
                    onClickPlus = {},
                    onClickMinus = {},
                )
            }
        }
    }
}
