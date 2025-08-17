package com.thiagoneves.uiplayground.model

/**
 * Represents a structured instruction for modifying the UI layout
 * Generated from processed user prompts
 */
data class LayoutInstruction(
    val action: ActionType,
    val targetComponent: String? = null,
    val properties: Map<String, Any> = emptyMap(),
    val success: Boolean = true,
    val message: String = ""
)

/**
 * Enum defining the different types of actions that can be performed on the UI
 */
enum class ActionType {
    MODIFY_COMPONENT,
    CHANGE_BACKGROUND,
    RESET_UI,
    SHOW_COMPONENT,
    HIDE_COMPONENT
}