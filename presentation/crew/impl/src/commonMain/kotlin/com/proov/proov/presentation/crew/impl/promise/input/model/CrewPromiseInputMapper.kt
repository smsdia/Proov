package com.proov.proov.presentation.crew.impl.promise.input.model

import com.proov.proov.domain.promise.model.PromiseSettings
import com.proov.proov.domain.promise.model.VerificationMethod

internal fun CrewPromiseVerifyMethod.toDomain(): VerificationMethod = when (this) {
    CrewPromiseVerifyMethod.PHOTO -> VerificationMethod.PHOTO
    CrewPromiseVerifyMethod.TEXT -> VerificationMethod.TEXT
}

internal fun VerificationMethod.toUiModel(): CrewPromiseVerifyMethod = when (this) {
    VerificationMethod.PHOTO -> CrewPromiseVerifyMethod.PHOTO
    VerificationMethod.TEXT -> CrewPromiseVerifyMethod.TEXT
}

/** 입력한 주기와 [period]로 서버에 보낼 설정을 만든다. */
internal fun CrewPromiseInputUiModel.toSettings(
    period: CrewPromisePeriod,
): PromiseSettings {
    val targets = frequency.toTargets(weeklyDays, dailyCount)
    return PromiseSettings(
        title = normalizedTitle,
        weeklyTargetDays = targets.weeklyTargetDays,
        dailyTargetCount = targets.dailyTargetCount,
        startsOn = period.start,
        endsOn = period.end,
        verificationMethods = verifyMethods.map { it.toDomain() }.toSet(),
    )
}
