package com.proov.proov.core.model.paging

/** 커서로 이어 읽는 목록의 한 페이지. [nextCursor]가 `null`이면 마지막 페이지다. */
data class CursorPage<T>(val items: List<T>, val nextCursor: String?)
