package rocks.gorjan.gokixp

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.os.Process
import android.util.Log
import android.view.View

object AppLaunchHelper {
    private const val TAG = "AppLaunchHelper"

    fun launchApp(context: Context, packageName: String, sourceView: View? = null): Boolean {
        val sourceBounds = sourceView?.let { getViewBoundsOnScreen(it) }
        val optionsBundle = buildLaunchOptions(sourceView)?.toBundle()

        try {
            val launcherApps = context.getSystemService(LauncherApps::class.java)
            if (launcherApps != null) {
                val userHandle = Process.myUserHandle()
                val activities = launcherApps.getActivityList(packageName, userHandle)
                if (!activities.isNullOrEmpty()) {
                    launcherApps.startMainActivity(
                        activities[0].componentName,
                        userHandle,
                        sourceBounds,
                        optionsBundle
                    )
                    return true
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "LauncherApps launch failed for $packageName, falling back to startActivity", e)
        }

        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            if (sourceBounds != null) {
                intent.sourceBounds = sourceBounds
            }
            if (optionsBundle != null) {
                context.startActivity(intent, optionsBundle)
            } else {
                context.startActivity(intent)
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch app: $packageName", e)
            false
        }
    }

    private fun buildLaunchOptions(sourceView: View?): ActivityOptions? {
        if (sourceView != null && sourceView.width > 0 && sourceView.height > 0) {
            return ActivityOptions.makeClipRevealAnimation(
                sourceView,
                0,
                0,
                sourceView.width,
                sourceView.height
            )
        }
        return null
    }

    private fun getViewBoundsOnScreen(view: View): Rect? {
        if (view.width <= 0 || view.height <= 0) return null
        val pos = IntArray(2)
        view.getLocationOnScreen(pos)
        return Rect(pos[0], pos[1], pos[0] + view.width, pos[1] + view.height)
    }
}
