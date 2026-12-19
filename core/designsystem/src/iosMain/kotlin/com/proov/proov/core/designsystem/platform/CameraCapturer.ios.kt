package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.writeToURL
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberCameraCapturer(
    onCaptured: (String) -> Unit,
    onPermissionDenied: () -> Unit,
    maxSizeBytes: Long?,
    onSizeExceeded: () -> Unit,
): CameraCapturer {
    val currentOnCaptured by rememberUpdatedState(onCaptured)
    val currentOnPermissionDenied by rememberUpdatedState(onPermissionDenied)
    val currentOnSizeExceeded by rememberUpdatedState(onSizeExceeded)
    val currentMaxSizeBytes by rememberUpdatedState(maxSizeBytes)
    // UIImagePickerController는 delegate를 약한 참조로 들고 있어 컴포지션이 강하게 붙들어야 한다
    val delegate = remember {
        CameraDelegate(
            maxSizeBytes = { currentMaxSizeBytes },
            onCaptured = { currentOnCaptured(it) },
            onSizeExceeded = { currentOnSizeExceeded() },
        )
    }
    return remember(delegate) {
        CameraCapturer {
            when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
                AVAuthorizationStatusAuthorized -> presentCamera(delegate)
                AVAuthorizationStatusNotDetermined -> AVCaptureDevice.requestAccessForMediaType(
                    AVMediaTypeVideo
                ) { isGranted ->
                    // 권한 응답은 임의의 스레드로 오므로 UI 작업은 메인 스레드로 넘긴다
                    dispatch_async(dispatch_get_main_queue()) {
                        if (isGranted) presentCamera(delegate) else currentOnPermissionDenied()
                    }
                }
                else -> currentOnPermissionDenied()
            }
        }
    }
}

private fun presentCamera(
    delegate: CameraDelegate,
) {
    val sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
    // 시뮬레이터처럼 카메라가 없는 기기에서는 열 수 없다
    if (!UIImagePickerController.isSourceTypeAvailable(sourceType)) return
    val picker = UIImagePickerController().apply {
        this.sourceType = sourceType
        this.delegate = delegate
    }
    topViewController()?.presentViewController(picker, animated = true, completion = null)
}

private class CameraDelegate(
    private val maxSizeBytes: () -> Long?,
    private val onCaptured: (String) -> Unit,
    private val onSizeExceeded: () -> Unit,
) : NSObject(),
    UIImagePickerControllerDelegateProtocol,
    UINavigationControllerDelegateProtocol {
    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>,
    ) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage ?: return
        val data = UIImageJPEGRepresentation(image, JPEG_QUALITY) ?: return
        val limit = maxSizeBytes()
        if (limit != null && data.length.toLong() > limit) {
            onSizeExceeded()
            return
        }
        saveToTemporary(data)?.let(onCaptured)
    }

    override fun imagePickerControllerDidCancel(
        picker: UIImagePickerController,
    ) {
        picker.dismissViewControllerAnimated(true, completion = null)
    }

    private fun saveToTemporary(
        data: NSData,
    ): String? {
        val target = NSURL.fileURLWithPath(NSTemporaryDirectory() + NSUUID().UUIDString + ".jpg")
        return if (data.writeToURL(target, atomically = true)) target.absoluteString else null
    }
}

private const val JPEG_QUALITY = 0.9
