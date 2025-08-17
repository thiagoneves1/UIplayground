package com.thiagoneves.uiplayground.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.thiagoneves.uiplayground.MainViewModel
import com.thiagoneves.uiplayground.model.*
import com.thiagoneves.uiplayground.ui.components.PromptInputBar
import com.thiagoneves.uiplayground.ui.components.RenderComponent
import com.thiagoneves.uiplayground.ui.theme.UIPlaygroundTheme

/**
 * Main playground screen that displays the dynamic UI canvas
 * Shows title, background, and renders components based on UIPlaygroundState
 * Includes smooth animations for component property changes
 */
@Composable
fun PlaygroundScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState
    
    PlaygroundScreenContent(
        uiState = uiState,
        onButtonClick = { buttonId ->
            viewModel.updateFeedbackMessage("Button $buttonId clicked!")
        },
        onPromptChange = { prompt ->
            viewModel.updateCurrentPrompt(prompt)
        },
        onSubmitPrompt = { prompt ->
            viewModel.processPrompt(prompt)
        },
        modifier = modifier
    )
}

/**
 * Content composable for the playground screen
 * Separated for easier testing and preview
 */
@Composable
fun PlaygroundScreenContent(
    uiState: UIPlaygroundState,
    onButtonClick: (String) -> Unit = {},
    onPromptChange: (String) -> Unit = {},
    onSubmitPrompt: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Animated background color transition
    val animatedBackgroundColor by animateColorAsState(
        targetValue = uiState.backgroundColor,
        animationSpec = tween(
            durationMillis = 500,
            easing = FastOutSlowInEasing
        ),
        label = "background_color_animation"
    )
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(animatedBackgroundColor)
    ) {
        // Main content area (scrollable)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Animated title
            AnimatedTitle(title = uiState.title)
            
            // Render components with animations
            AnimatedComponentList(
                components = uiState.components,
                onButtonClick = onButtonClick
            )
            
            // Animated feedback message
            AnimatedFeedbackMessage(
                message = uiState.feedbackMessage,
                isProcessing = uiState.isProcessing
            )
        }
        
        // Prompt input bar at the bottom
        PromptInputBar(
            currentPrompt = uiState.currentPrompt,
            isProcessing = uiState.isProcessing,
            onPromptChange = onPromptChange,
            onSubmitPrompt = onSubmitPrompt,
            modifier = Modifier.padding(16.dp)
        )
    }
}

/**
 * Animated title component with fade and slide transitions
 */
@Composable
private fun AnimatedTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    // Animation for title changes
    AnimatedContent(
        targetState = title,
        transitionSpec = {
            slideInVertically(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                initialOffsetY = { -it / 2 }
            ) + fadeIn(
                animationSpec = tween(300)
            ) togetherWith slideOutVertically(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                targetOffsetY = { it / 2 }
            ) + fadeOut(
                animationSpec = tween(300)
            )
        },
        label = "title_animation"
    ) { animatedTitle ->
        Text(
            text = animatedTitle,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = modifier
        )
    }
}

/**
 * Animated component list with enter/exit animations
 */
@Composable
private fun AnimatedComponentList(
    components: List<UIComponentState>,
    onButtonClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Group components by visibility for better animations
    val visibleComponents = components.filter { it.isVisible }
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        visibleComponents.forEach { componentState ->
            key(componentState.id) {
                AnimatedComponentItem(
                    componentState = componentState,
                    onButtonClick = onButtonClick
                )
            }
        }
    }
}

/**
 * Individual animated component item with property change animations
 */
@Composable
private fun AnimatedComponentItem(
    componentState: UIComponentState,
    onButtonClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Visibility animation
    AnimatedVisibility(
        visible = componentState.isVisible,
        enter = slideInVertically(
            animationSpec = tween(400, easing = FastOutSlowInEasing),
            initialOffsetY = { it / 3 }
        ) + fadeIn(
            animationSpec = tween(400)
        ) + scaleIn(
            animationSpec = tween(400, easing = FastOutSlowInEasing),
            initialScale = 0.8f
        ),
        exit = slideOutVertically(
            animationSpec = tween(300, easing = FastOutSlowInEasing),
            targetOffsetY = { -it / 3 }
        ) + fadeOut(
            animationSpec = tween(300)
        ) + scaleOut(
            animationSpec = tween(300, easing = FastOutSlowInEasing),
            targetScale = 0.8f
        ),
        label = "component_visibility_animation"
    ) {
        // Property change animations wrapper
        AnimatedComponentProperties(
            componentState = componentState,
            onButtonClick = onButtonClick,
            modifier = modifier
        )
    }
}

/**
 * Wrapper for component property animations
 */
@Composable
private fun AnimatedComponentProperties(
    componentState: UIComponentState,
    onButtonClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Create animated values for common properties that might change
    val animatedAlpha by animateFloatAsState(
        targetValue = if (componentState.isVisible) 1f else 0f,
        animationSpec = tween(300),
        label = "component_alpha_animation"
    )
    
    // Scale animation for size changes
    val currentSize = componentState.properties["size"] as? ComponentSize ?: ComponentSize.MEDIUM
    val animatedScale by animateFloatAsState(
        targetValue = when (currentSize) {
            ComponentSize.SMALL -> 0.8f
            ComponentSize.MEDIUM -> 1f
            ComponentSize.LARGE -> 1.2f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "component_scale_animation"
    )
    
    Box(
        modifier = modifier
            .alpha(animatedScale) // Use scale as alpha for smooth transitions
            .graphicsLayer {
                scaleX = animatedScale
                scaleY = animatedScale
                alpha = animatedAlpha
            }
    ) {
        RenderComponent(
            componentState = componentState,
            onButtonClick = onButtonClick
        )
    }
}

/**
 * Animated feedback message with slide and fade effects
 * Supports different message types (success, warning, error) with appropriate styling
 */
@Composable
private fun AnimatedFeedbackMessage(
    message: String,
    isProcessing: Boolean,
    modifier: Modifier = Modifier
) {
    // Determine message type based on emoji prefix
    val messageType = when {
        message.startsWith("✅") -> MessageType.SUCCESS
        message.startsWith("⚠️") -> MessageType.WARNING
        message.startsWith("❌") -> MessageType.ERROR
        else -> MessageType.INFO
    }
    
    // Show processing indicator or feedback message
    AnimatedVisibility(
        visible = message.isNotEmpty() || isProcessing,
        enter = slideInVertically(
            animationSpec = tween(300, easing = FastOutSlowInEasing),
            initialOffsetY = { it }
        ) + fadeIn(
            animationSpec = tween(300)
        ),
        exit = slideOutVertically(
            animationSpec = tween(300, easing = FastOutSlowInEasing),
            targetOffsetY = { it }
        ) + fadeOut(
            animationSpec = tween(300)
        ),
        label = "feedback_animation"
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    isProcessing -> MaterialTheme.colorScheme.surfaceVariant
                    messageType == MessageType.SUCCESS -> MaterialTheme.colorScheme.primaryContainer
                    messageType == MessageType.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
                    messageType == MessageType.ERROR -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.secondaryContainer
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Processing your command...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when (messageType) {
                            MessageType.SUCCESS -> MaterialTheme.colorScheme.onPrimaryContainer
                            MessageType.WARNING -> MaterialTheme.colorScheme.onTertiaryContainer
                            MessageType.ERROR -> MaterialTheme.colorScheme.onErrorContainer
                            MessageType.INFO -> MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Enum to represent different types of feedback messages
 */
private enum class MessageType {
    SUCCESS, WARNING, ERROR, INFO
}

// Preview composables for development
@Preview(showBackground = true)
@Composable
fun PlaygroundScreenPreview() {
    UIPlaygroundTheme {
        val sampleState = UIPlaygroundState(
            title = "UI Playground Preview",
            backgroundColor = Color(0xFFF5F5F5),
            components = listOf(
                UIComponentState(
                    id = "profile_1",
                    type = ComponentType.PROFILE_CARD,
                    properties = mapOf(
                        "name" to "Jane Doe",
                        "title" to "UI Designer",
                        "avatarColor" to Color.Blue,
                        "size" to ComponentSize.MEDIUM
                    )
                ),
                UIComponentState(
                    id = "button_1",
                    type = ComponentType.BUTTON,
                    properties = mapOf(
                        "text" to "Preview Button",
                        "color" to Color.Green,
                        "size" to ComponentSize.LARGE
                    )
                )
            ),
            feedbackMessage = "Preview feedback message",
            currentPrompt = "Change background to blue"
        )
        
        PlaygroundScreenContent(uiState = sampleState)
    }
}

@Preview(showBackground = true)
@Composable
fun PlaygroundScreenProcessingPreview() {
    UIPlaygroundTheme {
        val processingState = UIPlaygroundState(
            title = "Processing...",
            backgroundColor = Color.White,
            components = emptyList(),
            isProcessing = true,
            feedbackMessage = "",
            currentPrompt = "Make the profile card larger"
        )
        
        PlaygroundScreenContent(uiState = processingState)
    }
}