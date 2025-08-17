package com.thiagoneves.uiplayground.service

import android.util.Log
import androidx.compose.ui.graphics.Color
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.thiagoneves.uiplayground.model.ActionType
import com.thiagoneves.uiplayground.model.ComponentSize
import com.thiagoneves.uiplayground.model.LayoutInstruction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/**
 * Firebase AI-powered implementation of PromptProcessor that uses Gemini for dynamic prompt interpretation
 * with fallback to mocked responses when LLM fails or is unavailable.
 */
class FirebaseAIPromptProcessor : PromptProcessor {
    
    private val mockedProcessor = MockedPromptProcessor()
    private val generativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-2.5-flash")
    }
    
    companion object {
        private const val TAG = "FirebaseAIPromptProcessor"
        private const val MAX_RETRIES = 2
    }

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

        return try {
            // Try Firebase AI first
            val aiResult = processWithFirebaseAI(prompt)
            if (aiResult.success) {
                Log.d(TAG, "Successfully processed prompt with Firebase AI: $prompt")
                aiResult
            } else {
                Log.w(TAG, "Firebase AI processing failed, falling back to mocked processor")
                fallbackToMockedProcessor(prompt)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in Firebase AI processing, falling back to mocked processor", e)
            fallbackToMockedProcessor(prompt)
        }
    }

    /**
     * Processes the prompt using Firebase AI with structured JSON response
     */
    private suspend fun processWithFirebaseAI(prompt: String): LayoutInstruction {
        return withContext(Dispatchers.IO) {
            try {
                val structuredPrompt = createStructuredPrompt(prompt)
                Log.d(TAG, "Sending structured prompt to Firebase AI")
                
                var lastException: Exception? = null
                repeat(MAX_RETRIES) { attempt ->
                    try {
                        val response = generativeModel.generateContent(structuredPrompt)
                        val responseText = response.text?.trim()
                        
                        if (responseText.isNullOrBlank()) {
                            Log.w(TAG, "Empty response from Firebase AI on attempt ${attempt + 1}")
                            return@repeat
                        }
                        
                        Log.d(TAG, "Firebase AI response: $responseText")
                        return@withContext parseAIResponse(responseText)
                        
                    } catch (e: Exception) {
                        lastException = e
                        Log.w(TAG, "Firebase AI attempt ${attempt + 1} failed: ${e.message}")
                        if (attempt < MAX_RETRIES - 1) {
                            kotlinx.coroutines.delay(1000) // Wait 1 second before retry
                        }
                    }
                }
                
                // If all retries failed
                Log.e(TAG, "All Firebase AI attempts failed", lastException)
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    success = false,
                    message = "AI service temporarily unavailable"
                )
                
            } catch (e: Exception) {
                Log.e(TAG, "Unexpected error in Firebase AI processing", e)
                LayoutInstruction(
                    action = ActionType.MODIFY_COMPONENT,
                    success = false,
                    message = "AI processing error"
                )
            }
        }
    }

    /**
     * Creates a structured prompt for Firebase AI that requests JSON layout instructions
     */
    private fun createStructuredPrompt(userPrompt: String): String {
        return """
You are a UI component controller for an Android app. Convert the user's natural language command into a JSON layout instruction.

Available components:
- profile_card: Has properties like size (SMALL/MEDIUM/LARGE), name, title, avatarColor, cardColor
- custom_button: Has properties like color, text, size (SMALL/MEDIUM/LARGE), enabled
- dashboard_card: Has properties like title, value, color, icon

Available actions:
- CHANGE_BACKGROUND: Changes the background color
- MODIFY_COMPONENT: Modifies component properties
- SHOW_COMPONENT: Makes a component visible
- HIDE_COMPONENT: Makes a component invisible
- RESET_UI: Resets everything to initial state

Available colors: Red, Blue, Green, White, Gray, Black, Yellow, Cyan, Magenta

User command: "$userPrompt"

Respond ONLY with valid JSON in this exact format:
{
  "action": "ACTION_TYPE",
  "targetComponent": "component_name_or_null",
  "properties": {
    "key": "value"
  },
  "success": true,
  "message": "Success message"
}

If the command is unclear or not supported, return:
{
  "action": "MODIFY_COMPONENT",
  "targetComponent": null,
  "properties": {},
  "success": false,
  "message": "Command not understood. Try: 'change background to blue', 'make profile larger', 'hide dashboard', 'green button', or 'reset'"
}

Examples:
- "change background to blue" → {"action": "CHANGE_BACKGROUND", "targetComponent": null, "properties": {"color": "Blue"}, "success": true, "message": "Background changed to blue"}
- "make profile larger" → {"action": "MODIFY_COMPONENT", "targetComponent": "profile_card", "properties": {"size": "LARGE"}, "success": true, "message": "Profile card made larger"}
- "hide dashboard" → {"action": "HIDE_COMPONENT", "targetComponent": "dashboard_card", "properties": {}, "success": true, "message": "Dashboard hidden"}
- "green button" → {"action": "MODIFY_COMPONENT", "targetComponent": "custom_button", "properties": {"color": "Green"}, "success": true, "message": "Button color changed to green"}
- "reset" → {"action": "RESET_UI", "targetComponent": null, "properties": {}, "success": true, "message": "UI reset to initial state"}
        """.trimIndent()
    }

    /**
     * Parses the AI response JSON and converts it to a LayoutInstruction
     */
    private fun parseAIResponse(responseText: String): LayoutInstruction {
        return try {
            // Extract JSON from response (in case there's extra text)
            val jsonStart = responseText.indexOf('{')
            val jsonEnd = responseText.lastIndexOf('}')
            
            if (jsonStart == -1 || jsonEnd == -1 || jsonStart >= jsonEnd) {
                Log.w(TAG, "No valid JSON found in response: $responseText")
                return createParseErrorInstruction()
            }
            
            val jsonString = responseText.substring(jsonStart, jsonEnd + 1)
            val jsonObject = JSONObject(jsonString)
            
            val action = parseActionType(jsonObject.getString("action"))
            val targetComponent = if (jsonObject.isNull("targetComponent")) null else jsonObject.getString("targetComponent")
            val success = jsonObject.getBoolean("success")
            val message = jsonObject.getString("message")
            
            val properties = mutableMapOf<String, Any>()
            if (jsonObject.has("properties")) {
                val propertiesJson = jsonObject.getJSONObject("properties")
                val keys = propertiesJson.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = parsePropertyValue(key, propertiesJson.getString(key))
                    properties[key] = value
                }
            }
            
            LayoutInstruction(
                action = action,
                targetComponent = targetComponent,
                properties = properties,
                success = success,
                message = message
            )
            
        } catch (e: JSONException) {
            Log.e(TAG, "JSON parsing error: ${e.message}", e)
            createParseErrorInstruction()
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error parsing AI response: ${e.message}", e)
            createParseErrorInstruction()
        }
    }

    /**
     * Parses action type string to ActionType enum
     */
    private fun parseActionType(actionString: String): ActionType {
        return try {
            ActionType.valueOf(actionString)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Unknown action type: $actionString, defaulting to MODIFY_COMPONENT")
            ActionType.MODIFY_COMPONENT
        }
    }

    /**
     * Parses property values and converts them to appropriate types
     */
    private fun parsePropertyValue(key: String, value: String): Any {
        return when (key.lowercase()) {
            "color" -> parseColor(value)
            "size" -> parseComponentSize(value)
            "enabled" -> value.toBoolean()
            else -> value // Keep as string for other properties
        }
    }

    /**
     * Parses color string to Color object
     */
    private fun parseColor(colorString: String): Color {
        return when (colorString.lowercase()) {
            "red" -> Color.Red
            "blue" -> Color.Blue
            "green" -> Color.Green
            "white" -> Color.White
            "gray", "grey" -> Color.Gray
            "black" -> Color.Black
            "yellow" -> Color.Yellow
            "cyan" -> Color.Cyan
            "magenta" -> Color.Magenta
            else -> {
                Log.w(TAG, "Unknown color: $colorString, defaulting to Blue")
                Color.Blue
            }
        }
    }

    /**
     * Parses component size string to ComponentSize enum
     */
    private fun parseComponentSize(sizeString: String): ComponentSize {
        return try {
            ComponentSize.valueOf(sizeString.uppercase())
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Unknown size: $sizeString, defaulting to MEDIUM")
            ComponentSize.MEDIUM
        }
    }

    /**
     * Creates a standard error instruction for parsing failures
     */
    private fun createParseErrorInstruction(): LayoutInstruction {
        return LayoutInstruction(
            action = ActionType.MODIFY_COMPONENT,
            success = false,
            message = "⚠️ AI response format error. Please try a simpler command."
        )
    }

    /**
     * Falls back to the mocked processor when Firebase AI fails
     */
    private suspend fun fallbackToMockedProcessor(prompt: String): LayoutInstruction {
        Log.d(TAG, "Using mocked processor fallback for prompt: $prompt")
        return mockedProcessor.processPrompt(prompt)
    }
}