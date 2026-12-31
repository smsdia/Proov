package com.proov.proov.core.common.di

/**
 * 설치된 앱 버전 문자열(`1.0` 형식)을 주입받을 때 쓰는 `@Named` 이름.
 * Android는 `versionName`, iOS는 `CFBundleShortVersionString`을 앱 그래프를 만들 때 넣는다.
 */
const val APP_VERSION = "proov_appVersion"
