package com.thiagoneves.uiplayground.service

import androidx.compose.ui.graphics.Color
import com.thiagoneves.uiplayground.model.ActionType
import com.thiagoneves.uiplayground.model.ComponentSize
import com.thiagoneves.uiplayground.model.LayoutInstruction

/**
 * Mocked implementation of PromptProcessor that returns predefined responses
 * for supported prompts. This allows the app to work without external AI services.
 */
class MockedPromptProcessor : PromptProcessor {

    override suspend fun processPrompt(prompt: String): LayoutInstruction {
        // Input validation
        if (prompt.isBlank()) {
            return LayoutInstruction(
                action = ActionType.MODIFY_COMPONENT,
                success = false,
                message = "⚠️ Please enter a command."
            )
        }
        
        if (prompt.length > 200) {
            return LayoutInstruction(
                action = ActionType.MODIFY_COMPONENT,
                success = false,
                message = "⚠️ Command too long. Please keep it under 200 characters."
            )
        }
        
        val normalizedPrompt = prompt.lowercase().trim()
        
        // Handle empty or whitespace-only prompts after normalization
        if (normalizedPrompt.isEmpty()) {
            return LayoutInstruction(
                action = ActionType.MODIFY_COMPONENT,
                success = false,
                message = "⚠️ Please enter a valid command."
            )
        }
        
        return when {
            // Background color changes
            normalizedPrompt.contains("background") && normalizedPrompt.contains("blue") -> {
                LayoutInstruction(
                    action = ActionType.CHANGE_BACKGROUND,
                    properties = mapOf("color" to Color.Blue),
                    success = true,
                    message = "Background changed to blue"
                )
            }
            
            normalizedPrompt.contains("background") && normalizedPrompt.contains("red") -> {
                LayoutInstruction(
                    action = ActionType.CHANGE_BACKGROUND,
                    properties = mapOf("color" to Color.Red),
                    success = true,
                    message = "Background changed to red"
                )
            }
            
            normalizedPrompt.contains("background") && normalizedPrompt.contains("green") -> {
                LayoutInstruction(
                    action = ActionType.CHANGE_BACKGROUND,
                    properties = mapOf("color" to Color.Green),
                    success = true,
                    message = "Background changed to green"
                )
            }
            
            // Profile card size changes
            normalizedPrompt.contains("profile") && normalizedPrompt.contains("larger") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    targetComponent = "profile_card",
                    properties = mapOf("size" to ComponentSize.LARGE),
                    success = true,
                    message = "Profile card made larger"
                )
            }
            
            normalizedPrompt.contains("profile") && normalizedPrompt.contains("smaller") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    targetComponent = "profile_card",
                    properties = mapOf("size" to ComponentSize.SMALL),
                    success = true,
                    message = "Profile card made smaller"
                )
            }
            
            normalizedPrompt.contains("profile") && normalizedPrompt.contains("medium") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    targetComponent = "profile_card",
                    properties = mapOf("size" to ComponentSize.MEDIUM),
                    success = true,
                    message = "Profile card set to medium size"
                )
            }
            
            // Component visibility changes
            normalizedPrompt.contains("hide") && normalizedPrompt.contains("dashboard") -> {
                LayoutInstruction(
                    action = ActionType.HIDE_COMPONENT,
                    targetComponent = "dashboard_card",
                    success = true,
                    message = "Dashboard hidden"
                )
            }
            
            normalizedPrompt.contains("show") && normalizedPrompt.contains("dashboard") -> {
                LayoutInstruction(
                    action = ActionType.SHOW_COMPONENT,
                    targetComponent = "dashboard_card",
                    success = true,
                    message = "Dashboard shown"
                )
            }
            
            normalizedPrompt.contains("hide") && normalizedPrompt.contains("button") -> {
                LayoutInstruction(
                    action = ActionType.HIDE_COMPONENT,
                    targetComponent = "custom_button",
                    success = true,
                    message = "Button hidden"
                )
            }
            
            normalizedPrompt.contains("show") && normalizedPrompt.contains("button") -> {
                LayoutInstruction(
                    action = ActionType.SHOW_COMPONENT,
                    targetComponent = "custom_button",
                    success = true,
                    message = "Button shown"
                )
            }
            
            // Button color changes
            normalizedPrompt.contains("button") && normalizedPrompt.contains("green") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    targetComponent = "custom_button",
                    properties = mapOf("color" to Color.Green),
                    success = true,
                    message = "Button color changed to green"
                )
            }
            
            normalizedPrompt.contains("button") && normalizedPrompt.contains("red") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    targetComponent = "custom_button",
                    properties = mapOf("color" to Color.Red),
                    success = true,
                    message = "Button color changed to red"
                )
            }
            
            normalizedPrompt.contains("button") && normalizedPrompt.contains("blue") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    targetComponent = "custom_button",
                    properties = mapOf("color" to Color.Blue),
                    success = true,
                    message = "Button color changed to blue"
                )
            }
            
            // Reset functionality
            normalizedPrompt.contains("reset") -> {
                LayoutInstruction(
                    action = ActionType.RESET_UI,
                    success = true,
                    message = "UI reset to initial state"
                )
            }
            
            // Handle partial matches with helpful suggestions
            normalizedPrompt.contains("background") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    success = false,
                    message = "⚠️ I understand you want to change the background, but please specify a color. Try: 'change background to blue/red/green'"
                )
            }
            
            normalizedPrompt.contains("profile") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    success = false,
                    message = "⚠️ I understand you want to modify the profile card. Try: 'make profile larger/smaller/medium'"
                )
            }
            
            normalizedPrompt.contains("button") && !normalizedPrompt.contains("hide") && !normalizedPrompt.contains("show") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    success = false,
                    message = "⚠️ I understand you want to modify the button. Try: 'green button', 'red button', 'blue button', 'hide button', or 'show button'"
                )
            }
            
            normalizedPrompt.contains("dashboard") && !normalizedPrompt.contains("hide") && !normalizedPrompt.contains("show") -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    success = false,
                    message = "⚠️ I understand you want to modify the dashboard. Try: 'hide dashboard' or 'show dashboard'"
                )
            }
            
            // Unrecognized prompts
            else -> {
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    success = false,
                    message = "❌ Command not recognized. Try these examples:\n" +
                            "• 'change background to [blue/red/green]'\n" +
                            "• 'make profile [larger/smaller/medium]'\n" +
                            "• '[hide/show] [dashboard/button]'\n" +
                            "• '[green/red/blue] button'\n" +
                            "• 'reset everything'"
                )
            }
        }
    }
}