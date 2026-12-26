package com.proov.proov.presentation.crew.impl.detail

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.crew.model.CrewException
import com.proov.proov.domain.crew.model.CrewPromises
import com.proov.proov.domain.crew.model.CrewRole
import com.proov.proov.presentation.crew.impl.FakeCrewRepository
import com.proov.proov.presentation.crew.impl.crewDetail
import com.proov.proov.presentation.crew.impl.crewPromise
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.detail.model.CrewDetailPromiseFilter
import com.proov.proov.presentation.crew.impl.detail.model.CrewShareMenuItem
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
import proov.presentation.crew.impl.generated.resources.crew_invite_code_error_ended
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewDetailViewModelTest {
    private val repository = FakeCrewRepository().apply {
        myPromises = Result.success(CrewPromises(listOf(crewPromise("M1")), promiseCount = 1))
        friendPromises = Result.success(
            CrewPromises(listOf(crewPromise("F1"), crewPromise("F2", cheeredToday = true)), promiseCount = 2),
        )
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun loadedViewModel() = CrewDetailViewModel(crewId = "G1", crewRepository = repository).apply {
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
        val viewModel = CrewDetailViewModel(crewId = "G1", crewRepository = repository)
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
}
