package com.proov.proov.presentation.crew.impl.promise.verification.model

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import proov.core.designsystem.generated.resources.ic_camera
import proov.core.designsystem.generated.resources.ic_image
import proov.presentation.crew.impl.generated.resources.Res
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_image_source_camera
import proov.presentation.crew.impl.generated.resources.crew_promise_verification_image_source_gallery
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 인증 사진을 가져올 곳. 사진 선택 바텀시트의 항목이며 고르면 해당 시스템 화면을 연다. */
internal enum class CrewPromiseVerificationImageSource(val label: StringResource, val icon: DrawableResource) {
    CAMERA(Res.string.crew_promise_verification_image_source_camera, DesignRes.drawable.ic_camera),
    GALLERY(Res.string.crew_promise_verification_image_source_gallery, DesignRes.drawable.ic_image),
}
