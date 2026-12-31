package com.proov.proov.presentation.crew.impl.promise

import com.proov.proov.core.model.paging.CursorPage
import com.proov.proov.domain.promise.cheer.model.CheerType
import com.proov.proov.domain.promise.cheer.model.ReceivedCheer
import com.proov.proov.domain.promise.cheer.repository.CheerRepository
import com.proov.proov.domain.promise.model.PromiseDeletionPreview
import com.proov.proov.domain.promise.model.PromiseDetail
import com.proov.proov.domain.promise.model.PromiseProgress
import com.proov.proov.domain.promise.model.PromiseSettings
import com.proov.proov.domain.promise.model.PromiseSummary
import com.proov.proov.domain.promise.model.PromiseVerificationGroup
import com.proov.proov.domain.promise.model.PromiseVerificationPage
import com.proov.proov.domain.promise.model.RegisteredVerification
import com.proov.proov.domain.promise.model.SavedPromise
import com.proov.proov.domain.promise.model.VerificationDetail
import com.proov.proov.domain.promise.model.VerificationMethod
import com.proov.proov.domain.promise.model.VerificationRecord
import com.proov.proov.domain.promise.repository.PromiseRepository
import com.proov.proov.domain.promise.repository.VerificationRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

internal fun savedPromise(
    settings: PromiseSettings,
    startsOn: LocalDate = settings.startsOn,
    endsOn: LocalDate = settings.endsOn,
) = SavedPromise(
    promiseId = "P1",
    crewId = "G1",
    crewName = "매일 한 걸음",
    title = settings.title,
    verificationMethods = settings.verificationMethods,
    weeklyTargetDays = settings.weeklyTargetDays,
    dailyTargetCount = settings.dailyTargetCount,
    startsOn = startsOn,
    endsOn = endsOn,
    revisionCount = 0,
    remainingRevisionCount = 3,
)

internal fun promiseDetail(
    methods: Set<VerificationMethod> = setOf(VerificationMethod.TEXT),
    weeklyTargetDays: Int = 7,
    dailyTargetCount: Int = 2,
    startsOn: LocalDate = LocalDate(2026, 12, 14),
    endsOn: LocalDate = LocalDate(2027, 1, 10),
) = PromiseDetail(
    verificationMethods = methods,
    weeklyTargetDays = weeklyTargetDays,
    dailyTargetCount = dailyTargetCount,
    startsOn = startsOn,
    endsOn = endsOn,
    thisWeekAchievedDays = 1,
    todayVerificationCount = 1,
)

internal fun promiseSummary(
    isEnded: Boolean = false,
    endsOn: LocalDate = LocalDate(2027, 1, 10),
    remainingRevisionCount: Int? = 3,
) = PromiseSummary(
    title = "책 읽기",
    crewId = "G1",
    crewName = "매일 한 걸음",
    isMine = true,
    endsOn = endsOn,
    isEnded = isEnded,
    progress = if (isEnded) null else PromiseProgress(14, 4, 2, 28),
    remainingRevisionCount = remainingRevisionCount,
)

internal fun record(
    id: String,
    content: String? = "글 $id",
) = VerificationRecord(
    verificationId = id,
    content = content,
    photoUrl = null,
    recordedAt = Instant.parse("2026-12-12T09:00:00Z"),
    authorLocalDate = LocalDate(2026, 12, 12),
    cheers = emptyMap(),
)

internal fun group(
    promiseId: String,
    records: List<VerificationRecord> = listOf(record("$promiseId-1")),
    nextRecordsCursor: String? = null,
) = PromiseVerificationGroup(
    promiseId = promiseId,
    promiseTitle = "공약 $promiseId",
    crewId = "G1",
    crewName = "매일 한 걸음",
    verificationCount = records.size,
    records = records,
    nextRecordsCursor = nextRecordsCursor,
)

/** 함수마다 돌려줄 결과를 바꿔 끼우는 [PromiseRepository]. 호출 인자를 기록한다. */
internal class FakePromiseRepository : PromiseRepository {
    /** 요청 순서대로 결과를 꺼낸다. 비어 있으면 보낸 설정을 그대로 저장한 것으로 본다. */
    val createResults = ArrayDeque<(PromiseSettings) -> Result<SavedPromise>>()
    var deletionPreview: Result<PromiseDeletionPreview> =
        Result.success(PromiseDeletionPreview(title = "아침 달리기", verificationCount = 2, receivedCheerCount = 1))
    var deleted: Result<Unit> = Result.success(Unit)

    /** 값이 있으면 삭제가 이 신호를 받을 때까지 멈춘다. 삭제 중 상태를 시험할 때 쓴다. */
    var deleteGate: CompletableDeferred<Unit>? = null
    var detail: Result<PromiseDetail> = Result.success(promiseDetail())
    var summary: Result<PromiseSummary> = Result.success(promiseSummary())

    /** 요청 순서대로 결과를 꺼낸다. 비어 있으면 보낸 설정을 그대로 저장한 것으로 본다. */
    val updateResults = ArrayDeque<(PromiseSettings) -> Result<SavedPromise>>()
    val updatedWith = mutableListOf<Pair<String, PromiseSettings>>()

    /** 값이 있으면 공약 상세 조회가 이 신호를 받을 때까지 멈춘다. 받기 전 상태를 시험할 때 쓴다. */
    var detailGate: CompletableDeferred<Unit>? = null

    /** 값이 있으면 수정이 이 신호를 받을 때까지 멈춘다. 저장 중 상태를 시험할 때 쓴다. */
    var updateGate: CompletableDeferred<Unit>? = null

    val createdWith = mutableListOf<Pair<String, PromiseSettings>>()
    var deleteCount = 0
        private set

    override suspend fun createPromise(
        crewId: String,
        settings: PromiseSettings,
    ): Result<SavedPromise> {
        createdWith += crewId to settings
        return createResults.removeFirstOrNull()?.invoke(settings) ?: Result.success(savedPromise(settings))
    }

    override suspend fun updatePromise(
        promiseId: String,
        settings: PromiseSettings,
    ): Result<SavedPromise> {
        updatedWith += promiseId to settings
        updateGate?.await()
        return updateResults.removeFirstOrNull()?.invoke(settings) ?: Result.success(savedPromise(settings))
    }

    override suspend fun getPromiseDetail(
        promiseId: String,
    ): Result<PromiseDetail> {
        detailGate?.await()
        return detail
    }

    override suspend fun getPromiseSummary(
        promiseId: String,
    ): Result<PromiseSummary> = summary

    override suspend fun getDeletionPreview(
        promiseId: String,
    ): Result<PromiseDeletionPreview> = deletionPreview

    override suspend fun deletePromise(
        promiseId: String,
    ): Result<Unit> {
        deleteCount++
        deleteGate?.await()
        return deleted
    }
}

/** 함수마다 돌려줄 결과를 바꿔 끼우는 [VerificationRepository]. 호출 인자를 기록한다. */
internal class FakeVerificationRepository : VerificationRepository {
    var registered: Result<RegisteredVerification> = Result.success(
        RegisteredVerification(
            verificationId = "V1",
            promiseId = "P1",
            recordedAt = Instant.parse("2026-12-12T09:00:00Z"),
            authorLocalDate = LocalDate(2026, 12, 12),
            todayVerificationCount = 2,
            dailyTargetCount = 2,
            previousAchievementRate = 88,
            achievementRate = 92,
        ),
    )
    var promiseVerifications: (cursor: String?) -> Result<CursorPage<VerificationRecord>> =
        { Result.success(CursorPage(emptyList(), null)) }
    var authorNickname = "성실한 수달"
    var verificationCount = 0
    var detail: Result<VerificationDetail>? = null
    var myVerifications: (cursor: String?) -> Result<CursorPage<PromiseVerificationGroup>> =
        { Result.success(CursorPage(emptyList(), null)) }

    /** 값이 있으면 인증 등록이 이 신호를 받을 때까지 멈춘다. 요청 중 상태를 시험할 때 쓴다. */
    var registerGate: CompletableDeferred<Unit>? = null

    val registeredContents = mutableListOf<String?>()
    val promiseVerificationRequests = mutableListOf<Pair<String, String?>>()

    override suspend fun registerVerification(
        promiseId: String,
        content: String?,
    ): Result<RegisteredVerification> {
        registeredContents += content
        registerGate?.await()
        return registered
    }

    override suspend fun getPromiseVerifications(
        promiseId: String,
        cursor: String?,
        size: Int,
    ): Result<PromiseVerificationPage> {
        promiseVerificationRequests += promiseId to cursor
        return promiseVerifications(cursor).map {
            PromiseVerificationPage(it, authorNickname, isMine = true, verificationCount = verificationCount)
        }
    }

    override suspend fun getVerificationDetail(
        verificationId: String,
    ): Result<VerificationDetail> = detail ?: error("detail을 정하지 않았다")

    override suspend fun getMyVerifications(
        cursor: String?,
        size: Int,
        recordSize: Int,
    ): Result<CursorPage<PromiseVerificationGroup>> = myVerifications(cursor)
}

/** 함수마다 돌려줄 결과를 바꿔 끼우는 [CheerRepository]. 보낸 응원을 기록한다. */
internal class FakeCheerRepository : CheerRepository {
    var sent: Result<Unit> = Result.success(Unit)
    var received: Result<List<ReceivedCheer>> = Result.success(emptyList())

    /** 값이 있으면 응원 보내기가 이 신호를 받을 때까지 멈춘다. 보내는 중 상태를 시험할 때 쓴다. */
    var sendGate: CompletableDeferred<Unit>? = null

    /** 값이 있으면 받은 응원 조회가 이 신호를 받을 때까지 멈춘다. 받는 중 상태를 시험할 때 쓴다. */
    var receivedGate: CompletableDeferred<Unit>? = null

    val sentPromiseCheers = mutableListOf<Pair<String, CheerType>>()
    val sentVerificationCheers = mutableListOf<Pair<String, CheerType>>()

    override suspend fun sendPromiseCheer(
        promiseId: String,
        type: CheerType,
    ): Result<Unit> {
        sentPromiseCheers += promiseId to type
        sendGate?.await()
        return sent
    }

    override suspend fun sendVerificationCheer(
        verificationId: String,
        type: CheerType,
    ): Result<Unit> {
        sentVerificationCheers += verificationId to type
        sendGate?.await()
        return sent
    }

    override suspend fun getReceivedCheers(
        promiseId: String,
    ): Result<List<ReceivedCheer>> {
        receivedGate?.await()
        return received
    }
}
