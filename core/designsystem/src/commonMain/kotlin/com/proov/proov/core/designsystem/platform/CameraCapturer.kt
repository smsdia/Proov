package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable

/** 카메라 권한을 확인한 뒤 시스템 카메라를 여는 동작. [rememberCameraCapturer]로 만든다. */
fun interface CameraCapturer {
    fun launch()
}

/**
 * 시스템 카메라로 사진을 찍는 [CameraCapturer]를 만든다. 카메라는 컴포지션에 묶인 플랫폼 API라 DI 인터페이스가 아닌 expect/actual로 둔다.
 * 권한이 없으면 먼저 시스템 권한 요청을 띄우고, 허용하면 바로 카메라를 연다. 사용자가 촬영을 취소하면 [onCaptured]를 호출하지 않는다.
 *
 * Android는 `CAMERA` 권한과 `FileProvider`가 `core:designsystem` 매니페스트에 선언되어 있고, iOS는 `Info.plist`의 `NSCameraUsageDescription`이 필요하다.
 *
 * @param onCaptured 찍은 사진의 위치. Android는 `content://` Uri, iOS는 임시 폴더에 저장한 `file://` 경로이며 Coil이 바로 읽을 수 있다.
 * @param onPermissionDenied 권한을 거부했거나 이전에 거부해 시스템이 더 묻지 않을 때의 동작. 설정 화면 안내에 쓴다.
 * @param maxSizeBytes 받을 수 있는 사진 파일의 최대 크기(바이트). `null`이면 크기를 검사하지 않는다.
 * @param onSizeExceeded 찍은 사진이 [maxSizeBytes]보다 클 때의 동작. 이때는 [onCaptured]를 호출하지 않는다.
 */
@Composable
expect fun rememberCameraCapturer(
    onCaptured: (String) -> Unit,
    onPermissionDenied: () -> Unit,
    maxSizeBytes: Long? = null,
    onSizeExceeded: () -> Unit = {},
): CameraCapturer
