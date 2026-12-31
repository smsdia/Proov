package com.proov.proov.presentation.crew.impl.promise.detail

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.core.model.paging.CursorPage
import com.proov.proov.domain.promise.cheer.model.CheerException
import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.domain.promise.cheer.model.ReceivedCheer
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.fixedClock
import com.proov.proov.presentation.crew.impl.model.CrewEndedDate
import com.proov.proov.presentation.crew.impl.promise.FakeCheerRepository
import com.proov.proov.presentation.crew.impl.promise.FakePromiseRepository
import com.proov.proov.presentation.crew.impl.promise.FakeVerificationRepository
import com.proov.proov.presentation.crew.impl.promise.detail.model.CrewReceivedCheerUiModel
import com.proov.proov.presentation.crew.impl.promise.detail.reminder.CrewPromiseReminderStore
import com.proov.proov.presentation.crew.impl.promise.promiseSummary
import com.proov.proov.presentation.crew.impl.promise.record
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
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_error_network
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_delete_completed
import proov.presentation.crew.impl.generated.resources.crew_promise_detail_delete_failed
import proov.presentation.crew.impl.generated.resources.crew_promise_error_deleted
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewPromiseDetailViewModelTest {
    private val promiseRepository = FakePromiseRepository()
    private val verificationRepository = FakeVerificationRepository()
    private val cheerRepository = FakeCheerRepository()

    @BeforeTest
    fun setUp() {
        // init에서 viewModelScope로 알림 시간을 구독하므로 Main 디스패처를 테스트용으로 바꾼다
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `불러오기 전에는 요약과 상세 정보가 없어 더보기를 켜지 않는다`() {
        val state = createViewModel(promiseId = "P1").uiState.value

        assertNull(state.summary)
        assertNull(state.info)
        assertFalse(state.canOpenMore)
    }

    @Test
    fun `불러오면 요약과 상세 정보를 채우고 내 공약이면 더보기를 켠다`() {
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadPromise()

        val state = viewModel.uiState.value
        val summary = assertNotNull(state.summary)
        assertEquals("책 읽기", summary.promiseName)
        assertEquals(14, summary.progress?.achievementRate)
        assertEquals(28, summary.progress?.goalCount)
        assertNull(summary.endedDate)
        assertEquals(1, state.info?.thisWeekAchievedDays)
        assertTrue(state.canOpenMore)
    }

    @Test
    fun `종료된 공약은 달성 현황 대신 종료일을 보여 준다`() {
        promiseRepository.summary = Result.success(promiseSummary(isEnded = true, endsOn = LocalDate(2026, 8, 31)))
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadPromise()

        val summary = assertNotNull(viewModel.uiState.value.summary)
        assertNull(summary.progress)
        assertEquals(CrewEndedDate(year = null, month = 8, day = 31), summary.endedDate)
    }

    @Test
    fun `상세 정보만 실패하면 요약은 채우고 한 번만 안내한다`() = runTest {
        promiseRepository.detail = Result.failure(ProovException.NetworkUnavailable())
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadPromise()

        assertEquals(CrewPromiseDetailSideEffect.ShowToast(Res.string.crew_error_network), viewModel.sideEffect.first())
        assertNotNull(viewModel.uiState.value.summary)
        assertNull(viewModel.uiState.value.info)
    }

    @Test
    fun `다시 불러오다 실패하면 받았던 값을 그대로 둔다`() {
        val viewModel = createViewModel(promiseId = "P1")
        viewModel.loadPromise()
        promiseRepository.summary = Result.failure(ProovException.NetworkUnavailable())
        promiseRepository.detail = Result.failure(ProovException.NetworkUnavailable())

        viewModel.loadPromise()

        assertNotNull(viewModel.uiState.value.summary)
        assertNotNull(viewModel.uiState.value.info)
    }

    @Test
    fun `요약을 불러올 때 공약이 사라졌으면 닫는다`() = runTest {
        promiseRepository.summary = Result.failure(PromiseException.PromiseNotFound())
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadPromise()

        assertEquals(
            CrewPromiseDetailSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `인증 내역 응답의 작성자와 전체 수를 채운다`() {
        verificationRepository.authorNickname = "달리는 판다"
        verificationRepository.verificationCount = 12
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadVerifications()

        assertEquals("달리는 판다", viewModel.uiState.value.ownerNickname)
        assertEquals(12, viewModel.uiState.value.verificationCount)
    }

    @Test
    fun `받은 응원은 서버 순서대로 채우고 탭 개수는 횟수의 합이다`() {
        cheerRepository.received = Result.success(
            listOf(ReceivedCheer(CheerType.CHEER_UP, 3), ReceivedCheer(CheerType.GREAT_JOB, 2)),
        )
        val gate = CompletableDeferred<Unit>()
        cheerRepository.receivedGate = gate
        val viewModel = createViewModel(promiseId = "P1")
        assertTrue(viewModel.uiState.value.isLoadingCheers)

        viewModel.loadCheers()
        assertTrue(viewModel.uiState.value.isLoadingCheers)
        assertEquals(0, viewModel.uiState.value.cheerTotalCount)
        gate.complete(Unit)

        val state = viewModel.uiState.value
        assertEquals<List<CrewReceivedCheerUiModel>>(
            listOf(
                CrewReceivedCheerUiModel(CrewCheerType.FIGHTING, 3),
                CrewReceivedCheerUiModel(CrewCheerType.GREAT, 2),
            ),
            state.cheers,
        )
        assertEquals(5, state.cheerTotalCount)
        assertFalse(state.isLoadingCheers)
    }

    @Test
    fun `받은 응원을 못 받으면 안내 없이 이전 값을 둔다`() = runTest {
        cheerRepository.received = Result.success(listOf(ReceivedCheer(CheerType.GREAT_JOB, 1)))
        val viewModel = createViewModel(promiseId = "P1")
        viewModel.loadCheers()
        val effects = mutableListOf<CrewPromiseDetailSideEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.sideEffect.toList(effects) }

        cheerRepository.received = Result.failure(ProovException.NetworkUnavailable())
        viewModel.loadCheers()

        assertEquals(1, viewModel.uiState.value.cheerTotalCount)
        assertEquals(emptyList(), effects)
    }

    @Test
    fun `처음 받은 응원을 못 받아도 받는 중을 끝내고 빈 목록을 보여 준다`() {
        cheerRepository.received = Result.failure(ProovException.NetworkUnavailable())
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadCheers()

        val state = viewModel.uiState.value
        assertFalse(state.isLoadingCheers)
        assertEquals(emptyList(), state.cheers)
    }

    @Test
    fun `받은 응원을 읽다 공약이 사라졌으면 안내하고 닫는다`() = runTest {
        cheerRepository.received = Result.failure(CheerException.TargetNotFound())
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadCheers()

        assertEquals(
            CrewPromiseDetailSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `저장소의 알림 시간이 바뀌면 상세 정보에 반영한다`() {
        val reminderStore = CrewPromiseReminderStore()
        reminderStore.save(LocalTime(hour = 8, minute = 0))
        val viewModel = createViewModel(promiseId = "P1", reminderStore = reminderStore)
        viewModel.loadPromise()
        assertEquals(LocalTime(hour = 8, minute = 0), viewModel.uiState.value.info?.reminderTime)

        reminderStore.save(null)

        assertEquals(null, viewModel.uiState.value.info?.reminderTime)
    }

    @Test
    fun `인증 내역은 첫 페이지를 받고 커서로 이어 붙이며 마지막 페이지 뒤에는 요청하지 않는다`() {
        verificationRepository.promiseVerifications = { cursor ->
            when (cursor) {
                null -> Result.success(CursorPage(listOf(record("V1"), record("V2")), nextCursor = "C2"))
                else -> Result.success(CursorPage(listOf(record("V2"), record("V3")), nextCursor = null))
            }
        }
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadVerifications()
        viewModel.loadMoreVerifications()
        viewModel.loadMoreVerifications()

        assertEquals(listOf("V1", "V2", "V3"), viewModel.uiState.value.verifications.map { it.verificationId })
        assertEquals(listOf<String?>(null, "C2"), verificationRepository.promiseVerificationRequests.map { it.second })
        assertFalse(viewModel.uiState.value.isLoadingMoreVerifications)
    }

    @Test
    fun `다시 불러오면 첫 페이지부터 바꾼다`() {
        var page = 0
        verificationRepository.promiseVerifications = {
            page++
            Result.success(CursorPage(listOf(record("V$page")), nextCursor = null))
        }
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadVerifications()
        viewModel.loadVerifications()

        assertEquals(listOf("V2"), viewModel.uiState.value.verifications.map { it.verificationId })
    }

    @Test
    fun `다음 페이지를 못 받으면 목록을 두고 안내한다`() = runTest {
        verificationRepository.promiseVerifications = { cursor ->
            if (cursor == null) {
                Result.success(CursorPage(listOf(record("V1")), nextCursor = "C2"))
            } else {
                Result.failure(ProovException.NetworkUnavailable())
            }
        }
        val viewModel = createViewModel(promiseId = "P1")
        viewModel.loadVerifications()

        viewModel.loadMoreVerifications()

        assertEquals(listOf("V1"), viewModel.uiState.value.verifications.map { it.verificationId })
        assertFalse(viewModel.uiState.value.isLoadingMoreVerifications)
        assertIs<CrewPromiseDetailSideEffect.ShowToast>(viewModel.sideEffect.first())
    }

    @Test
    fun `공약이 사라졌으면 안내하고 닫는다`() = runTest {
        verificationRepository.promiseVerifications = { Result.failure(PromiseException.PromiseNotFound()) }
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.loadVerifications()

        assertEquals(
            CrewPromiseDetailSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `삭제 미리보기를 받은 뒤 삭제 시트를 연다`() {
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.openDeleteSheet()

        val preview = viewModel.uiState.value.deletePreview
        assertEquals(CrewPromiseDeletePreviewUiModel(promiseName = "아침 달리기", verificationCount = 2), preview)
    }

    @Test
    fun `삭제하면 완료 안내와 함께 화면을 닫는다`() = runTest {
        val viewModel = createViewModel(promiseId = "P1")
        viewModel.openDeleteSheet()

        viewModel.deletePromise()

        assertEquals(1, promiseRepository.deleteCount)
        assertEquals(
            CrewPromiseDetailSideEffect.CloseWithToast(Res.string.crew_promise_detail_delete_completed),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `삭제에 실패하면 시트를 닫고 실패를 안내한다`() = runTest {
        promiseRepository.deleted = Result.failure(ProovException.Unknown(status = 500))
        val viewModel = createViewModel(promiseId = "P1")
        viewModel.openDeleteSheet()

        viewModel.deletePromise()

        assertNull(viewModel.uiState.value.deletePreview)
        assertEquals(
            CrewPromiseDetailSideEffect.ShowToast(Res.string.crew_promise_detail_delete_failed),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `남의 공약을 지우려 하면 참여자가 아닌 것으로 보고 닫는다`() = runTest {
        promiseRepository.deletionPreview = Result.failure(PromiseException.NotMember())
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.openDeleteSheet()

        assertEquals(CrewPromiseDetailSideEffect.CloseAsNotMember, viewModel.sideEffect.first())
    }

    private fun createViewModel(
        promiseId: String,
        reminderStore: CrewPromiseReminderStore = CrewPromiseReminderStore(),
    ) = CrewPromiseDetailViewModel(
        promiseId = promiseId,
        reminderStore = reminderStore,
        promiseRepository = promiseRepository,
        verificationRepository = verificationRepository,
        cheerRepository = cheerRepository,
        clock = fixedClock,
    )

    @Test
    fun `삭제를 누르면 시트를 먼저 닫고 성공하면 화면을 떠날 때까지 삭제 중으로 둔다`() {
        promiseRepository.deleteGate = CompletableDeferred()
        val viewModel = createViewModel(promiseId = "P1")
        viewModel.openDeleteSheet()
        assertFalse(viewModel.uiState.value.isDeleting)

        viewModel.deletePromise()

        assertNull(viewModel.uiState.value.deletePreview)
        assertTrue(viewModel.uiState.value.isDeleting)
        promiseRepository.deleteGate?.complete(Unit)
        assertTrue(viewModel.uiState.value.isDeleting)
    }

    @Test
    fun `삭제에 실패하면 삭제 중을 해제한다`() {
        promiseRepository.deleted = Result.failure(IllegalStateException())
        val viewModel = createViewModel(promiseId = "P1")

        viewModel.deletePromise()

        assertFalse(viewModel.uiState.value.isDeleting)
    }
}
