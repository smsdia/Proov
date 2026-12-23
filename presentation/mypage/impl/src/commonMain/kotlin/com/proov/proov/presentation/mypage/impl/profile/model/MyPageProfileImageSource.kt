package com.proov.proov.presentation.mypage.impl.profile.model

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import proov.core.designsystem.generated.resources.ic_camera
import proov.core.designsystem.generated.resources.ic_image
import proov.core.designsystem.generated.resources.ic_user_outline_24
import proov.presentation.mypage.impl.generated.resources.Res
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_image_source_camera
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_image_source_default
import proov.presentation.mypage.impl.generated.resources.mypage_profile_edit_image_source_gallery
import proov.core.designsystem.generated.resources.Res as DesignRes

/** 프로필 사진 변경 바텀시트의 항목. 선언 순서가 화면 노출 순서이고, [DEFAULT]는 사진을 지워 기본 마스코트로 되돌린다. */
internal enum class MyPageProfileImageSource(val label: StringResource, val icon: DrawableResource) {
    GALLERY(Res.string.mypage_profile_edit_image_source_gallery, DesignRes.drawable.ic_image),
    CAMERA(Res.string.mypage_profile_edit_image_source_camera, DesignRes.drawable.ic_camera),
    DEFAULT(Res.string.mypage_profile_edit_image_source_default, DesignRes.drawable.ic_user_outline_24),
}
