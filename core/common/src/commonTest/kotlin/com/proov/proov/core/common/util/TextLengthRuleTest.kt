package com.proov.proov.core.common.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TextLengthRuleTest {
    private val rule = TextLengthRule(min = 2, max = 4, normalize = { it.trim() }, count = { it.codePointLength() })

    @Test
    fun `다듬은 뒤 범위를 벗어나면 짧음이나 김 오류가 된다`() {
        assertEquals(TextLengthError.TOO_SHORT, rule.validate(" 가 "))
        assertNull(rule.validate(" 가나 "))
        assertNull(rule.validate("가나다라"))
        assertEquals(TextLengthError.TOO_LONG, rule.validate("가나다라마"))
    }

    @Test
    fun `빈 글은 기본으로 짧음이고 allowEmpty면 오류가 아니다`() {
        assertEquals(TextLengthError.TOO_SHORT, rule.validate("   "))
        assertNull(rule.validate("   ", allowEmpty = true))
        assertEquals(TextLengthError.TOO_SHORT, rule.validate("가", allowEmpty = true))
    }

    @Test
    fun `기본은 UTF-16 길이로 세고 codePointLength는 이모지를 한 글자로 센다`() {
        assertEquals(2, TextLengthRule(min = 0, max = 10).length("😀"))
        assertEquals(1, "😀".codePointLength())
        assertEquals(3, "가😀나".codePointLength())
    }
}
