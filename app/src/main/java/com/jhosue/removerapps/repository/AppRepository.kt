package com.jhosue.removerapps.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import com.jhosue.removerapps.model.AppItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val packageManager: PackageManager = context.packageManager

    suspend fun getInstalledApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val packages = packageManager.getInstalledPackages(PackageManager.GET_META_DATA)
        
        packages.mapNotNull { packageInfo ->
            val appInfo = packageInfo.applicationInfo ?: return@mapNotNull null
            
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val label = packageManager.getApplicationLabel(appInfo).toString()
            val icon = try {
                packageManager.getApplicationIcon(appInfo).toBitmap()
            } catch (e: Exception) {
                null
            }
            val hasLauncher = packageManager.getLaunchIntentForPackage(packageInfo.packageName) != null
            val size = try {
                File(appInfo.sourceDir).length()
            } catch (e: Exception) {
                0L
            }
            val date = packageInfo.firstInstallTime
            
            AppItem(
                label = label,
                packageName = packageInfo.packageName,
                icon = icon,
                isSystem = isSystem,
                hasLauncherIntent = hasLauncher,
                size = size,
                date = date
            )
        }
    }

    suspend fun uninstallApp(packageName: String, isSystemApp: Boolean): Boolean = withContext(Dispatchers.IO) {
        if (isSystemApp) {
            try {
                val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "pm uninstall --user 0 $packageName"))
                process.waitFor()
                process.exitValue() == 0
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        } else {
            false
        }
    }

    fun getUninstallIntent(packageName: String): android.content.Intent {
        return android.content.Intent(android.content.Intent.ACTION_DELETE).apply {
            data = android.net.Uri.parse("package:$packageName")
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
        }
    }

    private fun Drawable.toBitmap(): Bitmap {
        if (this is BitmapDrawable) {
            return this.bitmap
        }
        val bitmap = Bitmap.createBitmap(
            if (intrinsicWidth > 0) intrinsicWidth else 1,
            if (intrinsicHeight > 0) intrinsicHeight else 1,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bitmap
    }
}
