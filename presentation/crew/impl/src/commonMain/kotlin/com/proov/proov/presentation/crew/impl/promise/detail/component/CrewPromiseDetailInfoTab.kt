package com.proov.proov.presentation.crew.impl.promise.detail.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.proov.proov.core.designsystem.component.tab.ProovSegmentedTab
import com.proov.proov.core.designsystem.theme.ProovTheme
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailTab
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

/** 상세 정보, 인증 내역, 받은 응원을 나누는 탭. 인증 내역과 받은 응원만 개수를 함께 표시한다. */
@Composable
internal fun CrewPromiseDetailInfoTab(
    selectedTab: CrewPromiseDetailTab,
    verificationCount: Int,
    cheerCount: Int,
    onSelectTab: (CrewPromiseDetailTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    ProovSegmentedTab(
        items = CrewPromiseDetailTab.entries.toImmutableList(),
        selected = selectedTab,
        onSelect = onSelectTab,
        label = { stringResource(it.label) },
        count = {
            when (it) {
                CrewPromiseDetailTab.INFO -> null
                CrewPromiseDetailTab.VERIFICATION -> verificationCount
                CrewPromiseDetailTab.CHEER -> cheerCount
            }
        },
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun CrewPromiseDetailInfoTabPreview() {
    ProovTheme {
        CrewPromiseDetailInfoTab(
            selectedTab = CrewPromiseDetailTab.INFO,
            verificationCount = 12,
            cheerCount = 5,
            onSelectTab = {},
        )
    }
}
