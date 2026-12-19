package com.proov.proov.core.designsystem.platform

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberImagePicker(
    onPicked: (String) -> Unit,
    maxSizeBytes: Long?,
    onSizeExceeded: () -> Unit,
): ImagePicker {
    val context = LocalContext.current
    val currentOnPicked by rememberUpdatedState(onPicked)
    val currentOnSizeExceeded by rememberUpdatedState(onSizeExceeded)
    val currentMaxSizeBytes by rememberUpdatedState(maxSizeBytes)
    val launcher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        if (context.exceedsSize(uri, currentMaxSizeBytes)) {
            currentOnSizeExceeded()
        } else {
            currentOnPicked(uri.toString())
        }
    }
    return remember(launcher) {
        ImagePicker { launcher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
    }
}
