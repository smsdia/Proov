package com.proov.proov.presentation.crew.impl.create.invite

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.placeCursorAtEnd

// TODO: 초대 코드 형식(길이와 허용 문자)과 초대 링크 형식이 서버 명세로 확정되면 맞춘다. 지금은 영문 대문자와 숫자 8자리, 링크의 마지막 경로를 코드로 본다
private val InviteCodeRegex = Regex("[A-Z0-9]{8}")

/**
 * 입력값에서 초대 코드만 뽑아낸 문자열. 앞뒤 공백을 제거하고, 초대 링크 전체이면 링크의 마지막 경로를 코드로 보며, 소문자는 대문자로 바꾼다.
 */
internal fun extractInviteCode(
    raw: CharSequence,
): String {
    val trimmed = raw.trim().toString()
    val code = if ("://" in trimmed) {
        trimmed.substringBefore('#').substringBefore('?').trimEnd('/').substringAfterLast('/')
    } else {
        trimmed
    }
    return code.uppercase()
}

/** [extractInviteCode]를 거친 코드가 서버 조회를 요청할 수 있는 형식인지 여부. */
internal fun isValidInviteCode(
    code: String,
): Boolean = InviteCodeRegex.matches(code)

/** 입력할 때마다 [extractInviteCode]를 적용해 대문자 변환과 링크 붙여넣기 처리를 한다. */
internal val InviteCodeInputTransformation = InputTransformation {
    val raw = asCharSequence().toString()
    val extracted = extractInviteCode(raw)
    if (extracted != raw) {
        replace(0, length, extracted)
        placeCursorAtEnd()
    }
}
