package com.proov.proov.core.common.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NameValidationTest {
    @Test
    fun `앞뒤 공백은 제거하고 연속된 공백은 하나로 치환한다`() {
        assertEquals("루 부", normalizeName("루     부"))
        assertEquals("루부", normalizeName(" 루부 "))
    }

    @Test
    fun `한글 영문 숫자 특수문자는 허용하고 이모지는 거른다`() {
        assertFalse(containsEmoji("루부abc123!@#★"))
        assertTrue(containsEmoji("루부😀"))
        assertTrue(containsEmoji("루부❤️"))
        assertTrue(containsEmoji("루부⭐"))
    }

    @Test
    fun `공백만 있거나 15자를 넘으면 길이 오류가 된다`() {
        assertEquals(TextLengthError.TOO_SHORT, NameLengthRule.validate("   "))
        assertNull(NameLengthRule.validate("루"))
        assertNull(NameLengthRule.validate("  ${"a".repeat(15)}  "))
        assertEquals(TextLengthError.TOO_LONG, NameLengthRule.validate("a".repeat(16)))
    }
}
