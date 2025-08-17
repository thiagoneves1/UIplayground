# Design Document

## Overview

The Mobile UI Playground is built as an Android application using Jetpack Compose with MVVM architecture. The app provides a dynamic canvas where users can modify UI components through natural language commands. The system leverages the existing Firebase AI (Gemini) integration for LLM-powered prompt interpretation while also supporting mocked responses for predefined commands.

## Architecture

### High-Level Architecture

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   UI Layer      │    │  ViewModel       │    │  Data Layer     │
│  (Compose)      │◄──►│  (State Mgmt)    │◄──►│  (Repositories) │
└─────────────────┘    └──────────────────┘    └─────────────────┘
                              │
                              ▼
                       ┌──────────────────┐
                       │  Prompt Service  │
                       │  (AI Integration)│
                       └──────────────────┘
```

### Component Structure

- **MainActivity**: Entry point, hosts the main Compose UI
- **MainViewModel**: Manages UI state and coordinates prompt processing
- **PlaygroundScreen**: Main composable containing the dynamic UI canvas
- **PromptInputBar**: Input component for user commands
- **DynamicUIComponents**: Modifiable UI elements (cards, buttons, text, etc.)
- **PromptProcessor**: Handles prompt interpretation (mocked + LLM)
- **UIStateManager**: Manages component states and layout instructions

## Components and Interfaces

### UI State Management

```kotlin
data class UIPlaygroundState(
    val title: String = "UI Playground",
    val backgroundColor: Color = Color.White,
    val components: List<UIComponentState> = emptyList(),
    val isProcessing: Boolean = false,
    val currentPrompt: String = "",
    val feedbackMessage: String = ""
)

data class UIComponentState(
    val id: String,
    val type: ComponentType,
    val properties: Map<String, Any>,
    val isVisible: Boolean = true
)

enum class ComponentType {
    PROFILE_CARD, BUTTON, TEXT_FIELD, DASHBOARD_CARD, FORM_SECTION
}
```

### Prompt Processing Interface

```kotlin
interface PromptProcessor {
    suspend fun processPrompt(prompt: String): LayoutInstruction
}

data class LayoutInstruction(
    val action: ActionType,
    val targetComponent: String? = null,
    val properties: Map<String, Any> = emptyMap(),
    val success: Boolean = true,
    val message: String = ""
)

enum class ActionType {
    MODIFY_COMPONENT, CHANGE_BACKGROUND, RESET_UI, SHOW_COMPONENT, HIDE_COMPONENT
}
```

### Predefined Prompt Examples

The system supports these mocked prompts:
1. "Change background to blue" → Modifies background color
2. "Make the profile card larger" → Increases profile card size
3. "Hide the dashboard" → Hides dashboard components
4. "Show green buttons" → Changes button colors to green
5. "Reset everything" → Reverts to initial state

## Data Models

### Component Properties

```kotlin
// Profile Card Properties
data class ProfileCardProperties(
    val name: String = "John Doe",
    val title: String = "Software Developer",
    val avatarColor: Color = Color.Gray,
    val cardColor: Color = Color.White,
    val size: ComponentSize = ComponentSize.MEDIUM
)

// Button Properties
data class ButtonProperties(
    val text: String = "Click Me",
    val color: Color = Color.Blue,
    val size: ComponentSize = ComponentSize.MEDIUM,
    val enabled: Boolean = true
)

// Dashboard Card Properties
data class DashboardCardProperties(
    val title: String = "Dashboard",
    val value: String = "42",
    val icon: String = "chart",
    val color: Color = Color.Green
)

enum class ComponentSize { SMALL, MEDIUM, LARGE }
```

## Error Handling

### Prompt Processing Errors

1. **Unrecognized Prompts**: Return feedback message suggesting supported commands
2. **Invalid Component References**: Gracefully ignore and provide user feedback
3. **LLM Service Errors**: Fallback to mocked responses with error logging
4. **State Corruption**: Implement state validation and recovery mechanisms

### UI Error States

- Loading states during prompt processing
- Error messages for failed operations
- Graceful degradation when components fail to render
- Network error handling for LLM integration

## Testing Strategy

### Unit Testing Focus Areas

1. **PromptProcessor Logic**: Test mocked response mapping and LLM integration
2. **State Management**: Verify UIPlaygroundState updates and transitions
3. **Layout Instructions**: Test instruction parsing and application
4. **Component Properties**: Validate property updates and constraints

### Integration Testing

1. **End-to-End Prompt Flow**: User input → Processing → UI update
2. **State Persistence**: Verify state consistency across configuration changes
3. **Component Interactions**: Test component visibility and property changes
4. **Reset Functionality**: Ensure complete state restoration

### UI Testing

1. **Component Rendering**: Verify all components display correctly
2. **Input Validation**: Test prompt input and submission
3. **Visual Changes**: Confirm UI updates are visible and smooth
4. **Accessibility**: Ensure components are accessible with proper semantics

## Implementation Approach

### Phase 1: Core Infrastructure
- Set up UI state management in MainViewModel
- Create basic component structure with Compose
- Implement mocked prompt processor

### Phase 2: Dynamic UI Components
- Build modifiable UI components (profile card, buttons, dashboard)
- Implement property-based rendering system
- Add smooth animations for state changes

### Phase 3: Prompt Processing
- Create prompt input interface
- Implement mocked response system
- Add user feedback and error handling

### Phase 4: LLM Integration (Optional)
- Integrate with existing Firebase AI setup
- Create structured prompt templates
- Add fallback mechanisms

### Phase 5: Polish and Optimization
- Add animations and transitions
- Implement reset functionality
- Optimize performance and user experience