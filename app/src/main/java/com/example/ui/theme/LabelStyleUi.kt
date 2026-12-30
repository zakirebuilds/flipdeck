package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.LabelStyleDefaults

/**
 * Resolves pure-Kotlin label color/icon keys to Compose [Color] and [ImageVector].
 */
object LabelStyleUi {

    @Composable
    fun resolveColor(colorKey: String?, darkTheme: Boolean = isSystemInDarkTheme()): Color {
        return colorForTheme(colorKey, darkTheme)
    }

    fun colorForTheme(colorKey: String?, isDark: Boolean): Color {
        val option = LabelStyleDefaults.colorOption(colorKey)
        return Color(if (isDark) option.darkHex else option.hex)
    }

    fun resolveColorOnDarkSurface(colorKey: String?, surfaceColor: Color): Color {
        val isDark = surfaceColor.luminance() < 0.5f
        return colorForTheme(colorKey, isDark)
    }

    fun resolveIcon(iconKey: String?): ImageVector {
        return when (LabelStyleDefaults.normalizeIconKey(iconKey)) {
            "menu_book" -> Icons.Rounded.MenuBook
            "school" -> Icons.Rounded.School
            "account_balance" -> Icons.Rounded.AccountBalance
            "calculate" -> Icons.Rounded.Calculate
            "translate" -> Icons.Rounded.Translate
            "edit_note" -> Icons.Rounded.EditNote
            "quiz" -> Icons.Rounded.Quiz
            "style" -> Icons.Rounded.Style
            "auto_stories" -> Icons.Rounded.AutoStories
            "history_edu" -> Icons.Rounded.HistoryEdu
            "library_books" -> Icons.Rounded.LibraryBooks
            "assignment" -> Icons.Rounded.Assignment
            "science" -> Icons.Rounded.Science
            "biotech" -> Icons.Rounded.Biotech
            "code" -> Icons.Rounded.Code
            "terminal" -> Icons.Rounded.Terminal
            "memory" -> Icons.Rounded.Memory
            "engineering" -> Icons.Rounded.Engineering
            "architecture" -> Icons.Rounded.Architecture
            "medical_services" -> Icons.Rounded.MedicalServices
            "psychology" -> Icons.Rounded.Psychology
            "public" -> Icons.Rounded.Public
            "eco" -> Icons.Rounded.Eco
            "bolt" -> Icons.Rounded.Bolt
            "palette" -> Icons.Rounded.Palette
            "music_note" -> Icons.Rounded.MusicNote
            "gavel" -> Icons.Rounded.Gavel
            "business_center" -> Icons.Rounded.BusinessCenter
            "trending_up" -> Icons.Rounded.TrendingUp
            "savings" -> Icons.Rounded.Savings
            "theater_comedy" -> Icons.Rounded.TheaterComedy
            "camera_alt" -> Icons.Rounded.CameraAlt
            "movie" -> Icons.Rounded.Movie
            "forum" -> Icons.Rounded.Forum
            "lightbulb" -> Icons.Rounded.Lightbulb
            "auto_awesome" -> Icons.Rounded.AutoAwesome
            "star" -> Icons.Rounded.Star
            "emoji_events" -> Icons.Rounded.EmojiEvents
            "flag" -> Icons.Rounded.Flag
            "explore" -> Icons.Rounded.Explore
            "fitness_center" -> Icons.Rounded.FitnessCenter
            "restaurant" -> Icons.Rounded.Restaurant
            "extension" -> Icons.Rounded.Extension
            "timer" -> Icons.Rounded.Timer
            "rocket_launch" -> Icons.Rounded.RocketLaunch
            "workspace_premium" -> Icons.Rounded.WorkspacePremium
            else -> Icons.Rounded.MenuBook
        }
    }
}
