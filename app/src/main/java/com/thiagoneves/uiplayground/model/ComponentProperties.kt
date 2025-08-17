package com.thiagoneves.uiplayground.model

import androidx.compose.ui.graphics.Color

/**
 * Enum defining standard component sizes
 */
enum class ComponentSize {
    SMALL,
    MEDIUM,
    LARGE
}

/**
 * Data class for Profile Card component properties
 */
data class ProfileCardProperties(
    val name: String = "John Doe",
    val title: String = "Software Developer",
    val avatarColor: Color = Color.Gray,
    val cardColor: Color = Color.White,
    val size: ComponentSize = ComponentSize.MEDIUM
)

/**
 * Data class for Button component properties
 */
data class ButtonProperties(
    val text: String = "Click Me",
    val color: Color = Color.Blue,
    val size: ComponentSize = ComponentSize.MEDIUM,
    val enabled: Boolean = true
)

/**
 * Data class for Dashboard Card component properties
 */
data class DashboardCardProperties(
    val title: String = "Dashboard",
    val value: String = "42",
    val icon: String = "chart",
    val color: Color = Color.Green
)