package com.proov.proov.core.common.util

/** 글 길이 검증 결과. */
enum class TextLengthError {
    TOO_SHORT,
    TOO_LONG,
}

/**
 * 입력 글의 길이 규칙. 기능마다 [normalize]로 다듬는 방식과 [count]로 세는 방식을 정하고, 화면은 [validate]로 오류를 얻는다.
 * 규칙 인스턴스는 그 글을 소유한 기능이 상수로 둔다. 예: 이름은 [NameLengthRule].
 *
 * @param min 허용하는 최소 글자 수(포함).
 * @param max 허용하는 최대 글자 수(포함).
 * @param normalize 세기 전에 글을 다듬는 함수. 기본은 원문 그대로다.
 * @param count 다듬은 글의 글자 수를 세는 함수. 기본은 UTF-16 길이이고, 이모지를 한 글자로 세려면 [codePointLength]를 넘긴다.
 */
class TextLengthRule(
    val min: Int,
    val max: Int,
    private val normalize: (CharSequence) -> CharSequence = { it },
    private val count: (CharSequence) -> Int = { it.length },
) {
    /** [text]를 다듬은 뒤 센 글자 수. 글자 수 표시에 쓴다. */
    fun length(
        text: CharSequence,
    ): Int = count(normalize(text))

    /**
     * [text]의 길이 오류. 규칙에 맞으면 `null`이다.
     *
     * @param allowEmpty 다듬은 뒤 비어 있는 글을 오류로 보지 않을지 여부. 선택 입력이면 `true`를 넘긴다.
     */
    fun validate(
        text: CharSequence,
        allowEmpty: Boolean = false,
    ): TextLengthError? {
        val length = length(text)
        return when {
            length == 0 && allowEmpty -> null
            length < min -> TextLengthError.TOO_SHORT
            length > max -> TextLengthError.TOO_LONG
            else -> null
        }
    }
}

/** 서로게이트 쌍을 한 글자로 센 길이. 이모지처럼 보조 평면 문자를 한 글자로 셀 때 쓴다. */
fun CharSequence.codePointLength(): Int {
    var count = 0
    var index = 0
    while (index < length) {
        val isPair = this[index].isHighSurrogate() && index + 1 < length && this[index + 1].isLowSurrogate()
        index += if (isPair) 2 else 1
        count++
    }
    return count
}
