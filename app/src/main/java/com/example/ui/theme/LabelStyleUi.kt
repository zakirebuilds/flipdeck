package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CoPresent
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Hiking
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.LabelStyleDefaults

/**
 * Resolves pure-Kotlin label color/icon keys (including custom #RRGGBB colors)
 * to Compose [Color] and [ImageVector].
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

    fun contrastIconTint(background: Color): Color {
        return if (background.luminance() > 0.58f) Color(0xFF1A1424) else Color.White
    }

    fun resolveIcon(iconKey: String?): ImageVector {
        return when (LabelStyleDefaults.normalizeIconKey(iconKey)) {
            // Study & Academics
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
            "bookmark" -> Icons.Rounded.Bookmark
            "fact_check" -> Icons.Rounded.FactCheck
            "spellcheck" -> Icons.Rounded.Spellcheck
            "abc" -> Icons.Rounded.Abc
            "functions" -> Icons.Rounded.Functions
            "draw" -> Icons.Rounded.Draw
            "co_present" -> Icons.Rounded.CoPresent
            "hourglass_top" -> Icons.Rounded.HourglassTop
            // Science & Tech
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
            "vaccines" -> Icons.Rounded.Vaccines
            "data_object" -> Icons.Rounded.DataObject
            "hub" -> Icons.Rounded.Hub
            "satellite_alt" -> Icons.Rounded.SatelliteAlt
            "insights" -> Icons.Rounded.Insights
            "smart_toy" -> Icons.Rounded.SmartToy
            "storage" -> Icons.Rounded.Storage
            "security" -> Icons.Rounded.Security
            "cloud" -> Icons.Rounded.Cloud
            "electric_bolt" -> Icons.Rounded.ElectricBolt
            "bug_report" -> Icons.Rounded.BugReport
            "sensors" -> Icons.Rounded.Sensors
            // Arts & Media
            "palette" -> Icons.Rounded.Palette
            "brush" -> Icons.Rounded.Brush
            "color_lens" -> Icons.Rounded.ColorLens
            "music_note" -> Icons.Rounded.MusicNote
            "piano" -> Icons.Rounded.Piano
            "headphones" -> Icons.Rounded.Headphones
            "graphic_eq" -> Icons.Rounded.GraphicEq
            "mic" -> Icons.Rounded.Mic
            "podcasts" -> Icons.Rounded.Podcasts
            "theater_comedy" -> Icons.Rounded.TheaterComedy
            "camera_alt" -> Icons.Rounded.CameraAlt
            "movie" -> Icons.Rounded.Movie
            "collections" -> Icons.Rounded.Collections
            "newspaper" -> Icons.Rounded.Newspaper
            "forum" -> Icons.Rounded.Forum
            "sports_esports" -> Icons.Rounded.SportsEsports
            // Society & Work
            "gavel" -> Icons.Rounded.Gavel
            "balance" -> Icons.Rounded.Balance
            "business_center" -> Icons.Rounded.BusinessCenter
            "work" -> Icons.Rounded.Work
            "trending_up" -> Icons.Rounded.TrendingUp
            "savings" -> Icons.Rounded.Savings
            "account_balance_wallet" -> Icons.Rounded.AccountBalanceWallet
            "storefront" -> Icons.Rounded.Storefront
            "groups" -> Icons.Rounded.Groups
            "handshake" -> Icons.Rounded.Handshake
            "badge" -> Icons.Rounded.Badge
            "policy" -> Icons.Rounded.Policy
            "apartment" -> Icons.Rounded.Apartment
            "map" -> Icons.Rounded.Map
            // Health & Life
            "fitness_center" -> Icons.Rounded.FitnessCenter
            "restaurant" -> Icons.Rounded.Restaurant
            "local_cafe" -> Icons.Rounded.LocalCafe
            "healing" -> Icons.Rounded.Healing
            "spa" -> Icons.Rounded.Spa
            "self_improvement" -> Icons.Rounded.SelfImprovement
            "bedtime" -> Icons.Rounded.Bedtime
            "favorite" -> Icons.Rounded.Favorite
            "pets" -> Icons.Rounded.Pets
            "yard" -> Icons.Rounded.Yard
            "water_drop" -> Icons.Rounded.WaterDrop
            "directions_car" -> Icons.Rounded.DirectionsCar
            "directions_bike" -> Icons.Rounded.DirectionsBike
            "hiking" -> Icons.Rounded.Hiking
            // General
            "lightbulb" -> Icons.Rounded.Lightbulb
            "auto_awesome" -> Icons.Rounded.AutoAwesome
            "star" -> Icons.Rounded.Star
            "diamond" -> Icons.Rounded.Diamond
            "emoji_events" -> Icons.Rounded.EmojiEvents
            "flag" -> Icons.Rounded.Flag
            "explore" -> Icons.Rounded.Explore
            "flight" -> Icons.Rounded.Flight
            "navigation" -> Icons.Rounded.Navigation
            "sports_soccer" -> Icons.Rounded.SportsSoccer
            "extension" -> Icons.Rounded.Extension
            "timer" -> Icons.Rounded.Timer
            "rocket_launch" -> Icons.Rounded.RocketLaunch
            "workspace_premium" -> Icons.Rounded.WorkspacePremium
            "whatshot" -> Icons.Rounded.Whatshot
            "key" -> Icons.Rounded.Key
            "lock" -> Icons.Rounded.Lock
            "wb_sunny" -> Icons.Rounded.WbSunny
            "nights_stay" -> Icons.Rounded.NightsStay
            "layers" -> Icons.Rounded.Layers
            else -> Icons.Rounded.MenuBook
        }
    }
}
