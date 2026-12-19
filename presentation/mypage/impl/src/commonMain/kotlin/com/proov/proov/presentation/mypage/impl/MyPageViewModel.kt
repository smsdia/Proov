package com.proov.proov.presentation.mypage.impl

import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.mypage.impl.model.MyPageUserUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 마이페이지 화면의 내 정보를 관리하는 ViewModel. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class MyPageViewModel : ViewModel() {
    // TODO: 서버 연동 시 내 정보를 조회해 초기값을 만들고, 앱 버전은 플랫폼 빌드 정보에서 읽는다
    private val uiStateFlow = MutableStateFlow(
        MyPageUiState(user = MyPageUserUiModel.fake(), appVersion = "1.0.0"),
    )
    internal val uiState: StateFlow<MyPageUiState> = uiStateFlow.asStateFlow()
}
