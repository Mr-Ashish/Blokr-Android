package com.microapplab.blokr.ui.theme

import androidx.compose.ui.graphics.Color

// Light Theme Colors - Focus-oriented design
val FocusBlue = Color(0xFF1976D2)          // Primary focus color
val FocusBlueDark = Color(0xFF0D47A1)      // Darker variant
val FocusBlueLight = Color(0xFF64B5F6)     // Lighter variant

val SuccessGreen = Color(0xFF4CAF50)       // Success/completion color
val SuccessGreenDark = Color(0xFF1B5E20)   // Darker variant
val SuccessGreenLight = Color(0xFF81C784)  // Lighter variant

val WarningOrange = Color(0xFFFF9800)      // Warning/attention color
val WarningOrangeDark = Color(0xFFE65100)  // Darker variant
val WarningOrangeLight = Color(0xFFFFB74D) // Lighter variant

val GentleRed = Color(0xFFE57373)          // Error/blocking color (gentle)
val GentleRedDark = Color(0xFFC62828)      // Darker variant
val GentleRedLight = Color(0xFFEF5350)     // Lighter variant

// Neutral Colors
val NeutralGray = Color(0xFF9E9E9E)
val NeutralGrayDark = Color(0xFF424242)
val NeutralGrayLight = Color(0xFFE0E0E0)

val BackgroundLight = Color(0xFFF5F5F5)    // Light gray background
val SurfaceLight = Color(0xFFFFFFFF)       // White surface
val OnSurfaceLight = Color(0xFF212121)     // Dark text on light surface

// Dark Theme Colors - OLED optimized
val BackgroundDark = Color(0xFF000000)     // Pure black for OLED
val SurfaceDark = Color(0xFF121212)        // Dark surface
val SurfaceVariantDark = Color(0xFF1E1E1E) // Slightly lighter dark surface
val OnSurfaceDark = Color(0xFFE0E0E0)      // Light text on dark surface
val OnSurfaceVariantDark = Color(0xFFB0B0B0) // Muted light text

// Gradient colors for motivational screens
val GradientStart = Color(0xFF64B5F6)      // Light blue
val GradientEnd = Color(0xFF1976D2)        // Focus blue

// Blocking screen colors
val BlockOverlayBackground = Color(0xCC000000) // Semi-transparent black
val BlockCardBackground = Color(0xFFFFFFFF)    // White card background
val BlockCardBackgroundDark = Color(0xFF2D2D2D) // Dark card background