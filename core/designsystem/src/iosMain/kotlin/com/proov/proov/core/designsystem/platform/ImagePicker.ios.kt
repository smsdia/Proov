package com.proov.proov.core.designsystem.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.UIWindowScene
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun rememberImagePicker(
    onPicked: (String) -> Unit,
    maxSizeBytes: Long?,
    onSizeExceeded: () -> Unit,
): ImagePicker {
    val currentOnPicked by rememberUpdatedState(onPicked)
    val currentOnSizeExceeded by rememberUpdatedState(onSizeExceeded)
    val currentMaxSizeBytes by rememberUpdatedState(maxSizeBytes)
    // PHPickerViewController는 delegate를 약한 참조로 들고 있어 컴포지션이 강하게 붙들어야 한다
    val delegate = remember {
        PickerDelegate(
            maxSizeBytes = { currentMaxSizeBytes },
            onPicked = { currentOnPicked(it) },
            onSizeExceeded = { currentOnSizeExceeded() },
        )
    }
    return remember(delegate) {
        ImagePicker {
            val configuration = PHPickerConfiguration().apply {
                filter = PHPickerFilter.imagesFilter
                selectionLimit = 1
            }
            val picker = PHPickerViewController(configuration).also { it.delegate = delegate }
            topViewController()?.presentViewController(picker, animated = true, completion = null)
        }
    }
}

private class PickerDelegate(
    private val maxSizeBytes: () -> Long?,
    private val onPicked: (String) -> Unit,
    private val onSizeExceeded: () -> Unit,
) : NSObject(),
    PHPickerViewControllerDelegateProtocol {
    @OptIn(ExperimentalForeignApi::class)
    override fun picker(
        picker: PHPickerViewController,
        didFinishPicking: List<*>,
    ) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val result = didFinishPicking.firstOrNull() as? PHPickerResult ?: return
        // 시스템이 주는 파일은 콜백이 끝나면 지워지므로 앱 임시 폴더로 복사해 두고 그 경로를 넘긴다
        val limit = maxSizeBytes()
        result.itemProvider.loadFileRepresentationForTypeIdentifier("public.image") { url, _ ->
            val copied = url?.let { copyToTemporary(it) } ?: return@loadFileRepresentationForTypeIdentifier
            val exceeded = limit != null && (fileSize(copied) ?: 0L) > limit
            dispatch_async(dispatch_get_main_queue()) {
                if (exceeded) onSizeExceeded() else onPicked(copied)
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun copyToTemporary(
        source: NSURL,
    ): String? {
        val extension = source.pathExtension.orEmpty().ifEmpty { "jpg" }
        val target = NSURL.fileURLWithPath(NSTemporaryDirectory() + NSUUID().UUIDString + "." + extension)
        val copied = NSFileManager.defaultManager.copyItemAtURL(source, toURL = target, error = null)
        return if (copied) target.absoluteString else null
    }
}

/** `file://` 경로 [fileUrl]의 파일 크기(바이트). 읽을 수 없으면 `null`. */
@OptIn(ExperimentalForeignApi::class)
private fun fileSize(
    fileUrl: String,
): Long? {
    val path = NSURL(string = fileUrl).path ?: return null
    val attributes = NSFileManager.defaultManager.attributesOfItemAtPath(path, error = null) ?: return null
    return (attributes[NSFileSize] as? NSNumber)?.longLongValue
}

internal fun topViewController(): UIViewController? {
    val window = UIApplication.sharedApplication.connectedScenes
        .filterIsInstance<UIWindowScene>()
        .firstNotNullOfOrNull { it.keyWindow }
    var top = window?.rootViewController
    while (top?.presentedViewController != null) top = top.presentedViewController
    return top
}
