package com.proov.proov.core.designsystem.platform

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

/** [uri] 파일이 [maxSizeBytes]보다 큰지 여부. 제한이 없거나 크기를 알 수 없으면 `false`로 보고 통과시킨다. */
internal fun Context.exceedsSize(
    uri: Uri,
    maxSizeBytes: Long?,
): Boolean {
    if (maxSizeBytes == null) return false
    val size = contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (index >= 0 && cursor.moveToFirst() && !cursor.isNull(index)) cursor.getLong(index) else null
    } ?: return false
    return size > maxSizeBytes
}
