package com.thiagoneves.uiplayground

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.thiagoneves.uiplayground.model.*
import com.thiagoneves.uiplayground.service.FirebaseAIPromptProcessor
import com.thiagoneves.uiplayground.service.PromptProcessor

import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    // Mutable state for UI Playground
    private val _uiState = mutableStateOf(createInitialState())
    val uiState: State<UIPlaygroundState> = _uiState

    // Prompt processor for handling user commands
    private val promptProcessor: PromptProcessor = FirebaseAIPromptProcessor()

    // No initialization needed - FirebaseAIPromptProcessor handles Firebase AI setup

    /**
     * Creates the initial state with default components
     */
    private fun createInitialState(): UIPlaygroundState {
        val initialComponents = listOf(
            UIComponentState(
                id = "profile_card_1",
                type = ComponentType.PROFILE_CARD,
                properties = mapOf(
                    "name" to "John Doe",
                    "title" to "Software Developer",
                    "avatarColor" to Color.Gray,
                    "cardColor" to Color.White,
                    "size" to ComponentSize.MEDIUM
                )
            ),
            UIComponentState(
                id = "button_1",
                type = ComponentType.BUTTON,
                properties = mapOf(
                    "text" to "Click Me",
                    "color" to Color.Blue,
                    "size" to ComponentSize.MEDIUM,
                    "enabled" to true
                )
            ),
            UIComponentState(
                id = "dashboard_card_1",
                type = ComponentType.DASHBOARD_CARD,
                properties = mapOf(
                    "title" to "Dashboard",
                    "value" to "42",
                    "icon" to "chart",
                    "color" to Color.Green
                )
            )
        )

        return UIPlaygroundState(
            title = "UI Playground",
            backgroundColor = Color.White,
            components = initialComponents
        )
    }

    /**
     * Updates the background color of the playground
     */
    fun updateBackgroundColor(color: Color) {
        _uiState.value = _uiState.value.copy(backgroundColor = color)
    }

    /**
     * Updates properties of a specific component
     */
    fun updateComponentProperties(componentId: String, properties: Map<String, Any>) {
        val updatedComponents = _uiState.value.components.map { component ->
            if (component.id == componentId) {
                component.copy(properties = component.properties + properties)
            } else {
                component
            }
        }
        _uiState.value = _uiState.value.copy(components = updatedComponents)
    }

    /**
     * Updates the visibility of a specific component
     */
    fun updateComponentVisibility(componentId: String, isVisible: Boolean) {
        val updatedComponents = _uiState.value.components.map { component ->
            if (component.id == componentId) {
                component.copy(isVisible = isVisible)
            } else {
                component
            }
        }
        _uiState.value = _uiState.value.copy(components = updatedComponents)
    }

    /**
     * Updates the current prompt being processed
     */
    fun updateCurrentPrompt(prompt: String) {
        _uiState.value = _uiState.value.copy(currentPrompt = prompt)
    }

    /**
     * Updates the processing state
     */
    fun updateProcessingState(isProcessing: Boolean) {
        _uiState.value = _uiState.value.copy(isProcessing = isProcessing)
    }

    /**
     * Updates the feedback message
     */
    fun updateFeedbackMessage(message: String) {
        _uiState.value = _uiState.value.copy(feedbackMessage = message)
        
        // Auto-clear feedback message after 5 seconds for success messages
        if (message.startsWith("✅")) {
            viewModelScope.launch {
                kotlinx.coroutines.delay(5000)
                // Only clear if the message hasn't changed
                if (_uiState.value.feedbackMessage == message) {
                    _uiState.value = _uiState.value.copy(feedbackMessage = "")
                }
            }
        }
    }
    
    /**
     * Clears the current feedback message
     */
    fun clearFeedbackMessage() {
        _uiState.value = _uiState.value.copy(feedbackMessage = "")
    }

    /**
     * Resets the UI to its initial state
     */
    fun resetToInitialState() {
        _uiState.value = createInitialState()
    }

    /**
     * Processes a user prompt and updates the UI accordingly
     */
    fun processPrompt(prompt: String) {
        // Validate input
        if (prompt.isBlank()) {
            updateFeedbackMessage("⚠️ Please enter a command before submitting.")
            return
        }
        
        if (prompt.length > 200) {
            updateFeedbackMessage("⚠️ Command too long. Please keep it under 200 characters.")
            return
        }
        
        // Update current prompt and set processing state
        updateCurrentPrompt(prompt)
        updateProcessingState(true)
        updateFeedbackMessage("")
        
        viewModelScope.launch {
            try {
                // Process the prompt using the prompt processor
                val layoutInstruction = promptProcessor.processPrompt(prompt)
                
                // Apply the layout instruction to update the UI
                val applicationResult = applyLayoutInstruction(layoutInstruction)
                
                // Update feedback message based on success/failure
                val finalMessage = if (layoutInstruction.success && applicationResult) {
                    "✅ ${layoutInstruction.message}"
                } else if (!layoutInstruction.success) {
                    layoutInstruction.message
                } else {
                    "⚠️ Command understood but couldn't be applied. Please try again."
                }
                
                updateFeedbackMessage(finalMessage)
                updateProcessingState(false)
                updateCurrentPrompt("")
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error processing prompt: ${e.message}", e)
                val errorMessage = when (e) {
                    is IllegalArgumentException -> "⚠️ Invalid command format: ${e.message}"
                    is IllegalStateException -> "⚠️ Cannot apply command in current state: ${e.message}"
                    else -> "❌ Unexpected error occurred. Please try again."
                }
                updateFeedbackMessage(errorMessage)
                updateProcessingState(false)
                updateCurrentPrompt("")
            }
        }
    }

    /**
     * Applies a layout instruction to update the UI state
     * Returns true if the instruction was successfully applied, false otherwise
     */
    private fun applyLayoutInstruction(instruction: LayoutInstruction): Boolean {
        if (!instruction.success) {
            // If the instruction failed, we don't apply any changes
            return false
        }

        return try {
            when (instruction.action) {
                ActionType.CHANGE_BACKGROUND -> {
                    val color = instruction.properties["color"] as? Color
                    if (color != null) {
                        updateBackgroundColor(color)
                        true
                    } else {
                        Log.w("MainViewModel", "Background color change requested but no valid color provided")
                        false
                    }
                }
                
                ActionType.MODIFY_COMPONENT -> {
                    val targetComponent = instruction.targetComponent
                    if (targetComponent != null) {
                        // Find the component ID that matches the target
                        val componentId = findComponentIdByTarget(targetComponent)
                        if (componentId != null) {
                            // Validate that the component exists
                            val componentExists = _uiState.value.components.any { it.id == componentId }
                            if (componentExists) {
                                updateComponentProperties(componentId, instruction.properties)
                                true
                            } else {
                                Log.w("MainViewModel", "Component $componentId not found in current state")
                                false
                            }
                        } else {
                            Log.w("MainViewModel", "Unknown target component: $targetComponent")
                            false
                        }
                    } else {
                        Log.w("MainViewModel", "Component modification requested but no target specified")
                        false
                    }
                }
                
                ActionType.SHOW_COMPONENT -> {
                    val targetComponent = instruction.targetComponent
                    if (targetComponent != null) {
                        val componentId = findComponentIdByTarget(targetComponent)
                        if (componentId != null) {
                            val componentExists = _uiState.value.components.any { it.id == componentId }
                            if (componentExists) {
                                updateComponentVisibility(componentId, true)
                                true
                            } else {
                                Log.w("MainViewModel", "Component $componentId not found for show operation")
                                false
                            }
                        } else {
                            Log.w("MainViewModel", "Unknown target component for show: $targetComponent")
                            false
                        }
                    } else {
                        Log.w("MainViewModel", "Show component requested but no target specified")
                        false
                    }
                }
                
                ActionType.HIDE_COMPONENT -> {
                    val targetComponent = instruction.targetComponent
                    if (targetComponent != null) {
                        val componentId = findComponentIdByTarget(targetComponent)
                        if (componentId != null) {
                            val componentExists = _uiState.value.components.any { it.id == componentId }
                            if (componentExists) {
                                updateComponentVisibility(componentId, false)
                                true
                            } else {
                                Log.w("MainViewModel", "Component $componentId not found for hide operation")
                                false
                            }
                        } else {
                            Log.w("MainViewModel", "Unknown target component for hide: $targetComponent")
                            false
                        }
                    } else {
                        Log.w("MainViewModel", "Hide component requested but no target specified")
                        false
                    }
                }
                
                ActionType.RESET_UI -> {
                    resetToInitialState()
                    true
                }
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error applying layout instruction: ${e.message}", e)
            false
        }
    }

    /**
     * Maps target component names from prompts to actual component IDs
     */
    private fun findComponentIdByTarget(target: String): String? {
        return when (target.lowercase()) {
            "profile_card" -> "profile_card_1"
            "custom_button", "button" -> "button_1"
            "dashboard_card", "dashboard" -> "dashboard_card_1"
            else -> null
        }
    }


}