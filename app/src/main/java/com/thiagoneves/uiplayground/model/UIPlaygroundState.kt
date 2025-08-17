package com.thiagoneves.uiplayground.model

import androidx.compose.ui.graphics.Color

/**
 * Main state class for the UI Playground application
 * Contains the overall state of the playground including title, background, and components
 */
data class UIPlaygroundState(
    val title: String = "UI Playground",
    val backgroundColor: Color = Color.White,
    val components: List<UIComponentState> = emptyList(),
    val isProcessing: Boolean = false,
    val currentPrompt: String = "",
    val feedbackMessage: String = ""
)