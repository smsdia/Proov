package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable

/** 시스템 사진 선택 화면을 여는 동작. [rememberImagePicker]로 만든다. */
fun interface ImagePicker {
    fun launch()
}

/**
 * 시스템 사진 선택기를 여는 [ImagePicker]를 만든다. 선택기는 컴포지션에 묶인 플랫폼 API라 DI 인터페이스가 아닌 expect/actual로 둔다.
 * 사용자가 취소하면 [onPicked]를 호출하지 않는다.
 *
 * @param onPicked 선택한 이미지의 위치. Android는 `content://` Uri, iOS는 임시 폴더로 복사한 `file://` 경로이며 Coil이 바로 읽을 수 있다.
 * @param maxSizeBytes 받을 수 있는 이미지 파일의 최대 크기(바이트). `null`이면 크기를 검사하지 않는다.
 * @param onSizeExceeded 고른 이미지가 [maxSizeBytes]보다 클 때의 동작. 이때는 [onPicked]를 호출하지 않는다.
 */
@Composable
expect fun rememberImagePicker(
    onPicked: (String) -> Unit,
    maxSizeBytes: Long? = null,
    onSizeExceeded: () -> Unit = {},
): ImagePicker
