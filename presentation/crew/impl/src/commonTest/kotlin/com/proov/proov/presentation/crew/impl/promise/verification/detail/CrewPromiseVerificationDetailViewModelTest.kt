package com.proov.proov.presentation.crew.impl.promise.verification.detail

import com.proov.proov.core.model.exception.ProovException
import com.proov.proov.domain.promise.cheer.model.CheerException
import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.domain.promise.model.VerificationDetail
import com.proov.proov.presentation.crew.impl.detail.model.CrewCheerType
import com.proov.proov.presentation.crew.impl.promise.FakeCheerRepository
import com.proov.proov.presentation.crew.impl.promise.FakeVerificationRepository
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
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_cheer_error_already_sent
import proov.presentation.crew.impl.generated.resources.crew_cheer_error_crew_ended
import proov.presentation.crew.impl.generated.resources.crew_cheer_error_failed
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_error_deleted
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

private const val VERIFICATION_ID = "1"

@OptIn(ExperimentalCoroutinesApi::class)
class CrewPromiseVerificationDetailViewModelTest {
    private val repository = FakeVerificationRepository().apply { detail = Result.success(detail()) }
    private val cheerRepository = FakeCheerRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun detail(
        isMine: Boolean = false,
        cheered: Boolean = false,
    ) = VerificationDetail(
        verificationId = VERIFICATION_ID,
        promiseId = "P1",
        promiseTitle = "책 읽기",
        crewId = "G1",
        crewName = "매일 한 걸음",
        ownerNickname = "성실한 수달",
        isMine = isMine,
        content = "오늘은 책을 삼십 분 동안 읽었습니다.",
        photoUrl = null,
        recordedAt = Instant.parse("2026-12-12T09:00:00Z"),
        authorLocalDate = LocalDate(2026, 12, 12),
        cheers = mapOf(CheerType.CHEER_UP to 2, CheerType.GREAT_JOB to 1),
        cheered = cheered,
    )

    private fun loadedViewModel() = CrewPromiseVerificationDetailViewModel(
        verificationId = VERIFICATION_ID,
        verificationRepository = repository,
        cheerRepository = cheerRepository,
    ).apply { loadDetail() }

    @Test
    fun `불러오면 작성자, 작성자 날짜, 응원을 화면 순서대로 채운다`() {
        val detail = loadedViewModel().uiState.value.detail

        assertEquals("성실한 수달", detail.nickname)
        assertEquals(LocalDate(2026, 12, 12), detail.promiseDate)
        assertEquals("책 읽기", detail.promiseName)
        assertNull(detail.imageUrl)
        assertEquals(listOf(CrewCheerType.GREAT, CrewCheerType.FIGHTING), detail.cheers.keys.toList())
    }

    @Test
    fun `인증이 사라졌으면 안내하고 닫는다`() = runTest {
        repository.detail = Result.failure(PromiseException.VerificationNotFound())

        val viewModel = loadedViewModel()

        assertEquals(
            CrewPromiseVerificationDetailSideEffect.CloseWithToast(Res.string.crew_promise_verification_error_deleted),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `그 밖의 실패는 화면을 두고 안내한다`() = runTest {
        repository.detail = Result.failure(ProovException.NetworkUnavailable())

        val viewModel = loadedViewModel()

        assertIs<CrewPromiseVerificationDetailSideEffect.ShowToast>(viewModel.sideEffect.first())
    }

    @Test
    fun `응원 보내기를 누르면 고른 응원 없이 바텀시트를 연다`() {
        val viewModel = loadedViewModel()

        viewModel.openCheerBottomSheet()

        val state = viewModel.uiState.value
        assertTrue(state.isCheerBottomSheetVisible)
        assertNull(state.selectedCheerType)
    }

    @Test
    fun `내 인증이거나 이미 응원했으면 바텀시트를 열지 않는다`() {
        repository.detail = Result.success(detail(isMine = true))
        val mine = loadedViewModel()
        mine.openCheerBottomSheet()
        assertFalse(mine.uiState.value.isCheerBottomSheetVisible)

        repository.detail = Result.success(detail(cheered = true))
        val cheered = loadedViewModel()
        cheered.openCheerBottomSheet()
        assertFalse(cheered.uiState.value.isCheerBottomSheetVisible)
    }

    @Test
    fun `고른 응원이 없으면 보내지 않는다`() {
        val viewModel = loadedViewModel()
        viewModel.openCheerBottomSheet()

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertTrue(state.isCheerBottomSheetVisible)
        assertFalse(state.detail.isCheerSent)
    }

    @Test
    fun `응원을 보내면 받은 응원에 더하고 보낸 상태로 바꾸고 바텀시트를 닫는다`() {
        val viewModel = loadedViewModel()
        val before = viewModel.uiState.value.detail.cheers[CrewCheerType.ALMOST] ?: 0
        viewModel.openCheerBottomSheet()
        viewModel.selectCheer(CrewCheerType.ALMOST)

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertEquals(listOf(VERIFICATION_ID to CheerType.KEEP_GOING), cheerRepository.sentVerificationCheers)
        assertEquals(before + 1, state.detail.cheers[CrewCheerType.ALMOST])
        assertTrue(state.detail.isCheerSent)
        assertFalse(state.isCheerBottomSheetVisible)
        assertNull(state.selectedCheerType)
    }

    @Test
    fun `바텀시트를 닫으면 고른 응원도 지운다`() {
        val viewModel = loadedViewModel()
        viewModel.openCheerBottomSheet()
        viewModel.selectCheer(CrewCheerType.GREAT)

        viewModel.dismissCheerBottomSheet()

        val state = viewModel.uiState.value
        assertFalse(state.isCheerBottomSheetVisible)
        assertNull(state.selectedCheerType)
    }

    @Test
    fun `보내는 중에 다시 누르면 한 번만 보낸다`() {
        cheerRepository.sendGate = CompletableDeferred()
        val viewModel = selectedViewModel()

        viewModel.sendCheer()
        viewModel.sendCheer()

        assertEquals(1, cheerRepository.sentVerificationCheers.size)
    }

    @Test
    fun `이미 보낸 인증이면 받은 응원은 두고 보낸 상태로만 바꾸고 안내한다`() = runTest {
        cheerRepository.sent = Result.failure(CheerException.AlreadySent())
        val viewModel = selectedViewModel()
        val before = viewModel.uiState.value.detail.cheers

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertEquals(before, state.detail.cheers)
        assertTrue(state.detail.isCheerSent)
        assertFalse(state.isCheerBottomSheetVisible)
        assertEquals(
            CrewPromiseVerificationDetailSideEffect.ShowToast(Res.string.crew_cheer_error_already_sent),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `응원할 인증이 사라졌으면 안내하고 닫는다`() = runTest {
        cheerRepository.sent = Result.failure(CheerException.TargetNotFound())
        val viewModel = selectedViewModel()

        viewModel.sendCheer()

        assertEquals(
            CrewPromiseVerificationDetailSideEffect.CloseWithToast(Res.string.crew_promise_verification_error_deleted),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `모임 참여자가 아니면 닫는다`() = runTest {
        cheerRepository.sent = Result.failure(CheerException.NotMember())
        val viewModel = selectedViewModel()

        viewModel.sendCheer()

        assertEquals(CrewPromiseVerificationDetailSideEffect.CloseAsNotMember, viewModel.sideEffect.first())
    }

    @Test
    fun `종료된 모임이면 바텀시트를 닫고 안내한다`() = runTest {
        cheerRepository.sent = Result.failure(CheerException.CrewEnded())
        val viewModel = selectedViewModel()

        viewModel.sendCheer()

        assertFalse(viewModel.uiState.value.isCheerBottomSheetVisible)
        assertFalse(viewModel.uiState.value.detail.isCheerSent)
        assertEquals(
            CrewPromiseVerificationDetailSideEffect.ShowToast(Res.string.crew_cheer_error_crew_ended),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `알 수 없는 실패는 고른 응원을 둔 채 안내한다`() = runTest {
        cheerRepository.sent = Result.failure(ProovException.Api(500, "INTERNAL_SERVER_ERROR", null))
        val viewModel = selectedViewModel()

        viewModel.sendCheer()

        val state = viewModel.uiState.value
        assertTrue(state.isCheerBottomSheetVisible)
        assertEquals(CrewCheerType.GREAT, state.selectedCheerType)
        assertFalse(state.detail.isCheerSent)
        assertEquals(
            CrewPromiseVerificationDetailSideEffect.ShowToast(Res.string.crew_cheer_error_failed),
            viewModel.sideEffect.first(),
        )
    }

    @Test
    fun `로드와 응원이 모두 인증이 사라졌다고 하면 한 번만 닫는다`() = runTest {
        val viewModel = selectedViewModel()
        val effects = mutableListOf<CrewPromiseVerificationDetailSideEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.sideEffect.toList(effects) }
        repository.detail = Result.failure(PromiseException.VerificationNotFound())
        cheerRepository.sent = Result.failure(CheerException.TargetNotFound())

        viewModel.loadDetail()
        viewModel.sendCheer()

        assertEquals(
            listOf<CrewPromiseVerificationDetailSideEffect>(
                CrewPromiseVerificationDetailSideEffect.CloseWithToast(
                    Res.string.crew_promise_verification_error_deleted
                ),
            ),
            effects,
        )
    }

    @Test
    fun `보내는 사이 다시 불러온 값에 응원이 들어 있으면 더하지 않는다`() {
        val gate = CompletableDeferred<Unit>()
        cheerRepository.sendGate = gate
        val viewModel = selectedViewModel()
        viewModel.sendCheer()

        repository.detail = Result.success(
            detail(cheered = true).copy(cheers = mapOf(CheerType.CHEER_UP to 2, CheerType.GREAT_JOB to 2)),
        )
        viewModel.loadDetail()
        gate.complete(Unit)

        val state = viewModel.uiState.value
        assertEquals(2, state.detail.cheers[CrewCheerType.GREAT])
        assertTrue(state.detail.isCheerSent)
    }

    private fun selectedViewModel() = loadedViewModel().apply {
        openCheerBottomSheet()
        selectCheer(CrewCheerType.GREAT)
    }
}
