package com.proov.proov.presentation.crew.impl.promise.verification.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.component.button.ProovButton
import com.proov.proov.core.designsystem.component.button.ProovButtonSize
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_cheer_count
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_cheer_label
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_cheer_send
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_cheer_sent
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_detail_cheer_title

/**
 * 인증 상세의 받은 응원 카드. [cheers]에 응원 종류별 받은 횟수를 넘기면
 * 상단에 전체 합계를, 아래에 [CrewCheerType] 선언 순서대로 1회 이상 받은 종류만 횟수와 함께 보여 준다.
 *
 * @param isMe 인증한 사람이 화면을 보는 사용자인지 여부. 남의 인증일 때만 응원 보내기 버튼을 보여 준다.
 * @param isCheerSent 이미 응원을 보냈는지 여부. 보냈으면 버튼을 끄고 보냈다는 문구로 바꾼다.
 * @param onClickCheer 응원 보내기 버튼을 눌렀을 때 호출된다.
 */
@Composable
internal fun CrewPromiseVerificationDetailCheerCard(
    isMe: Boolean,
    isCheerSent: Boolean,
    cheers: ImmutableMap<CrewCheerType, Int>,
    onClickCheer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val receivedCheerTypes = CrewCheerType.entries.filter { (cheers[it] ?: 0) > 0 }

    Column(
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
            .padding(horizontal = 8.dp)
            .padding(top = 12.dp, bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(Res.string.crew_promise_verification_detail_cheer_title),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
            )

            Text(
                text = stringResource(Res.string.crew_promise_verification_detail_cheer_count, cheers.values.sum()),
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n900,
            )
        }

        receivedCheerTypes.forEachIndexed { index, cheerType ->
            CrewPromiseVerificationDetailCheerItem(
                cheerType = cheerType,
                cheerCount = cheers[cheerType] ?: 0,
                showDivider = index != receivedCheerTypes.lastIndex,
            )
        }

        if (!isMe) {
            ProovButton(
                text = if (isCheerSent) {
                    stringResource(Res.string.crew_promise_verification_detail_cheer_sent)
                } else {
                    stringResource(Res.string.crew_promise_verification_detail_cheer_send)
                },
                onClick = onClickCheer,
                modifier = Modifier
                    .fillMaxWidth(),
                size = ProovButtonSize.Large,
                enabled = !isCheerSent,
            )
        }
    }
}

/**
 * 받은 응원 카드의 한 줄. 왼쪽에 [cheerType]의 아이콘과 이름, 오른쪽에 [cheerCount]를 둔다.
 *
 * @param showDivider 아래에 구분선을 그릴지 여부. 마지막 줄에서만 끈다.
 */
@Composable
private fun CrewPromiseVerificationDetailCheerItem(
    cheerType: CrewCheerType,
    cheerCount: Int,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (showDivider) Modifier.bottomBorder(color = Proov.colors.neutral.n200) else Modifier)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = Proov.colors.neutral.n50,
                    shape = CheerIconShape,
                )
                .border(
                    width = 1.dp,
                    color = Proov.colors.neutral.n100,
                    shape = CheerIconShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = vectorResource(cheerType.icon),
                contentDescription = null,
                tint = Proov.colors.neutral.n700,
            )
        }

        Text(
            text = stringResource(
                Res.string.crew_promise_verification_detail_cheer_label,
                stringResource(cheerType.label),
            ),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
            modifier = Modifier
                .weight(1f),
        )

        Text(
            text = cheerCount.toString(),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
        )
    }
}

private val CheerIconShape = RoundedCornerShape(12.dp)

@Preview(showBackground = true)
@Composable
private fun CrewPromiseVerificationDetailCheerCardPreview() {
    ProovTheme {
        CrewPromiseVerificationDetailCheerCard(
            isMe = false,
            isCheerSent = false,
            cheers = persistentMapOf(
                CrewCheerType.GREAT to 3,
                CrewCheerType.CONGRATULATION to 1,
                CrewCheerType.FIGHTING to 5,
            ),
            onClickCheer = {},
        )
    }
}
