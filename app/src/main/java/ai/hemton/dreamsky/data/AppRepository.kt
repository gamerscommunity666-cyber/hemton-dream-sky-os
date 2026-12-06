package ai.hemton.dreamsky.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    suspend fun loadInstalledApps(forceRefresh: Boolean = false): List<AppInfo> =
        withContext(Dispatchers.IO) {
            if (forceRefresh) {
                iconCache.clear()
            }

            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val resolveInfos: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    mainIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(mainIntent, 0)
            }

            val myPackage = context.packageName

            resolveInfos
                .asSequence()
                .filter { it.activityInfo != null && it.activityInfo.packageName != myPackage }
                .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
                .mapNotNull { resolveInfo ->
                    try {
                        val activityInfo = resolveInfo.activityInfo
                        val appInfo = activityInfo.applicationInfo
                        val pkg = activityInfo.packageName
                        val cls = activityInfo.name
                        val key = "$pkg/$cls"

                        val label = resolveInfo.loadLabel(packageManager)?.toString()?.trim()
                            ?.takeIf { it.isNotEmpty() } ?: pkg

                        val bitmap = iconCache[key] ?: run {
                            val drawable = resolveInfo.loadIcon(packageManager)
                            drawableToScaledImageBitmap(drawable, 108).also {
                                iconCache[key] = it
                            }
                        }

                        val category = classifyApp(appInfo, pkg)
                        val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                        AppInfo(
                            label = label,
                            packageName = pkg,
                            className = cls,
                            icon = bitmap,
                            category = category,
                            isSystemApp = isSystem
                        )
                    } catch (_: Exception) {
                        null
                    }
                }
                .sortedBy { it.label.lowercase() }
                .toList()
        }

    fun launchApp(app: AppInfo): Result<Unit> {
        return try {
            val explicitIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = app.componentName
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            if (explicitIntent.resolveActivity(packageManager) != null) {
                context.startActivity(explicitIntent)
                Result.success(Unit)
            } else {
                val fallback = packageManager.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    Result.success(Unit)
                } else {
                    Result.failure(IllegalStateException("${app.label} cannot be launched directly."))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchHemtonAiOrFallback(): LaunchAiOutcome {
        val knownAiPackages = listOf(
            "ai.hemton.assistant",
            "ai.hemton.app",
            "ai.hemton.ai",
            "com.google.android.apps.googleassistant",
            "com.google.android.apps.bard"
        )

        for (pkg in knownAiPackages) {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return try {
                    context.startActivity(intent)
                    LaunchAiOutcome.LaunchedApp(pkg)
                } catch (_: Exception) {
                    continue
                }
            }
        }

        val voiceIntent = Intent(Intent.ACTION_VOICE_COMMAND).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        if (voiceIntent.resolveActivity(packageManager) != null) {
            return try {
                context.startActivity(voiceIntent)
                LaunchAiOutcome.LaunchedSystemVoice
            } catch (_: Exception) {
                LaunchAiOutcome.Unavailable
            }
        }

        return LaunchAiOutcome.Unavailable
    }

    private fun classifyApp(appInfo: ApplicationInfo, packageName: String): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAME
                ApplicationInfo.CATEGORY_VIDEO -> return AppCategory.VIDEO_MEDIA
                ApplicationInfo.CATEGORY_AUDIO -> return AppCategory.AUDIO_MUSIC
            }
        }
        @Suppress("DEPRECATION")
        if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) {
            return AppCategory.GAME
        }

        val lower = packageName.lowercase()
        return when {
            lower.contains("game") ||
            lower.contains("pubg") ||
            lower.contains("freefire") ||
            lower.contains("roblox") ||
            lower.contains("minecraft") ||
            lower.contains("supercell") ||
            lower.contains("gameloft") -> AppCategory.GAME

            lower.contains("youtube") ||
            lower.contains("netflix") ||
            lower.contains("hotstar") ||
            lower.contains("primevideo") ||
            lower.contains("disney") ||
            lower.contains("jiocinema") ||
            lower.contains("vlc") ||
            lower.contains("mxplayer") ||
            lower.contains("twitch") -> AppCategory.VIDEO_MEDIA

            lower.contains("spotify") ||
            lower.contains("music") ||
            lower.contains("wynk") ||
            lower.contains("jiosaavn") ||
            lower.contains("gaana") ||
            lower.contains("audible") ||
            lower.contains("podcast") -> AppCategory.AUDIO_MUSIC

            else -> AppCategory.GENERAL
        }
    }

    private fun drawableToScaledImageBitmap(drawable: Drawable, targetSizePx: Int): ImageBitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            if (src.width <= targetSizePx && src.height <= targetSizePx) {
                return src.asImageBitmap()
            }
            val scaled = Bitmap.createScaledBitmap(src, targetSizePx, targetSizePx, true)
            return scaled.asImageBitmap()
        }

        val bitmap = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}

sealed interface LaunchAiOutcome {
    data class LaunchedApp(val packageName: String) : LaunchAiOutcome
    data object LaunchedSystemVoice : LaunchAiOutcome
    data object Unavailable : LaunchAiOutcome
}

