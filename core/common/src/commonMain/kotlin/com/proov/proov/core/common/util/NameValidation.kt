package com.proov.proov.core.common.util

import androidx.compose.foundation.text.input.InputTransformation

private const val NAME_MIN_LENGTH = 1
private const val NAME_MAX_LENGTH = 15

/** 이름 길이 검증 결과. 닉네임과 모임 이름이 같은 길이 규칙을 공유한다. */
enum class NameLengthError {
    TOO_SHORT,
    TOO_LONG,
}

private val WhitespaceRegex = Regex("\\s+")

// 이모지 변환 선택자, 접합자, 키캡 결합 문자와 기본 이모지 표현을 갖는 BMP 문자 범위
private val EmojiBmpRanges = listOf(
    0x200D..0x200D,
    0x20E3..0x20E3,
    0x231A..0x231B,
    0x23E9..0x23F3,
    0x23F8..0x23FA,
    0x25FD..0x25FE,
    0x2614..0x2615,
    0x2648..0x2653,
    0x267F..0x267F,
    0x2693..0x2693,
    0x26A1..0x26A1,
    0x26AA..0x26AB,
    0x26BD..0x26BE,
    0x26C4..0x26C5,
    0x26CE..0x26CE,
    0x26D4..0x26D4,
    0x26EA..0x26EA,
    0x26F2..0x26F3,
    0x26F5..0x26F5,
    0x26FA..0x26FA,
    0x26FD..0x26FD,
    0x2705..0x2705,
    0x270A..0x270B,
    0x2728..0x2728,
    0x274C..0x274C,
    0x274E..0x274E,
    0x2753..0x2755,
    0x2757..0x2757,
    0x2795..0x2797,
    0x27B0..0x27B0,
    0x27BF..0x27BF,
    0x2B1B..0x2B1C,
    0x2B50..0x2B50,
    0x2B55..0x2B55,
    0xFE0F..0xFE0F,
)

/** 앞뒤 공백을 제거하고 연속된 공백을 하나의 공백으로 치환한 이름. 글자 수 계산과 저장에 이 값을 사용한다. */
fun normalizeName(
    raw: CharSequence,
): String = raw.trim().replace(WhitespaceRegex, " ")

/** [normalizeName]을 거친 이름의 길이를 검증하고, 규칙에 맞으면 `null`을 반환하는 함수. */
fun validateNameLength(
    normalizedName: String,
): NameLengthError? = when {
    normalizedName.length < NAME_MIN_LENGTH -> NameLengthError.TOO_SHORT
    normalizedName.length > NAME_MAX_LENGTH -> NameLengthError.TOO_LONG
    else -> null
}

/** 이모지가 포함되어 있는지 여부. 보조 평면 문자(서로게이트 쌍)는 모두 이모지로 간주한다. */
fun containsEmoji(
    text: CharSequence,
): Boolean = text.any { char ->
    char.isSurrogate() || EmojiBmpRanges.any { char.code in it }
}

/** 이모지가 포함된 입력은 변경 전 상태로 되돌리는 이름 입력 필터. 입력 필드의 `inputTransformation`에 전달한다. */
val NameInputTransformation = InputTransformation {
    if (containsEmoji(asCharSequence())) revertAllChanges()
}
