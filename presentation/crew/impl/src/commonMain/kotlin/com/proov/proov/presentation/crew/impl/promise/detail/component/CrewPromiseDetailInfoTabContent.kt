package com.proov.proov.presentation.crew.impl.promise.detail.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import com.proov.proov.core.common.extension.bottomBorder
import com.proov.proov.core.designsystem.component.loading.ProovLoadingIndicator
import com.proov.proov.core.designsystem.theme.Proov
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.component.CrewEmpty
import com.proov.proov.presentation.crew.impl.component.CrewLoadingFooter
import com.proov.proov.presentation.crew.impl.component.LoadMoreEffect
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailVerificationUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewReceivedCheerUiModel
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseFrequency
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromisePeriod
import com.proov.proov.presentation.crew.impl.promise.input.model.CrewPromiseVerifyMethod
import com.proov.proov.presentation.crew.impl.promise.input.util.crewPromiseFrequencyText
import com.proov.proov.presentation.crew.impl.promise.input.util.crewPromisePeriodText
import com.proov.proov.presentation.crew.impl.promise.input.util.crewPromiseReminderText
import com.proov.proov.presentation.crew.impl.promise.input.util.crewPromiseVerifyMethodText
import com.proov.proov.presentation.crew.impl.promise.input.util.toMonthDayText
import com.proov.proov.presentation.crew.impl.promise.input.util.toReminderTimeText
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import proov.core.designsystem.generated.resources.img_mascot_image_picker
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_frequency_label
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_period_days
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_period_label
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_reminder_label
import proov.presentation.crew.impl.generated.resources.crew_promise_complete_verify_label
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_cheer_empty_title
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_info_status
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_info_status_value
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_stat_count
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_verification_date
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_verification_empty_title
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_verification_nickname_me
import proov.core.designsystem.generated.resources.Res as DesignRes

private const val LOADING_FOOTER_KEY = "loading"

private val CardShape = RoundedCornerShape(12.dp)

/** 상세 정보 탭. [info]를 아직 받지 못했으면 가운데에 로딩 표시를 보여 준다. */
@Composable
internal fun CrewPromiseDetailInfoTabInfoContent(
    info: CrewPromiseDetailInfoUiModel?,
    modifier: Modifier = Modifier,
) {
    if (info == null) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ProovLoadingIndicator()
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .border(
                width = 2.dp,
                color = Proov.colors.neutral.n200,
                shape = CardShape,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Proov.colors.neutral.n150)
                .padding(vertical = 12.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(Res.string.crew_promise_detail_info_status),
                style = Proov.typography.body.b14,
                color = Proov.colors.neutral.n500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    Res.string.crew_promise_detail_info_status_value,
                    info.weeklyDays,
                    info.thisWeekAchievedDays,
                ),
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n900,
                maxLines = 1,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Proov.colors.neutral.n50)
                .padding(horizontal = 20.dp),
        ) {
            CrewPromiseDetailInfoTabInfoItem(
                section = stringResource(Res.string.crew_promise_complete_frequency_label),
                sectionValue = crewPromiseFrequencyText(info.frequency, info.weeklyDays, info.dailyCount),
            )
            CrewPromiseDetailInfoTabInfoItem(
                section = stringResource(Res.string.crew_promise_complete_period_label),
                sectionValue = crewPromisePeriodText(info.period),
                promisePeriod = stringResource(Res.string.crew_promise_complete_period_days, info.period.days),
            )
            CrewPromiseDetailInfoTabInfoItem(
                section = stringResource(Res.string.crew_promise_complete_verify_label),
                sectionValue = crewPromiseVerifyMethodText(info.verifyMethods),
            )
            CrewPromiseDetailInfoTabInfoItem(
                section = stringResource(Res.string.crew_promise_complete_reminder_label),
                sectionValue = crewPromiseReminderText(info.reminderTime),
                showDivider = false,
            )
        }
    }
}

@Composable
private fun CrewPromiseDetailInfoTabInfoItem(
    section: String,
    sectionValue: String,
    modifier: Modifier = Modifier,
    promisePeriod: String? = null,
    showDivider: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (showDivider) Modifier.bottomBorder(color = Proov.colors.neutral.n200) else Modifier)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = section,
            style = Proov.typography.body.b14,
            color = Proov.colors.neutral.n500,
            maxLines = 1,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = sectionValue,
            style = Proov.typography.label.l14,
            color = Proov.colors.neutral.n900,
            maxLines = 1,
        )

        if (promisePeriod != null) {
            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = promisePeriod,
                style = Proov.typography.caption.c12,
                color = Proov.colors.neutral.n500,
                maxLines = 1,
            )
        }
    }
}

/**
 * 인증 내역 탭. [verifications]를 최신순으로 받은 그대로 한 건씩 보여 준다. 높이가 정해진 곳에 놓아야 한다.
 *
 * @param onClickVerification 인증 한 건을 눌렀을 때 그 인증 id로 호출된다.
 */
/**
 * 인증 내역 탭. 끝에 가까워지면 [onLoadMore]로 다음 페이지를 부르고, 받는 동안 [isLoadingMore]이면 로딩 표시를 붙인다.
 *
 * @param ownerNickname 공약 주인의 닉네임. 모든 인증의 작성자다.
 * @param isMine 내 공약인지 여부. 닉네임 뒤에 `(나)`를 붙인다.
 */
@Composable
internal fun CrewPromiseDetailInfoTabVerificationContent(
    verifications: ImmutableList<CrewPromiseDetailVerificationUiModel>,
    ownerNickname: String,
    isMine: Boolean,
    isLoadingMore: Boolean,
    onClickVerification: (String) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (verifications.isEmpty()) {
        CrewEmpty(
            title = stringResource(Res.string.crew_promise_detail_verification_empty_title),
            modifier = modifier,
        )
        return
    }

    val listState = rememberLazyListState()
    listState.LoadMoreEffect(isLoadingMore = isLoadingMore, onLoadMore = onLoadMore)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
    ) {
        items(items = verifications, key = { it.verificationId }) { verification ->
            CrewPromiseDetailInfoTabVerificationItem(
                verification = verification,
                nickname = ownerNickname,
                isMe = isMine,
                onClick = { onClickVerification(verification.verificationId) },
            )
        }

        if (isLoadingMore) {
            item(key = LOADING_FOOTER_KEY) {
                CrewLoadingFooter()
            }
        }
    }
}

@Composable
private fun CrewPromiseDetailInfoTabVerificationItem(
    verification: CrewPromiseDetailVerificationUiModel,
    nickname: String,
    isMe: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(color = Proov.colors.neutral.n0),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // TODO: 서버가 프로필 사진을 내려주면 작성자 사진으로 교체하고, 사진이 없을 때만 기본 마스코트를 보여 준다
            Image(
                imageVector = vectorResource(DesignRes.drawable.img_mascot_image_picker),
                contentDescription = null,
                modifier = Modifier
                    .size(22.dp)
                    .clip(ProfileShape)
                    .border(
                        width = 0.5.dp,
                        color = Proov.colors.neutral.n300,
                        shape = ProfileShape,
                    ),
                contentScale = ContentScale.Crop,
            )

            Text(
                text = if (isMe) {
                    stringResource(Res.string.crew_promise_detail_verification_nickname_me, nickname)
                } else {
                    nickname
                },
                style = Proov.typography.title.t18,
                color = Proov.colors.neutral.n900,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (verification.content != null) {
            Text(
                text = verification.content,
                style = Proov.typography.label.l14,
                color = Proov.colors.neutral.n900,
            )
        }

        if (verification.imageUrl != null) {
            AsyncImage(
                model = verification.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(125f / 86f)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = stringResource(
                Res.string.crew_promise_detail_verification_date,
                verification.recordedAt.date.toMonthDayText(),
                verification.recordedAt.time.toReminderTimeText(),
            ),
            style = Proov.typography.caption.c12,
            color = Proov.colors.neutral.n400,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // TODO: CheerType에 맞는 컴포넌트 Row 디자인 명세 확정 후 verification.cheers로 구현
    }
}

private val ProfileShape = RoundedCornerShape(6.dp)

/**
 * 받은 응원 탭. [cheers]의 응원 종류별 받은 횟수를 순서대로 한 줄씩 보여 준다.
 * 보여 줄 응원이 없을 때 [isLoading]이면 가운데에 로딩 표시를, 아니면 빈 상태를 보여 준다.
 */
@Composable
internal fun CrewPromiseDetailInfoTabCheerContent(
    cheers: ImmutableList<CrewReceivedCheerUiModel>,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    if (cheers.isEmpty() && isLoading) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ProovLoadingIndicator()
        }
        return
    }

    if (cheers.isEmpty()) {
        CrewEmpty(
            title = stringResource(Res.string.crew_promise_detail_cheer_empty_title),
            modifier = modifier,
        )
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        cheers.forEach { cheer ->
            CrewPromiseDetailInfoTabCheerItem(
                cheerType = cheer.type,
                cheerCount = cheer.count,
            )
        }
    }
}

@Composable
private fun CrewPromiseDetailInfoTabCheerItem(
    cheerType: CrewCheerType,
    cheerCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(CardShape)
                    .background(color = Proov.colors.neutral.n50)
                    .border(
                        width = 1.dp,
                        color = Proov.colors.neutral.n100,
                        shape = CardShape,
                    )
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = vectorResource(cheerType.icon),
                    contentDescription = null,
                    tint = Proov.colors.neutral.n700,
                )
            }

            Text(
                text = stringResource(cheerType.label),
                style = Proov.typography.label.l16,
                color = Proov.colors.neutral.n900,
            )
        }

        Text(
            text = stringResource(Res.string.crew_promise_detail_stat_count, cheerCount),
            style = Proov.typography.label.l16,
            color = Proov.colors.neutral.n900,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseDetailInfoTabContentPreview() {
    ProovTheme {
        Column {
            CrewPromiseDetailInfoTabInfoContent(
                info = CrewPromiseDetailInfoUiModel(
                    frequency = CrewPromiseFrequency.WEEKLY,
                    weeklyDays = 3,
                    thisWeekAchievedDays = 1,
                    dailyCount = 1,
                    period = CrewPromisePeriod(LocalDate(2026, 11, 9), LocalDate(2026, 12, 6)),
                    verifyMethods = persistentListOf(CrewPromiseVerifyMethod.PHOTO),
                    reminderTime = LocalTime(hour = 8, minute = 0),
                ),
            )

            CrewPromiseDetailInfoTabVerificationContent(
                verifications = CrewPromiseDetailVerificationUiModel.fakes(),
                ownerNickname = "달리는 판다",
                isMine = true,
                isLoadingMore = true,
                onClickVerification = {},
                onLoadMore = {},
                modifier = Modifier.height(300.dp),
            )

            CrewPromiseDetailInfoTabCheerContent(
                cheers = CrewReceivedCheerUiModel.fakes(),
                isLoading = false,
            )
        }
    }
}
