package com.proov.proov.presentation.mypage.impl.profile

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proov.proov.domain.user.model.UserException
import com.proov.proov.domain.user.repository.UserRepository
import com.proov.proov.presentation.mypage.impl.model.toMyPageErrorMessage
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_nickname_invalid
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_save_failed

/**
 * 프로필 수정 화면의 닉네임과 사진을 관리하고 저장하는 ViewModel. 사진은 화면에서만 바꾸고 서버에는 닉네임만 보낸다.
 * TODO: 사진 업로드 API와 프로필 사진 수정(서버 PR #48)이 배포되면 고른 사진도 저장한다
 */
@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class MyPageProfileEditViewModel(private val userRepository: UserRepository) : ViewModel() {
    private val uiStateFlow = MutableStateFlow(MyPageProfileEditUiState())
    internal val uiState: StateFlow<MyPageProfileEditUiState> = uiStateFlow.asStateFlow()

    private val sideEffectChannel = Channel<MyPageProfileEditSideEffect>(Channel.BUFFERED)
    internal val sideEffect: Flow<MyPageProfileEditSideEffect> = sideEffectChannel.receiveAsFlow()

    private var saveJob: Job? = null

    init {
        load()
    }

    /** 내 닉네임을 한 번 불러와 입력을 채운다. 고치는 중인 입력을 덮지 않도록 다시 불러오지 않는다. 실패하면 화면을 닫는다. */
    private fun load() {
        viewModelScope.launch {
            userRepository.getMyProfile()
                .onSuccess { profile ->
                    val nickname = uiStateFlow.value.nickname
                    // 받기 전에 입력을 시작했으면 그 입력을 지키고 비어 있을 때만 채운다
                    if (nickname.text.isEmpty()) nickname.setTextAndPlaceCursorAtEnd(profile.nickname)
                    uiStateFlow.update { it.copy(savedNickname = profile.nickname, isLoaded = true) }
                }
                .onFailure {
                    sideEffectChannel.send(MyPageProfileEditSideEffect.CloseWithToast(it.toMyPageErrorMessage()))
                }
        }
    }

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
     * 프로필을 저장한다. 닉네임이 바뀌었으면 서버에 보내고, 그대로면 요청 없이 끝낸다.
     * 다른 회원이 쓰는 닉네임이면 입력 아래에 중복 오류를 띄우고, 그 외 실패는 입력을 둔 채 안내한다.
     * 받기 전이거나 닉네임이 규칙에 맞지 않거나 요청 중이면 무시한다.
     */
    internal fun saveProfile() {
        val state = uiStateFlow.value
        if (!state.isLoaded || state.nicknameError != null || saveJob?.isActive == true) return
        val nickname = state.normalizedNickname
        if (nickname == state.savedNickname) {
            sideEffectChannel.trySend(MyPageProfileEditSideEffect.ProfileSaved)
            return
        }
        uiStateFlow.update { it.copy(isSaving = true) }
        saveJob = viewModelScope.launch {
            userRepository.updateNickname(nickname)
                .onSuccess { profile ->
                    uiStateFlow.update { it.copy(savedNickname = profile.nickname) }
                    sideEffectChannel.send(MyPageProfileEditSideEffect.ProfileSaved)
                }
                .onFailure { error ->
                    uiStateFlow.update { it.copy(isSaving = false) }
                    when (error) {
                        is UserException.NicknameTaken -> uiStateFlow.update { it.copy(duplicatedNickname = nickname) }
                        is UserException.InvalidNickname -> sideEffectChannel.send(
                            MyPageProfileEditSideEffect.ShowToast(Res.string.mypage_profile_edit_nickname_invalid),
                        )
                        else -> sideEffectChannel.send(
                            MyPageProfileEditSideEffect.ShowToast(
                                error.toMyPageErrorMessage(Res.string.mypage_profile_edit_save_failed),
                            ),
                        )
                    }
                }
        }
    }
}
