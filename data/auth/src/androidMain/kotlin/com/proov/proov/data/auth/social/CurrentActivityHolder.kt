package com.proov.proov.data.auth.social

import android.app.Activity
import android.app.Application
import android.os.Bundle
import java.lang.ref.WeakReference

/**
 * 화면을 띄우는 소셜 SDK에 넘길 현재 Activity. 카카오는 Application Context를 받지 않으므로 필요하다.
 * [WeakReference]로만 들고 있어 Activity를 붙잡지 않으며, `data:auth` 밖에서는 쓰지 않는다.
 */
internal object CurrentActivityHolder : Application.ActivityLifecycleCallbacks {
    private var current: WeakReference<Activity>? = null

    /** 지금 앞에 있는 Activity. 앱이 백그라운드이거나 아직 화면이 없으면 `null`. */
    fun activity(): Activity? = current?.get()?.takeUnless { it.isFinishing || it.isDestroyed }

    override fun onActivityResumed(
        activity: Activity,
    ) {
        current = WeakReference(activity)
    }

    override fun onActivityDestroyed(
        activity: Activity,
    ) {
        if (current?.get() === activity) current = null
    }

    override fun onActivityCreated(
        activity: Activity,
        savedInstanceState: Bundle?,
    ) = Unit

    override fun onActivityStarted(
        activity: Activity,
    ) = Unit

    override fun onActivityPaused(
        activity: Activity,
    ) = Unit

    override fun onActivityStopped(
        activity: Activity,
    ) = Unit

    override fun onActivitySaveInstanceState(
        activity: Activity,
        outState: Bundle,
    ) = Unit
}
