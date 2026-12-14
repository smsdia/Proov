package com.proov.proov.presentation.crew.impl.create.invite

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CrewInviteCodeTest {
    @Test
    fun `앞뒤 공백은 제거하고 소문자는 대문자로 바꾼다`() {
        assertEquals("ABCD1234", extractInviteCode("  abcd1234 "))
    }

    @Test
    fun `초대 링크 전체를 붙여넣으면 링크 안의 코드만 추출한다`() {
        assertEquals("ABCD1234", extractInviteCode("https://proov.app/invite/abcd1234"))
        assertEquals("ABCD1234", extractInviteCode("https://proov.app/invite/abcd1234/?utm=share#top"))
    }

    @Test
    fun `영문 대문자와 숫자 8자리만 유효한 코드이다`() {
        assertTrue(isValidInviteCode("ABCD1234"))
        assertFalse(isValidInviteCode("ABCD123"))
        assertFalse(isValidInviteCode("ABCD12345"))
        assertFalse(isValidInviteCode("ABCD-234"))
        assertFalse(isValidInviteCode(""))
    }
}
