package ai.hemton.dreamsky.data

import android.content.ComponentName
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

enum class AppCategory {
    GENERAL,
    GAME,
    VIDEO_MEDIA,
    AUDIO_MUSIC
}

@Immutable
data class AppInfo(
    val label: String,
    val packageName: String,
    val className: String,
    val icon: ImageBitmap?,
    val category: AppCategory,
    val isSystemApp: Boolean
) {
    val componentName: ComponentName
        get() = ComponentName(packageName, className)

    val isEntertainment: Boolean
        get() = category == AppCategory.GAME ||
                category == AppCategory.VIDEO_MEDIA ||
                category == AppCategory.AUDIO_MUSIC
}

