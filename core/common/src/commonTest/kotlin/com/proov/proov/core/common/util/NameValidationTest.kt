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
    fun `1자 미만과 15자 초과는 길이 오류가 된다`() {
        assertEquals(NameLengthError.TOO_SHORT, validateNameLength(normalizeName("   ")))
        assertNull(validateNameLength("루"))
        assertNull(validateNameLength("a".repeat(15)))
        assertEquals(NameLengthError.TOO_LONG, validateNameLength("a".repeat(16)))
    }
}
