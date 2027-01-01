package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Compost
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.Volcano
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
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
            // Study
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
            "description" -> Icons.Rounded.Description
            "spellcheck" -> Icons.Rounded.Spellcheck
            "functions" -> Icons.Rounded.Functions
            "abc" -> Icons.Rounded.Abc
            "draw" -> Icons.Rounded.Draw
            // STEM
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
            "satellite_alt" -> Icons.Rounded.SatelliteAlt
            "data_object" -> Icons.Rounded.DataObject
            "hub" -> Icons.Rounded.Hub
            "developer_board" -> Icons.Rounded.DeveloperBoard
            "vaccines" -> Icons.Rounded.Vaccines
            "medication" -> Icons.Rounded.Medication
            // Arts & Society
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
            "brush" -> Icons.Rounded.Brush
            "headphones" -> Icons.Rounded.Headphones
            "piano" -> Icons.Rounded.Piano
            "newspaper" -> Icons.Rounded.Newspaper
            "groups" -> Icons.Rounded.Groups
            "account_balance_wallet" -> Icons.Rounded.AccountBalanceWallet
            "balance" -> Icons.Rounded.Balance
            "mic" -> Icons.Rounded.Mic
            // Nature
            "forest" -> Icons.Rounded.Forest
            "park" -> Icons.Rounded.Park
            "pets" -> Icons.Rounded.Pets
            "water_drop" -> Icons.Rounded.WaterDrop
            "wb_sunny" -> Icons.Rounded.WbSunny
            "nights_stay" -> Icons.Rounded.NightsStay
            "terrain" -> Icons.Rounded.Terrain
            "air" -> Icons.Rounded.Air
            "local_florist" -> Icons.Rounded.LocalFlorist
            "compost" -> Icons.Rounded.Compost
            "agriculture" -> Icons.Rounded.Agriculture
            "thunderstorm" -> Icons.Rounded.Thunderstorm
            "ac_unit" -> Icons.Rounded.AcUnit
            "landscape" -> Icons.Rounded.Landscape
            "volcano" -> Icons.Rounded.Volcano
            "waves" -> Icons.Rounded.Waves
            "grass" -> Icons.Rounded.Grass
            "spa" -> Icons.Rounded.Spa
            // Tech & Travel
            "computer" -> Icons.Rounded.Computer
            "smartphone" -> Icons.Rounded.Smartphone
            "cloud" -> Icons.Rounded.Cloud
            "security" -> Icons.Rounded.Security
            "wifi" -> Icons.Rounded.Wifi
            "router" -> Icons.Rounded.Router
            "flight" -> Icons.Rounded.Flight
            "directions_car" -> Icons.Rounded.DirectionsCar
            "train" -> Icons.Rounded.Train
            "directions_boat" -> Icons.Rounded.DirectionsBoat
            "map" -> Icons.Rounded.Map
            "place" -> Icons.Rounded.Place
            "luggage" -> Icons.Rounded.Luggage
            "hotel" -> Icons.Rounded.Hotel
            "language" -> Icons.Rounded.Language
            "key" -> Icons.Rounded.Key
            "lock" -> Icons.Rounded.Lock
            "storage" -> Icons.Rounded.Storage
            // General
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
            "favorite" -> Icons.Rounded.Favorite
            "schedule" -> Icons.Rounded.Schedule
            "local_cafe" -> Icons.Rounded.LocalCafe
            "sports_soccer" -> Icons.Rounded.SportsSoccer
            "sports_esports" -> Icons.Rounded.SportsEsports
            "self_improvement" -> Icons.Rounded.SelfImprovement
            else -> Icons.Rounded.MenuBook
        }
    }
}
