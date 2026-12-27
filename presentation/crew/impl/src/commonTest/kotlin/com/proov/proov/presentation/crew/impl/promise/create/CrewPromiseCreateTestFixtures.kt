package com.proov.proov.presentation.crew.impl.promise.create

import com.proov.proov.presentation.crew.impl.FakeCrewRepository
import com.proov.proov.presentation.crew.impl.crew
import com.proov.proov.presentation.crew.impl.fixedClock
import com.proov.proov.presentation.crew.impl.promise.FakePromiseRepository

/** 진행 중 모임 두 개를 불러 둔 공약 생성 ViewModel. Main 디스패처를 테스트용으로 바꾼 뒤 부른다. */
internal fun createViewModel(
    promiseRepository: FakePromiseRepository = FakePromiseRepository(),
    crewRepository: FakeCrewRepository = FakeCrewRepository().apply {
        crews = { Result.success(listOf(crew("G1"), crew("G2"))) }
    },
) = CrewPromiseCreateViewModel(
    crewRepository = crewRepository,
    promiseRepository = promiseRepository,
    clock = fixedClock,
).apply { loadCrews() }
