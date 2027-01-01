package com.proov.proov.presentation.crew.impl.detail

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.domain.crew.model.CrewPromises
import com.proov.proov.domain.crew.model.CrewRole
import com.proov.proov.domain.crew.model.CrewTodayVerification
import com.proov.proov.domain.promise.cheer.model.CheerException
import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.presentation.crew.impl.FakeCrewRepository
import com.proov.proov.presentation.crew.impl.crewDetail
import com.proov.proov.presentation.crew.impl.crewPromise
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
import com.proov.proov.presentation.crew.impl.promise.FakeCheerRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_cheer_error_already_sent_today
import proov.presentation.crew.impl.generated.resources.crew_cheer_error_crew_ended
import proov.presentation.crew.impl.generated.resources.crew_cheer_error_failed
import proov.presentation.crew.impl.generated.resources.crew_detail_end_failed
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_error_ended
import proov.presentation.crew.impl.generated.resources.crew_detail_leave_failed
import proov.presentation.crew.impl.generated.resources.crew_error_network
import proov.presentation.crew.impl.generated.resources.crew_invite_code_error_ended
import proov.presentation.crew.impl.generated.resources.crew_invite_reissued
import proov.presentation.crew.impl.generated.resources.crew_promise_error_deleted
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class CrewDetailViewModelTest {
    private val repository = FakeCrewRepository().apply {
        myPromises = Result.success(CrewPromises(listOf(crewPromise("M1")), promiseCount = 1))
        friendPromises = Result.success(
            CrewPromises(listOf(crewPromise("F1"), crewPromise("F2", cheeredToday = true)), promiseCount = 2),
        )
    }

    private val cheerRepository = FakeCheerRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun loadedViewModel() =
        CrewDetailViewModel(crewId = "G1", crewRepository = repository, cheerRepository = cheerRepository).apply {
            loadDetail()
        }

    @Test
    fun `불러오면 모임 정보와 탭별 공약과 서버 개수를 채운다`() {
        val state = loadedViewModel().uiState.value

        assertEquals("매일 한 걸음", state.crewName)
        assertEquals(2, state.memberCount)
        assertEquals(mapOf(CrewDetailPromiseFilter.MINE to 1, CrewDetailPromiseFilter.FRIEND to 2), state.promiseCounts)
        assertEquals(listOf("M1"), state.promises.map { it.promiseId })
    }

    @Test
    fun `오늘의 인증 내역은 사진이 있는 인증만 보여 준다`() {
        repository.todayVerifications = Result.success(
            listOf(
                todayVerification("V1", photoUrl = "https://proov.test/v1.jpg"),
                todayVerification("V2", photoUrl = null),
                todayVerification("V3", photoUrl = " "),
            ),
        )

        val state = loadedViewModel().uiState.value

        assertEquals(listOf("V1"), state.todayHistories.map { it.verificationId })
    }

    @Test
    fun `친구의 공약 필터를 고르면 친구 공약과 응원 여부를 보여 준다`() {
        val viewModel = loadedViewModel()

        viewModel.selectFilter(CrewDetailPromiseFilter.FRIEND)

        val promises = viewModel.uiState.value.promises
        assertEquals(listOf("F1", "F2"), promises.map { it.promiseId })
        assertEquals(listOf(false, true), promises.map { it.isCheeredToday })
    }

    @Test
    fun `모임장은 종료만하고 일반 멤버는 나가기만 메뉴에 보인다`() {
        assertEquals(
            listOf(CrewShareMenuItem.MEMBER_MANAGE, CrewShareMenuItem.END_CREW),
            loadedViewModel().uiState.value.shareMenuItems.toList(),
        )

        repository.detail = Result.success(crewDetail(myRole = CrewRole.MEMBER))
        assertEquals(
            listOf(CrewShareMenuItem.MEMBER_MANAGE, CrewShareMenuItem.LEAVE_CREW),
            loadedViewModel().uiState.value.shareMenuItems.toList(),
        )
    }

    @Test
    fun `공약 목록만 실패하면 그 탭은 이전 값을 두고 나머지를 채운다`() {
        val viewModel = loadedViewModel()
        repository.friendPromises = Result.failure(ProovException.NetworkUnavailable())
        repository.myPromises = Result.success(CrewPromises(emptyList(), promiseCount = 0))

        viewModel.loadDetail()

        val state = viewModel.uiState.value
        assertEquals(mapOf(CrewDetailPromiseFilter.MINE to 0, CrewDetailPromiseFilter.FRIEND to 2), state.promiseCounts)
    }

    @Test
    fun `참여자가 아니면 상세를 닫는다`() = runTest {
        repository.todayVerifications = Result.failure(CrewException.NotFound())

        val viewModel = loadedViewModel()

        assertEquals(CrewDetailSideEffect.CloseAsNotMember, viewModel.sideEffect.first())
        assertEquals("", viewModel.uiState.value.crewName)
    }

    @Test
    fun `로드와 시트 요청이 모두 참여자가 아니면 상세를 한 번만 닫는다`() = runTest {
        repository.detail = Result.failure(CrewException.NotFound())
        repository.inviteCode = Result.failure(CrewException.NotFound())
        val effects = mutableListOf<CrewDetailSideEffect>()
        val viewModel =
            CrewDetailViewModel(crewId = "G1", crewRepository = repository, cheerRepository = cheerRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.sideEffect.toList(effects) }

        viewModel.loadDetail()
        viewModel.openInviteSheet()

        assertEquals(listOf<CrewDetailSideEffect>(CrewDetailSideEffect.CloseAsNotMember), effects)
    }

    @Test
    fun `응원하지 않은 친구 공약만 응원 바텀시트를 연다`() {
        val viewModel = loadedViewModel()

        viewModel.openCheerBottomSheet(promiseId = "F2")
        assertFalse(viewModel.uiState.value.isCheerBottomSheetVisible)

        viewModel.openCheerBottomSheet(promiseId = "F1")
        val state = viewModel.uiState.value
        assertTrue(state.isCheerBottomSheetVisible)
        assertEquals("F1", state.cheerTargetPromise?.promiseId)
        assertNull(state.selectedCheerType)
    }

    @Test
    fun `응원을 고르고 바텀시트를 닫으면 고른 응원도 지운다`() {
        val viewModel = loadedViewModel()
        viewModel.openCheerBottomSheet(promiseId = "F1")
        viewModel.selectCheer(CrewCheerType.GREAT)
        assertEquals(CrewCheerType.GREAT, viewModel.uiState.value.selectedCheerType)

        viewModel.dismissCheerBottomSheet()

        assertFalse(viewModel.uiState.value.isCheerBottomSheetVisible)
        assertNull(viewModel.uiState.value.selectedCheerType)
    }

    @Test
    fun `초대 코드를 받아 온 뒤 초대 바텀시트를 연다`() {
        val viewModel = loadedViewModel()

        viewModel.openInviteSheet()
        assertEquals("K7QX2M9P", viewModel.uiState.value.inviteCode)

        viewModel.dismissInviteSheet()
        assertNull(viewModel.uiState.value.inviteCode)
    }

    @Test
    fun `모임장이 재발급하면 열린 시트의 코드를 바꾸고 시트 안에 알린다`() {
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()

        val state = viewModel.uiState.value
        assertEquals("N3WC0D3X", state.inviteCode)
        assertEquals(Res.string.crew_invite_reissued, state.inviteSheetMessage?.message)
    }

    @Test
    fun `모임장이 아니면 재발급을 요청하지 않는다`() {
        repository.detail = Result.success(crewDetail(myRole = CrewRole.MEMBER))
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()

        assertEquals(0, repository.reissueCount)
        assertEquals("K7QX2M9P", viewModel.uiState.value.inviteCode)
    }

    @Test
    fun `재발급 응답 전에 시트를 닫으면 시트를 다시 열지 않는다`() {
        val gate = CompletableDeferred<Unit>()
        repository.reissueGate = gate
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()
        viewModel.reissueInviteCode()
        viewModel.dismissInviteSheet()
        gate.complete(Unit)

        assertEquals(1, repository.reissueCount)
        assertNull(viewModel.uiState.value.inviteCode)
        assertNull(viewModel.uiState.value.inviteSheetMessage)
    }

    @Test
    fun `종료된 모임이면 코드를 두고 시트 안에 안내한다`() {
        repository.reissued = Result.failure(CrewException.Ended())
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()

        val state = viewModel.uiState.value
        assertEquals("K7QX2M9P", state.inviteCode)
        assertEquals(Res.string.crew_invite_code_error_ended, state.inviteSheetMessage?.message)
    }

    @Test
    fun `재발급하다 참여자가 아니면 화면을 닫는다`() = runTest {
        repository.reissued = Result.failure(CrewException.NotFound())
        val viewModel = loadedViewModel().apply { openInviteSheet() }

        viewModel.reissueInviteCode()

        assertEquals(CrewDetailSideEffect.CloseAsNotMember, viewModel.sideEffect.first())
    }

    @Test
    fun `종료된 모임의 초대 코드는 시트를 열지 않고 안내한다`() = runTest {
        repository.inviteCode = Result.failure(CrewException.Ended())
        val viewModel = loadedViewModel()

        viewModel.openInviteSheet()

        assertEquals(
            CrewDetailSideEffect.ShowToast(Res.string.crew_invite_code_error_ended),
            viewModel.sideEffect.first()
        )
        assertNull(viewModel.uiState.value.inviteCode)
    }

    @Test
    fun `나가기 미리보기의 받은 응원 수로 바텀시트를 연다`() {
        val viewModel = loadedViewModel()

        viewModel.openLeaveSheet()

        val summary = viewModel.uiState.value.leaveSummary
        assertEquals(2, summary?.promiseCount)
        assertEquals(4, summary?.verificationCount)
        assertEquals(5, summary?.cheerCount)
    }

    @Test
    fun `응원을 보내면 바텀시트를 닫고 오늘 응원한 공약으로 바꾸고 스낵바를 띄운다`() = runTest {
        val viewModel = selectedViewModel()

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertEquals(listOf("F1" to CheerType.GREAT_JOB), cheerRepository.sentPromiseCheers)
        assertFalse(state.isCheerBottomSheetVisible)
        assertTrue(state.friendPromise("F1").isCheeredToday)
        assertEquals(CrewDetailSideEffect.ShowCheerSentSnackbar(CrewCheerType.GREAT), viewModel.sideEffect.first())
    }

    @Test
    fun `보내는 중에 다시 누르면 한 번만 보낸다`() {
        cheerRepository.sendGate = CompletableDeferred()
        val viewModel = selectedViewModel()

        viewModel.sendCheer()
        viewModel.sendCheer()

        assertEquals(1, cheerRepository.sentPromiseCheers.size)
    }

    @Test
    fun `오늘 이미 응원했으면 응원한 공약으로 바꾸고 안내한다`() = runTest {
        cheerRepository.sent = Result.failure(CheerException.AlreadySent())
        val viewModel = selectedViewModel()

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertFalse(state.isCheerBottomSheetVisible)
        assertTrue(state.friendPromise("F1").isCheeredToday)
        assertEquals(
            CrewDetailSideEffect.ShowToast(Res.string.crew_cheer_error_already_sent_today),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `응원할 공약이 사라졌으면 안내하고 상세를 다시 불러온다`() = runTest {
        cheerRepository.sent = Result.failure(CheerException.TargetNotFound())
        val viewModel = selectedViewModel()
        repository.friendPromises = Result.success(CrewPromises(listOf(crewPromise("F2")), promiseCount = 1))

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertFalse(state.isCheerBottomSheetVisible)
        assertEquals(listOf("F2"), state.promisesByFilter[CrewDetailPromiseFilter.FRIEND]?.map { it.promiseId })
        assertEquals(
            CrewDetailSideEffect.ShowToast(Res.string.crew_promise_error_deleted),
            viewModel.sideEffect.first()
        )
    }

    @Test
    fun `응원하다 모임 참여자가 아니면 상세를 닫는다`() = runTest {
        cheerRepository.sent = Result.failure(CheerException.NotMember())
        val viewModel = selectedViewModel()

        viewModel.sendCheer()

        assertEquals(CrewDetailSideEffect.CloseAsNotMember, viewModel.sideEffect.first())
    }

    @Test
    fun `종료된 모임이면 바텀시트를 닫고 안내한다`() = runTest {
        cheerRepository.sent = Result.failure(CheerException.CrewEnded())
        val viewModel = selectedViewModel()

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertFalse(state.isCheerBottomSheetVisible)
        assertFalse(state.friendPromise("F1").isCheeredToday)
        assertEquals(
            CrewDetailSideEffect.ShowToast(Res.string.crew_cheer_error_crew_ended),
            viewModel.sideEffect.first()
        )
    }

    @Test
    fun `알 수 없는 실패는 고른 응원을 둔 채 안내하고 오프라인이면 네트워크 문구를 쓴다`() = runTest {
        cheerRepository.sent = Result.failure(ProovException.Api(500, "INTERNAL_SERVER_ERROR", null))
        val viewModel = selectedViewModel()

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertTrue(state.isCheerBottomSheetVisible)
        assertEquals(CrewCheerType.GREAT, state.selectedCheerType)
        assertEquals(CrewDetailSideEffect.ShowToast(Res.string.crew_cheer_error_failed), viewModel.sideEffect.first())

        cheerRepository.sent = Result.failure(ProovException.NetworkUnavailable())
        viewModel.sendCheer()

        assertEquals(CrewDetailSideEffect.ShowToast(Res.string.crew_error_network), viewModel.sideEffect.first())
    }

    @Test
    fun `보내는 중에 다른 공약의 바텀시트를 열면 그 바텀시트는 두고 바로 보낼 수 있다`() {
        repository.friendPromises = Result.success(
            CrewPromises(listOf(crewPromise("F1"), crewPromise("F3")), promiseCount = 2),
        )
        val gate = CompletableDeferred<Unit>()
        cheerRepository.sendGate = gate
        val viewModel = selectedViewModel()
        viewModel.sendCheer()

        viewModel.dismissCheerBottomSheet()
        viewModel.openCheerBottomSheet(promiseId = "F3")
        viewModel.selectCheer(CrewCheerType.FIGHTING)
        viewModel.sendCheer()
        gate.complete(Unit)

        assertEquals(
            listOf("F1" to CheerType.GREAT_JOB, "F3" to CheerType.CHEER_UP),
            cheerRepository.sentPromiseCheers,
        )
        val state = viewModel.uiState.value
        assertTrue(state.friendPromise("F1").isCheeredToday)
        assertTrue(state.friendPromise("F3").isCheeredToday)
        assertFalse(state.isCheerBottomSheetVisible)
    }

    @Test
    fun `앞선 응원의 결과는 그새 연 다른 공약의 바텀시트를 닫지 않는다`() {
        repository.friendPromises = Result.success(
            CrewPromises(listOf(crewPromise("F1"), crewPromise("F3")), promiseCount = 2),
        )
        val gate = CompletableDeferred<Unit>()
        cheerRepository.sendGate = gate
        val viewModel = selectedViewModel()
        viewModel.sendCheer()

        viewModel.dismissCheerBottomSheet()
        viewModel.openCheerBottomSheet(promiseId = "F3")
        gate.complete(Unit)

        val state = viewModel.uiState.value
        assertEquals("F3", state.cheerTargetPromise?.promiseId)
        assertTrue(state.friendPromise("F1").isCheeredToday)
    }

    @Test
    fun `보내는 중에 바텀시트를 닫고 같은 공약을 다시 열어도 한 번만 보낸다`() {
        cheerRepository.sendGate = CompletableDeferred()
        val viewModel = selectedViewModel()
        viewModel.sendCheer()

        viewModel.dismissCheerBottomSheet()
        viewModel.openCheerBottomSheet(promiseId = "F1")
        viewModel.selectCheer(CrewCheerType.FIGHTING)
        viewModel.sendCheer()

        assertEquals(listOf("F1" to CheerType.GREAT_JOB), cheerRepository.sentPromiseCheers)
    }

    private fun selectedViewModel() = loadedViewModel().apply {
        openCheerBottomSheet(promiseId = "F1")
        selectCheer(CrewCheerType.GREAT)
    }

    private fun CrewDetailUiState.friendPromise(
        promiseId: String,
    ) = promisesByFilter.getValue(CrewDetailPromiseFilter.FRIEND).first { it.promiseId == promiseId }

    @Test
    fun `진행 중인 공약만 고르면 두 탭 모두 종료된 공약을 숨기고 탭 개수는 그대로 둔다`() {
        repository.myPromises = Result.success(
            CrewPromises(listOf(crewPromise("M1"), crewPromise("M2", isEnded = true)), promiseCount = 2),
        )
        repository.friendPromises = Result.success(
            CrewPromises(listOf(crewPromise("F1", isEnded = true)), promiseCount = 1),
        )
        val viewModel = loadedViewModel()

        viewModel.toggleOngoingOnly(true)

        assertEquals(listOf("M1"), viewModel.uiState.value.promises.map { it.promiseId })
        viewModel.selectFilter(CrewDetailPromiseFilter.FRIEND)
        assertTrue(viewModel.uiState.value.promises.isEmpty())
        assertEquals(
            mapOf(CrewDetailPromiseFilter.MINE to 2, CrewDetailPromiseFilter.FRIEND to 1),
            viewModel.uiState.value.promiseCounts,
        )

        viewModel.toggleOngoingOnly(false)
        assertEquals(listOf("F1"), viewModel.uiState.value.promises.map { it.promiseId })
    }

    @Test
    fun `모임을 종료하면 모임 탭으로 돌아간다`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.endCrew()

        assertEquals(1, repository.endCount)
        assertEquals(CrewDetailSideEffect.NavigateToCrewList, viewModel.sideEffect.first())
    }

    @Test
    fun `종료 요청 중에는 다시 보내지 않는다`() {
        repository.manageGate = CompletableDeferred()
        val viewModel = loadedViewModel()

        viewModel.endCrew()
        viewModel.endCrew()

        assertEquals(1, repository.endCount)
    }

    @Test
    fun `모임 종료에 실패하면 화면에 남아 안내하고 오프라인이면 네트워크 문구를 쓴다`() = runTest {
        repository.ended = Result.failure(IllegalStateException())
        val viewModel = loadedViewModel()

        viewModel.endCrew()
        assertEquals(CrewDetailSideEffect.ShowToast(Res.string.crew_detail_end_failed), viewModel.sideEffect.first())

        repository.ended = Result.failure(CrewException.Ended())
        viewModel.endCrew()
        assertEquals(CrewDetailSideEffect.ShowToast(Res.string.crew_detail_end_failed), viewModel.sideEffect.first())

        repository.ended = Result.failure(ProovException.NetworkUnavailable())
        viewModel.endCrew()
        assertEquals(CrewDetailSideEffect.ShowToast(Res.string.crew_error_network), viewModel.sideEffect.first())
    }

    @Test
    fun `모임을 나가면 바텀시트를 닫고 모임 탭으로 돌아간다`() = runTest {
        val viewModel = loadedViewModel()
        viewModel.openLeaveSheet()

        viewModel.leaveCrew()

        assertNull(viewModel.uiState.value.leaveSummary)
        assertEquals(1, repository.leaveCount)
        assertEquals(CrewDetailSideEffect.NavigateToCrewList, viewModel.sideEffect.first())
    }

    @Test
    fun `종료된 모임에서 나가려 하면 안내하고 그 외 실패는 나가기 실패를 안내한다`() = runTest {
        val viewModel = loadedViewModel()

        repository.left = Result.failure(CrewException.Ended())
        viewModel.leaveCrew()
        assertEquals(
            CrewDetailSideEffect.ShowToast(Res.string.crew_detail_leave_error_ended),
            viewModel.sideEffect.first(),
        )

        repository.left = Result.failure(IllegalStateException())
        viewModel.leaveCrew()
        assertEquals(CrewDetailSideEffect.ShowToast(Res.string.crew_detail_leave_failed), viewModel.sideEffect.first())
    }

    @Test
    fun `나가다 참여자가 아니면 상세를 닫는다`() = runTest {
        repository.left = Result.failure(CrewException.NotFound())
        val viewModel = loadedViewModel()

        viewModel.leaveCrew()

        assertEquals(CrewDetailSideEffect.CloseAsNotMember, viewModel.sideEffect.first())
    }

    @Test
    fun `종료 요청 중에는 관리 중으로 두고 끝나면 해제한다`() {
        repository.manageGate = CompletableDeferred()
        repository.ended = Result.failure(IllegalStateException())
        val viewModel = loadedViewModel()

        viewModel.endCrew()
        assertTrue(viewModel.uiState.value.isManaging)

        repository.manageGate?.complete(Unit)
        assertFalse(viewModel.uiState.value.isManaging)
    }
}

private fun todayVerification(
    verificationId: String,
    photoUrl: String?,
) = CrewTodayVerification(
    verificationId = verificationId,
    promiseId = "P1",
    promiseTitle = "아침 산책",
    authorNickname = "프루브",
    content = "오늘도 인증",
    recordedAt = Instant.fromEpochMilliseconds(0),
    photoUrl = photoUrl,
)
