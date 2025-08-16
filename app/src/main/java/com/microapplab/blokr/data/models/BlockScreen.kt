package com.microapplab.blokr.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data model for block screen configuration
 */
@Parcelize
data class BlockScreen(
    val id: String = "default",
    val title: String = "Stay Focused!",
    val message: String = "You blocked this app to stay focused. Take a deep breath and get back to what matters.",
    val backgroundImagePath: String? = null,
    val backgroundColor: String = "#FF6B35", // Default orange
    val textColor: String = "#FFFFFF",
    val showTimer: Boolean = true,
    val showMotivationalQuote: Boolean = true,
    val allowBreakthrough: Boolean = false,
    val breakthroughDelaySeconds: Int = 30,
    val actionButtonText: String = "Back to Focus",
    val mediaType: MediaType = MediaType.NONE,
    val mediaPath: String? = null,
    val remainingTimeMs: Long = 0L
) : Parcelable

@Parcelize
enum class MediaType : Parcelable {
    NONE,
    IMAGE,
    GIF,
    VIDEO
}

/**
 * Predefined motivational quotes for block screens
 */
object MotivationalQuotes {
    val quotes = listOf(
        "Focus is the gateway to achieving your dreams.",
        "Discipline is choosing between what you want now and what you want most.",
        "The future depends on what you do today.",
        "Success is the sum of small efforts repeated day in and day out.",
        "You are in control of your digital habits.",
        "Every moment of focus moves you closer to your goals.",
        "Distraction is the enemy of vision.",
        "Your future self will thank you for staying focused.",
        "Small consistent actions lead to big results.",
        "Choose progress over pleasure."
    )
    
    fun getRandomQuote(): String = quotes.random()
}