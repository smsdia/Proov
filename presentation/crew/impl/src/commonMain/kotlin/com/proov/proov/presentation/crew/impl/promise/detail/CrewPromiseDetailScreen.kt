package com.proov.proov.presentation.crew.impl.promise.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoCard
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoMoreBottomSheet
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoTab
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoTabCheerContent
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoTabInfoContent
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailInfoTabVerificationContent
import com.proov.proov.presentation.crew.impl.promise.detail.component.CrewPromiseDetailTopbar
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailMoreMenu
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailTab
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailVerificationUiModel
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.collections.immutable.toImmutableMap

private val HorizontalPadding = 20.dp

@Composable
internal fun CrewPromiseDetailRoute(
    promiseId: String,
    navigateUp: () -> Unit,
    navigateToHistory: (String) -> Unit,
    navigateToReminder: (String) -> Unit,
    navigateToEdit: (String) -> Unit,
    viewModel: CrewPromiseDetailViewModel = assistedMetroViewModel<CrewPromiseDetailViewModel, CrewPromiseDetailViewModel.Factory, > {
        create(promiseId)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CrewPromiseDetailScreen(
        uiState = uiState,
        onClickBack = navigateUp,
        onClickMoreMenu = { menu ->
            when (menu) {
                CrewPromiseDetailMoreMenu.HISTORY -> navigateToHistory(promiseId)
                CrewPromiseDetailMoreMenu.REMINDER -> navigateToReminder(promiseId)
                CrewPromiseDetailMoreMenu.EDIT -> navigateToEdit(promiseId)
                // TODO: 삭제 확인 다이얼로그와 삭제 동작이 정해지면 연결
                CrewPromiseDetailMoreMenu.DELETE -> Unit
            }
        },
    )
}

@Composable
private fun CrewPromiseDetailScreen(
    uiState: CrewPromiseDetailUiState,
    onClickBack: () -> Unit,
    onClickMoreMenu: (CrewPromiseDetailMoreMenu) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableStateOf(CrewPromiseDetailTab.INFO) }
    var showMoreSheet by remember { mutableStateOf(false) }

    if (showMoreSheet) {
        CrewPromiseDetailInfoMoreBottomSheet(
            promiseName = uiState.promiseName,
            info = uiState.info,
            verificationCount = uiState.verifications.size,
            onClickMenu = {
                showMoreSheet = false
                onClickMoreMenu(it)
            },
            onDismiss = { showMoreSheet = false },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        CrewPromiseDetailTopbar(
            onClickBack = onClickBack,
            onClickMore = { showMoreSheet = true },
            isMe = uiState.isMine,
        )

        // 달성 요약과 탭은 스크롤되지 않는 고정 영역이다
        Column(
            modifier = Modifier.padding(horizontal = HorizontalPadding),
        ) {
            CrewPromiseDetailInfoCard(
                crewName = uiState.crewName,
                promiseName = uiState.promiseName,
                achievementRate = uiState.achievementRate,
                verifiedCount = uiState.verifiedCount,
                streakDays = uiState.streakDays,
                goalCount = uiState.goalCount,
            )

            Spacer(modifier = Modifier.height(20.dp))

            CrewPromiseDetailInfoTab(
                selectedTab = selectedTab,
                verificationCount = uiState.verifications.size,
                cheerCount = uiState.cheerTotalCount,
                onSelectTab = { selectedTab = it },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedTab) {
            CrewPromiseDetailTab.INFO -> CrewPromiseDetailInfoTabInfoContent(
                info = uiState.info,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = HorizontalPadding, vertical = 12.dp),
            )

            CrewPromiseDetailTab.VERIFICATION -> CrewPromiseDetailInfoTabVerificationContent(
                verifications = uiState.verifications,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = HorizontalPadding),
            )

            CrewPromiseDetailTab.CHEER -> CrewPromiseDetailInfoTabCheerContent(
                cheers = uiState.cheers,
                // 비어 있으면 인증 내역 탭처럼 남은 영역의 가운데에 빈 상태를 보인다
                modifier = (
                    if (uiState.cheerTotalCount == 0) {
                        Modifier.weight(1f)
                    } else {
                        Modifier.verticalScroll(rememberScrollState())
                    }
                    ).padding(horizontal = HorizontalPadding),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseDetailScreenPreview() {
    ProovTheme {
        CrewPromiseDetailScreen(
            uiState = CrewPromiseDetailUiState(
                crewName = "푸루루루부",
                promiseName = "매일 30분 독서",
                achievementRate = 60,
                verifiedCount = 12,
                streakDays = 5,
                goalCount = 20,
                isMine = true,
                info = CrewPromiseDetailInfoUiModel.fake(),
                verifications = CrewPromiseDetailVerificationUiModel.fakes(),
                cheers = CrewCheerType.entries.associateWith { 3 }.toImmutableMap(),
            ),
            onClickBack = {},
            onClickMoreMenu = {},
        )
    }
}
