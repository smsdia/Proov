package com.proov.proov.core.designsystem.platform

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File
import java.util.UUID

@Composable
actual fun rememberCameraCapturer(
    onCaptured: (String) -> Unit,
    onPermissionDenied: () -> Unit,
    maxSizeBytes: Long?,
    onSizeExceeded: () -> Unit,
): CameraCapturer {
    val context = LocalContext.current
    val currentOnCaptured by rememberUpdatedState(onCaptured)
    val currentOnPermissionDenied by rememberUpdatedState(onPermissionDenied)
    val currentOnSizeExceeded by rememberUpdatedState(onSizeExceeded)
    val currentMaxSizeBytes by rememberUpdatedState(maxSizeBytes)
    // 카메라가 떠 있는 동안 앱 프로세스가 종료될 수 있어 저장할 위치를 복원 가능한 상태로 둔다
    var pendingUri by rememberSaveable { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(TakePicture()) { isSaved ->
        val uri = pendingUri
        pendingUri = null
        if (!isSaved || uri == null) return@rememberLauncherForActivityResult
        if (context.exceedsSize(uri.toUri(), currentMaxSizeBytes)) {
            currentOnSizeExceeded()
        } else {
            currentOnCaptured(uri)
        }
    }
    val launchCamera = {
        val uri = context.createCaptureUri()
        pendingUri = uri.toString()
        cameraLauncher.launch(uri)
    }
    val permissionLauncher = rememberLauncherForActivityResult(RequestPermission()) { isGranted ->
        if (isGranted) launchCamera() else currentOnPermissionDenied()
    }

    return remember(context, cameraLauncher, permissionLauncher) {
        CameraCapturer {
            val isGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
            if (isGranted) launchCamera() else permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
}

private fun Context.createCaptureUri(): Uri {
    val directory = File(cacheDir, CAPTURE_DIRECTORY).apply { mkdirs() }
    val file = File(directory, "${UUID.randomUUID()}.jpg")
    return FileProvider.getUriForFile(this, "$packageName$FILE_PROVIDER_SUFFIX", file)
}

// res/xml/proov_file_paths.xml, AndroidManifest.xml의 provider authority와 맞춘다
private const val CAPTURE_DIRECTORY = "camera"
private const val FILE_PROVIDER_SUFFIX = ".proov.fileprovider"
