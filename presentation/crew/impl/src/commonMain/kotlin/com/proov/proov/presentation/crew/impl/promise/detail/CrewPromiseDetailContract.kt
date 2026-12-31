package com.proov.proov.presentation.crew.impl.promise.detail

import androidx.compose.runtime.Immutable
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailInfoUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailMoreMenu
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseDetailVerificationUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewPromiseSummaryUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewReceivedCheerUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource

/**
 * @property summary 상단 카드의 요약. 아직 받지 못했으면 `null`이고 카드를 스켈레톤으로 그린다.
 * @property info 상세 정보 탭과 더보기 시트의 설정. 아직 받지 못했으면 `null`이다.
 * @property ownerNickname 공약 주인의 닉네임. 인증 내역의 작성자로 보여 준다.
 * @property verificationCount 공약의 전체 인증 수. 인증 내역 탭 개수로 보여 준다.
 * @property verifications 지금까지 받은 인증 내역. 최신순이다.
 * @property isLoadingMoreVerifications 인증 내역의 다음 페이지를 받는 중인지 여부.
 * @property cheers 응원 종류별 받은 횟수. 최근에 받은 종류가 앞이며 받은 적 없는 종류는 없다.
 * @property isLoadingCheers 받은 응원을 받는 중인지 여부. 보여 줄 응원이 없을 때만 로딩 표시를 띄운다.
 * @property isDeleting 삭제 미리보기나 삭제를 요청 중인지 여부. 요청 중에는 로딩 오버레이를 띄운다.
 * @property deletePreview 삭제 바텀시트에 보여 줄, 함께 사라질 기록. 시트를 열 때 받아 오며 `null`이면 시트를 닫는다.
 */
@Immutable
internal data class CrewPromiseDetailUiState(
    val summary: CrewPromiseSummaryUiModel? = null,
    val info: CrewPromiseDetailInfoUiModel? = null,
    val ownerNickname: String = "",
    val verificationCount: Int = 0,
    val verifications: ImmutableList<CrewPromiseDetailVerificationUiModel> = persistentListOf(),
    val isLoadingMoreVerifications: Boolean = false,
    val cheers: ImmutableList<CrewReceivedCheerUiModel> = persistentListOf(),
    val isLoadingCheers: Boolean = false,
    val isDeleting: Boolean = false,
    val deletePreview: CrewPromiseDeletePreviewUiModel? = null,
) {
    /** 내 공약이고 설정을 받았을 때만 상단 더보기 메뉴를 연다. */
    val canOpenMore: Boolean
        get() = summary?.isMine == true && info != null

    /** 받은 응원의 전체 횟수. 받은 응원 탭의 개수 표시에 쓴다. */
    val cheerTotalCount: Int
        get() = cheers.sumOf { it.count }
}

/** 삭제 바텀시트가 그리는 값. [verificationCount]는 함께 사라질 인증 수다. */
@Immutable
internal data class CrewPromiseDeletePreviewUiModel(val promiseName: String, val verificationCount: Int)

/** 공약 상세 화면에서 Route로 올라가는 사용자 입력. */
internal sealed interface CrewPromiseDetailAction {
    data object BackClick : CrewPromiseDetailAction

    /** 더보기 바텀시트에서 [menu]를 골랐을 때. */
    data class MoreMenuClick(val menu: CrewPromiseDetailMoreMenu) : CrewPromiseDetailAction

    data object DeleteSheetDismiss : CrewPromiseDetailAction

    data object DeleteConfirm : CrewPromiseDetailAction

    /** 인증 내역 탭에서 [verificationId] 인증을 눌렀을 때. */
    data class VerificationClick(val verificationId: String) : CrewPromiseDetailAction

    /** 인증 내역 탭이 끝에 가까워졌을 때. */
    data object VerificationLoadMore : CrewPromiseDetailAction
}

/** 공약 상세 화면에 한 번만 전달하는 이벤트. */
internal sealed interface CrewPromiseDetailSideEffect {
    data class ShowToast(val message: StringResource) : CrewPromiseDetailSideEffect

    /** [message]를 토스트로 띄우고 화면을 닫는다. 삭제를 마쳤거나 공약이 이미 사라졌을 때 보낸다. */
    data class CloseWithToast(val message: StringResource) : CrewPromiseDetailSideEffect

    /** 더 이상 모임 참여자가 아니어서 안내 스낵바를 띄우고 화면을 닫는다. */
    data object CloseAsNotMember : CrewPromiseDetailSideEffect
}
