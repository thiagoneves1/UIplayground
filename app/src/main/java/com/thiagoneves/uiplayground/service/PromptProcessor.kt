package com.thiagoneves.uiplayground.service

import com.thiagoneves.uiplayground.model.LayoutInstruction

/**
 * Interface for processing user prompts and converting them into structured layout instructions
 */
interface PromptProcessor {
    /**
     * Processes a user prompt and returns a structured layout instruction
     * @param prompt The natural language prompt from the user
     * @return LayoutInstruction containing the action to be performed
     */
    suspend fun processPrompt(prompt: String): LayoutInstruction
}