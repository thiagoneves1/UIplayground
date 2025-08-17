package com.thiagoneves.uiplayground.model

/**
 * Represents the state of an individual UI component in the playground
 */
data class UIComponentState(
    val id: String,
    val type: ComponentType,
    val properties: Map<String, Any>,
    val isVisible: Boolean = true
)

/**
 * Enum defining the different types of UI components available in the playground
 */
enum class ComponentType {
    PROFILE_CARD,
    BUTTON,
    TEXT_FIELD,
    DASHBOARD_CARD,
    FORM_SECTION
}