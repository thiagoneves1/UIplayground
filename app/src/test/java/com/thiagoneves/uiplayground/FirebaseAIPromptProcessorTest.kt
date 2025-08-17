package com.thiagoneves.uiplayground

import androidx.compose.ui.graphics.Color
import com.thiagoneves.uiplayground.model.ActionType
import com.thiagoneves.uiplayground.model.ComponentSize
import com.thiagoneves.uiplayground.service.FirebaseAIPromptProcessor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for FirebaseAIPromptProcessor
 * Note: These tests focus on fallback behavior since Firebase AI requires network connectivity
 */
class FirebaseAIPromptProcessorTest {

    private lateinit var processor: FirebaseAIPromptProcessor

    @Before
    fun setUp() {
        processor = FirebaseAIPromptProcessor()
    }

    @Test
    fun `processPrompt with empty string returns error`() = runBlocking {
        val result = processor.processPrompt("")
        
        assertFalse("Should fail for empty prompt", result.success)
        assertEquals("Should return appropriate error message", 
            "⚠️ Please enter a command.", result.message)
    }

    @Test
    fun `processPrompt with blank string returns error`() = runBlocking {
        val result = processor.processPrompt("   ")
        
        assertFalse("Should fail for blank prompt", result.success)
        assertEquals("Should return appropriate error message", 
            "⚠️ Please enter a command.", result.message)
    }

    @Test
    fun `processPrompt with too long string returns error`() = runBlocking {
        val longPrompt = "a".repeat(201)
        val result = processor.processPrompt(longPrompt)
        
        assertFalse("Should fail for too long prompt", result.success)
        assertEquals("Should return appropriate error message", 
            "⚠️ Command too long. Please keep it under 200 characters.", result.message)
    }

    @Test
    fun `processPrompt falls back to mocked processor for known commands`() = runBlocking {
        // Test background color change - should work via fallback
        val result = processor.processPrompt("change background to blue")
        
        assertTrue("Should succeed via fallback", result.success)
        assertEquals("Should be background change action", ActionType.CHANGE_BACKGROUND, result.action)
        assertEquals("Should contain blue color", Color.Blue, result.properties["color"])
        assertEquals("Should have success message", "Background changed to blue", result.message)
    }

    @Test
    fun `processPrompt falls back to mocked processor for profile card commands`() = runBlocking {
        val result = processor.processPrompt("make profile larger")
        
        assertTrue("Should succeed via fallback", result.success)
        assertEquals("Should be modify component action", ActionType.MODIFY_COMPONENT, result.action)
        assertEquals("Should target profile card", "profile_card", result.targetComponent)
        assertEquals("Should set size to large", ComponentSize.LARGE, result.properties["size"])
        assertEquals("Should have success message", "Profile card made larger", result.message)
    }

    @Test
    fun `processPrompt falls back to mocked processor for button commands`() = runBlocking {
        val result = processor.processPrompt("green button")
        
        assertTrue("Should succeed via fallback", result.success)
        assertEquals("Should be modify component action", ActionType.MODIFY_COMPONENT, result.action)
        assertEquals("Should target custom button", "custom_button", result.targetComponent)
        assertEquals("Should set color to green", Color.Green, result.properties["color"])
        assertEquals("Should have success message", "Button color changed to green", result.message)
    }

    @Test
    fun `processPrompt falls back to mocked processor for visibility commands`() = runBlocking {
        val result = processor.processPrompt("hide dashboard")
        
        assertTrue("Should succeed via fallback", result.success)
        assertEquals("Should be hide component action", ActionType.HIDE_COMPONENT, result.action)
        assertEquals("Should target dashboard card", "dashboard_card", result.targetComponent)
        assertEquals("Should have success message", "Dashboard hidden", result.message)
    }

    @Test
    fun `processPrompt falls back to mocked processor for reset commands`() = runBlocking {
        val result = processor.processPrompt("reset everything")
        
        assertTrue("Should succeed via fallback", result.success)
        assertEquals("Should be reset UI action", ActionType.RESET_UI, result.action)
        assertEquals("Should have success message", "UI reset to initial state", result.message)
    }

    @Test
    fun `processPrompt falls back to mocked processor for unrecognized commands`() = runBlocking {
        val result = processor.processPrompt("do something random")
        
        assertFalse("Should fail for unrecognized command", result.success)
        assertTrue("Should contain helpful suggestions", 
            result.message.contains("Try these examples"))
    }

    @Test
    fun `processPrompt handles various input formats`() = runBlocking {
        // Test with extra whitespace
        val result1 = processor.processPrompt("  change background to red  ")
        assertTrue("Should handle whitespace", result1.success)
        
        // Test with mixed case
        val result2 = processor.processPrompt("MAKE PROFILE SMALLER")
        assertTrue("Should handle mixed case", result2.success)
        
        // Test with punctuation
        val result3 = processor.processPrompt("hide dashboard!")
        assertTrue("Should handle punctuation", result3.success)
    }
}