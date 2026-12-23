package com.proov.proov.core.network.di

import dev.zacsweers.metro.Qualifier

/** Access Token을 붙이고 만료 시 재발급하는 클라이언트. 로그인 후 호출하는 API에 쓴다. */
@Qualifier
annotation class AuthHttpClient

/** 토큰을 붙이지 않는 클라이언트. 로그인, 회원가입, 토큰 재발급, 로그아웃처럼 토큰 없이 호출하는 API에 쓴다. */
@Qualifier
annotation class NoAuthHttpClient
