package com.proov.proov.core.designsystem.platform

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

@Composable
actual fun rememberImagePicker(
    onPicked: (String) -> Unit,
): ImagePicker {
    val currentOnPicked by rememberUpdatedState(onPicked)
    val launcher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        uri?.let { currentOnPicked(it.toString()) }
    }
    return remember(launcher) {
        ImagePicker { launcher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
    }
}
