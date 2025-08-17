package com.thiagoneves.uiplayground.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.thiagoneves.uiplayground.ui.theme.UIPlaygroundTheme

/**
 * Prompt input bar composable with text field and submit button
 * Handles user input for natural language commands and shows loading state
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromptInputBar(
    currentPrompt: String,
    isProcessing: Boolean,
    onPromptChange: (String) -> Unit,
    onSubmitPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var textFieldValue by remember { 
        mutableStateOf(TextFieldValue("")) 
    }
    
    // Update text field value when currentPrompt changes (e.g., when cleared after processing)
    LaunchedEffect(currentPrompt) {
        if (currentPrompt != textFieldValue.text) {
            textFieldValue = TextFieldValue(
                text = currentPrompt,
                selection = TextRange(currentPrompt.length)
            )
        }
    }
    
    // Animation for processing state
    val animatedAlpha by animateFloatAsState(
        targetValue = if (isProcessing) 0.6f else 1f,
        animationSpec = tween(300),
        label = "input_alpha_animation"
    )
    
    // Scale animation for submit button
    val buttonScale by animateFloatAsState(
        targetValue = if (isProcessing) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "button_scale_animation"
    )
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .alpha(animatedAlpha),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Input section title
            Text(
                text = "Enter your command",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Input row with text field and submit button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Text input field
                OutlinedTextField(
                    value = textFieldValue,
                    onValueChange = { newValue ->
                        textFieldValue = newValue
                        onPromptChange(newValue.text)
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            text = "e.g., 'Change background to blue' or 'Make the profile card larger'",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    enabled = !isProcessing,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                
                // Submit button with loading state
                AnimatedSubmitButton(
                    isProcessing = isProcessing,
                    enabled = textFieldValue.text.isNotBlank() && !isProcessing,
                    scale = buttonScale,
                    onClick = {
                        if (textFieldValue.text.isNotBlank()) {
                            onSubmitPrompt(textFieldValue.text.trim())
                            keyboardController?.hide()
                        }
                    }
                )
            }
            
            // Processing indicator
            AnimatedVisibility(
                visible = isProcessing,
                enter = slideInVertically(
                    animationSpec = tween(300),
                    initialOffsetY = { -it / 2 }
                ) + fadeIn(animationSpec = tween(300)),
                exit = slideOutVertically(
                    animationSpec = tween(300),
                    targetOffsetY = { -it / 2 }
                ) + fadeOut(animationSpec = tween(300))
            ) {
                ProcessingIndicator()
            }
        }
    }
}

/**
 * Animated submit button with loading state
 */
@Composable
private fun AnimatedSubmitButton(
    isProcessing: Boolean,
    enabled: Boolean,
    scale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        containerColor = if (enabled) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        contentColor = if (enabled) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    ) {
        AnimatedContent(
            targetState = isProcessing,
            transitionSpec = {
                scaleIn(
                    animationSpec = tween(200)
                ) + fadeIn(
                    animationSpec = tween(200)
                ) togetherWith scaleOut(
                    animationSpec = tween(200)
                ) + fadeOut(
                    animationSpec = tween(200)
                )
            },
            label = "button_content_animation"
        ) { processing ->
            if (processing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Submit prompt",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Processing indicator with animated dots
 */
@Composable
private fun ProcessingIndicator(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Animated dots
        repeat(3) { index ->
            val animatedAlpha by rememberInfiniteTransition(
                label = "processing_dots_transition"
            ).animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600),
                    repeatMode = RepeatMode.Reverse,
                    initialStartOffset = StartOffset(index * 200)
                ),
                label = "dot_alpha_animation_$index"
            )
            
            Text(
                text = "•",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary.copy(alpha = animatedAlpha),
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Text(
            text = "Processing your request...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Preview composables
@Preview(showBackground = true)
@Composable
fun PromptInputBarPreview() {
    UIPlaygroundTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Normal state
            PromptInputBar(
                currentPrompt = "",
                isProcessing = false,
                onPromptChange = {},
                onSubmitPrompt = {}
            )
            
            // With text
            PromptInputBar(
                currentPrompt = "Change background to blue",
                isProcessing = false,
                onPromptChange = {},
                onSubmitPrompt = {}
            )
            
            // Processing state
            PromptInputBar(
                currentPrompt = "Make the profile card larger",
                isProcessing = true,
                onPromptChange = {},
                onSubmitPrompt = {}
            )
        }
    }
}