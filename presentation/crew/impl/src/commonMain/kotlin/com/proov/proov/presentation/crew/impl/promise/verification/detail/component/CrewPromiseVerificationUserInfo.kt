package com.proov.proov.presentation.crew.impl.promise.verification.detail.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_date
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_nickname_me
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_uploaded_promise
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 인증 상세 상단의 인증자 정보. [isMe]가 참이면 닉네임 뒤에 `(나)`를 붙이고, [promiseDate]는 `12월 18일`처럼 보여 준다. */
@Composable
internal fun CrewPromiseVerificationUserInfo(
    nickname: String,
    isMe: Boolean,
    promiseDate: LocalDate?,
    promiseName: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = Proov.colors.neutral.n0,
                shape = RoundedCornerShape(12.dp),
            )
            .border(
                width = 1.dp,
                color = Proov.colors.neutral.n200,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
            contentDescription = null,
        )

        Column(
            modifier = Modifier
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = if (isMe) {
                    stringResource(Res.string.crew_promise_verification_detail_nickname_me, nickname)
                } else {
                    nickname
                },
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n900,
            )

            Text(
                text = stringResource(
                    Res.string.crew_promise_verification_detail_uploaded_promise,
                    promiseDate?.let {
                        stringResource(Res.string.crew_promise_verification_detail_date, it.month.number, it.day)
                    }.orEmpty(),
                    promiseName,
                ),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n700,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationUserInfoPreview() {
    ProovTheme {
        CrewPromiseVerificationUserInfo(
            nickname = "성실한 수달",
            isMe = true,
            promiseDate = LocalDate(2026, 12, 18),
            promiseName = "매일 아침 6시 기상",
        )
    }
}
