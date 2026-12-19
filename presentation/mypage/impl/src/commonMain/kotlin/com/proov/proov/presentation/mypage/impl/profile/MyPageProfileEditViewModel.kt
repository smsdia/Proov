package com.proov.proov.presentation.mypage.impl.profile

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import com.proov.proov.presentation.mypage.impl.model.MyPageUserUiModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/** 프로필 수정 화면의 닉네임과 사진을 관리하고 저장하는 ViewModel. */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class MyPageProfileEditViewModel : ViewModel() {
    // TODO: 서버 연동 시 내 프로필을 조회해 초기값을 만든다
    private val uiStateFlow = MutableStateFlow(createUiState(MyPageUserUiModel.fake()))
    internal val uiState: StateFlow<MyPageProfileEditUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<MyPageProfileEditSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<MyPageProfileEditSideEffect> = sideEffectChannel.receiveAsFlow()

    /** 앨범에서 고르거나 카메라로 찍은 사진 [uri]를 프로필 사진으로 정한다. */
    internal fun changeImage(
        uri: String,
    ) {
        uiStateFlow.update { it.copy(profileImage = uri) }
    }

    /** 사진을 지워 기본 마스코트로 되돌린다. */
    internal fun clearImage() {
        uiStateFlow.update { it.copy(profileImage = null) }
    }

    /**
     * 프로필을 저장한다. 닉네임이 규칙에 맞지 않으면 무시하고, 바꾼 닉네임이 이미 쓰이고 있으면 중복 오류를 띄운다.
     * 지금 쓰는 닉네임은 중복 검사 없이 그대로 저장한다.
     */
    internal fun saveProfile() {
        val state = uiStateFlow.value
        if (state.nicknameError != null) return
        val nickname = state.normalizedNickname
        // TODO: 서버 연동 시 닉네임 중복 검사와 프로필 수정 API를 호출하고 실패를 처리
        if (nickname != state.savedNickname && nickname in MyPageUserUiModel.fakeTakenNicknames()) {
            uiStateFlow.update { it.copy(duplicatedNickname = nickname) }
            return
        }
        sideEffectChannel.trySend(MyPageProfileEditSideEffect.ProfileSaved)
    }

    private fun createUiState(
        user: MyPageUserUiModel,
    ) = MyPageProfileEditUiState(
        nickname = TextFieldState(initialText = user.nickname),
        profileImage = user.profileImageUrl,
        savedNickname = user.nickname,
    )
}
