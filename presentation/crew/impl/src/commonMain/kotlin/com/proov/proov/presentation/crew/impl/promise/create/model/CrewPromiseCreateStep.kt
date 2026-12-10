package com.proov.proov.presentation.crew.impl.promise.create.model

/** 공약 만들기에서 진행 표시줄을 채우는 단계. 생성 완료 화면은 단계에 포함하지 않는다. */
internal enum class CrewPromiseCreateStep {
    /** 공약을 걸 모임을 고르는 단계. */
    STEP1,

    /** 공약 내용을 정하는 단계. */
    STEP2,
    ;

    /** 이 단계까지 채울 진행 표시줄의 비율(0~1). 단계 수만큼 균등하게 나눈다. */
    val progress: Float
        get() = (ordinal + 1).toFloat() / entries.size

    /** 바로 앞 단계. 첫 단계이면 `null`이다. */
    val previous: CrewPromiseCreateStep?
        get() = entries.getOrNull(ordinal - 1)

    /** 바로 다음 단계. 마지막 단계이면 `null`이다. */
    val next: CrewPromiseCreateStep?
        get() = entries.getOrNull(ordinal + 1)
}
