package com.proov.proov.presentation.home.impl.model.promise

/** 공약 리스트 영역이 그릴 내용. [EMPTY]는 오늘 공약이 하나도 없을 때, [FILTER_EMPTY]는 고른 탭에만 공약이 없을 때다. */
internal enum class HomePromiseListType { LOADING, EMPTY, FILTER_EMPTY, CONTENT }
