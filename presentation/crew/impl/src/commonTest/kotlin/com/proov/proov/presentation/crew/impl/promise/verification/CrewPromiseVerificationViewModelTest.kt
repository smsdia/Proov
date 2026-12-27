package com.proov.proov.presentation.crew.impl.promise.verification

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import com.proov.proov.core.common.util.TextLengthError
import com.proov.proov.domain.promise.model.PromiseException
import com.proov.proov.presentation.crew.impl.promise.FakeVerificationRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_error_deleted
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_error_crew_ended
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_error_failed
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_error_outside_period
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_error_photo_unsupported
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CrewPromiseVerificationViewModelTest {
    private val repository = FakeVerificationRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        CrewPromiseVerificationViewModel(promiseId = "P1", verificationRepository = repository)

    private fun CrewPromiseVerificationViewModel.write(
        text: String,
    ) = uiState.value.text.setTextAndPlaceCursorAtEnd(text)

    @Test
    fun `사진이나 글이 없으면 등록할 수 없다`() {
        val state = createViewModel().uiState.value

        assertNull(state.textError)
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `사진만 있어도 등록할 수 있다`() {
        val viewModel = createViewModel()

        viewModel.changeImage("file://photo.jpg")

        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `글은 앞뒤 공백을 빼고 15자 이상 300자 이하여야 하고 사진이 있어도 짧은 글은 막는다`() {
        val viewModel = createViewModel()
        viewModel.changeImage("file://photo.jpg")

        viewModel.write("  ${"가".repeat(VerificationTextRule.min - 1)}  ")
        assertEquals(TextLengthError.TOO_SHORT, viewModel.uiState.value.textError)
        assertFalse(viewModel.uiState.value.isSubmitEnabled)

        viewModel.write("가".repeat(VerificationTextRule.min))
        assertNull(viewModel.uiState.value.textError)
        assertTrue(viewModel.uiState.value.isSubmitEnabled)

        viewModel.write("가".repeat(VerificationTextRule.max + 1))
        assertEquals(TextLengthError.TOO_LONG, viewModel.uiState.value.textError)
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `이모지는 한 글자로 센다`() {
        val viewModel = createViewModel()

        viewModel.write("😀".repeat(VerificationTextRule.min))

        assertEquals(VerificationTextRule.min, viewModel.uiState.value.textLength)
        assertNull(viewModel.uiState.value.textError)
    }

    @Test
    fun `등록하면 앞뒤 공백을 뺀 글을 보내고 응답의 인증 id와 기기 시각으로 완료 화면을 만든다`() {
        val viewModel = createViewModel()
        viewModel.write("  오늘은 책을 삼십 분 동안 읽었습니다.  ")

        viewModel.submit()

        assertEquals(listOf<String?>("오늘은 책을 삼십 분 동안 읽었습니다."), repository.registeredContents)
        val completed = assertNotNull(viewModel.uiState.value.completed)
        assertEquals("V1", completed.verificationId)
        val recordedAt = repository.registered.getOrThrow().recordedAt
        assertEquals(recordedAt.toLocalDateTime(TimeZone.currentSystemDefault()).time, completed.verifiedTime)
    }

    @Test
    fun `글 없이 사진만 있으면 글을 보내지 않는다`() {
        val viewModel = createViewModel()
        viewModel.changeImage("file://photo.jpg")

        viewModel.submit()

        assertEquals(listOf<String?>(null), repository.registeredContents)
    }

    @Test
    fun `요청 중에는 다시 보내지 않는다`() {
        repository.registerGate = CompletableDeferred()
        val viewModel = createViewModel()
        viewModel.write("가".repeat(VerificationTextRule.min))

        viewModel.submit()
        viewModel.submit()

        assertEquals(1, repository.registeredContents.size)
        assertTrue(viewModel.uiState.value.isSubmitting)
        assertFalse(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun `거절 이유마다 다른 안내를 보내고 입력을 남긴다`() = runTest {
        val cases = listOf(
            PromiseException.OutsidePeriod() to
                CrewPromiseVerificationSideEffect.ShowToast(Res.string.crew_promise_verification_error_outside_period),
            PromiseException.MethodMismatch() to
                CrewPromiseVerificationSideEffect.ShowToast(
                    Res.string.crew_promise_verification_error_photo_unsupported
                ),
            PromiseException.CrewEnded() to
                CrewPromiseVerificationSideEffect.ShowToast(Res.string.crew_promise_verification_error_crew_ended),
            PromiseException.NotMember() to CrewPromiseVerificationSideEffect.CloseAsNotMember,
            PromiseException.PromiseNotFound() to
                CrewPromiseVerificationSideEffect.CloseWithToast(Res.string.crew_promise_error_deleted),
            IllegalStateException() to
                CrewPromiseVerificationSideEffect.ShowToast(Res.string.crew_promise_verification_error_failed),
        )
        cases.forEach { (error, expected) ->
            repository.registered = Result.failure(error)
            val viewModel = createViewModel()
            viewModel.write("가".repeat(VerificationTextRule.min))

            viewModel.submit()

            assertEquals(expected, viewModel.sideEffect.first())
            assertNull(viewModel.uiState.value.completed)
            assertFalse(viewModel.uiState.value.isSubmitting)
            assertEquals(VerificationTextRule.min, viewModel.uiState.value.textLength)
        }
    }
}
