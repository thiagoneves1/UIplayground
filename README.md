# Mobile UI Playground

A dynamic Android application that allows users to modify UI components using natural language commands. Built with Jetpack Compose and MVVM architecture, the app provides an interactive canvas where users can experiment with different UI layouts and styles through text prompts, with changes applied in real-time.

## 🚀 Features

- **Dynamic UI Components**: Profile cards, buttons, and dashboard cards that respond to user commands
- **Natural Language Processing**: Convert user prompts into structured layout instructions
- **Real-time Updates**: Smooth animations and immediate UI changes
- **Dual Prompt Processing**: Both mocked responses and optional LLM-powered interpretation
- **Responsive Design**: Material Design 3 with smooth animations and transitions
- **Reset Functionality**: Easily revert to initial state

## 🏗️ Architecture

The app follows MVVM (Model-View-ViewModel) architecture with clean separation of concerns:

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

### Key Components

- **MainActivity**: Entry point hosting the main Compose UI
- **MainViewModel**: Manages UI state and coordinates prompt processing
- **PlaygroundScreen**: Main composable containing the dynamic UI canvas
- **PromptInputBar**: Input component for user commands
- **ComponentRenderer**: Renders UI components based on state
- **PromptProcessor**: Handles prompt interpretation (mocked + LLM)

## 🛠️ Prerequisites

- **Android Studio**: Arctic Fox (2020.3.1) or later
- **JDK**: Version 11 or higher
- **Android SDK**: API level 24 (Android 7.0) or higher
- **Kotlin**: Version 2.0.21 or higher
- **Firebase Project**: For LLM integration (optional)

## 📱 Supported Devices

- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 36 (Android 14)
- **Device Types**: Phones and tablets

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd UIplayground
```

### 2. Open in Android Studio

1. Launch Android Studio
2. Select "Open an existing Android Studio project"
3. Navigate to the `UIplayground` folder and select it
4. Wait for the project to sync and Gradle to download dependencies

### 3. Configure Firebase (Optional)

If you want to use the LLM-powered prompt processing:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or select an existing one
3. Enable Firebase AI (Gemini)
4. Download `google-services.json` and place it in the `app/` directory
5. The app will automatically use Firebase AI when available

### 4. Build and Run

1. Connect an Android device or start an emulator
2. Click the "Run" button (▶️) in Android Studio
3. Select your target device
4. Wait for the app to build and install

## 🧪 Testing

### Running Tests

#### Unit Tests
```bash
# Run all unit tests
./gradlew test

# Run specific test class
./gradlew test --tests ComponentPropertiesTest

# Run tests with coverage
./gradlew testDebugUnitTestCoverage
```

#### Instrumented Tests
```bash
# Run on connected device/emulator
./gradlew connectedAndroidTest
```

#### All Tests
```bash
# Run both unit and instrumented tests
./gradlew check
```

### Test Structure

- **Unit Tests**: Located in `app/src/test/`
  - `ComponentPropertiesTest.kt`: Tests component property conversions
  - `FirebaseAIPromptProcessorTest.kt`: Tests AI prompt processing
  - `ExampleUnitTest.kt`: Basic unit test template

- **Instrumented Tests**: Located in `app/src/androidTest/`
  - `ExampleInstrumentedTest.kt`: Basic instrumentation test template

### Testing Focus Areas

1. **PromptProcessor Logic**: Test mocked response mapping and LLM integration
2. **State Management**: Verify UIPlaygroundState updates and transitions
3. **Layout Instructions**: Test instruction parsing and application
4. **Component Properties**: Validate property updates and constraints

## 🎯 Usage Examples

### Supported Commands

The app supports various natural language commands:

#### Background Changes
- "Change background to blue"
- "Change background to red"
- "Change background to green"

#### Component Modifications
- "Make the profile card larger"
- "Make the profile card smaller"
- "Make the profile card medium"

#### Component Visibility
- "Hide the dashboard"
- "Show the dashboard"
- "Hide the button"
- "Show the button"

#### Button Customization
- "Green button"
- "Red button"
- "Blue button"

#### Reset Functionality
- "Reset everything"
- "Reset"

### Example Workflow

1. **Launch the app** - You'll see the initial UI with a profile card, button, and dashboard
2. **Enter a command** - Type "Change background to blue" in the input bar
3. **Submit** - Tap the send button or press Enter
4. **See changes** - The background smoothly transitions to blue
5. **Try more commands** - Experiment with different modifications
6. **Reset** - Use "Reset everything" to return to the initial state

## 🔧 Configuration

### Build Configuration

The app uses Gradle with Kotlin DSL. Key configuration files:

- **`app/build.gradle.kts`**: App-level build configuration
- **`gradle/libs.versions.toml`**: Dependency version management
- **`gradle.properties`**: Gradle and project properties

### Dependencies

Key dependencies include:

- **Jetpack Compose**: Modern UI toolkit
- **Material Design 3**: Design system components
- **Firebase AI**: LLM integration (optional)
- **Lifecycle Components**: ViewModel and state management
- **Coroutines**: Asynchronous programming

## 🏃‍♂️ Development

### Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/thiagoneves/uiplayground/
│   │   │   ├── MainActivity.kt              # App entry point
│   │   │   ├── MainViewModel.kt             # State management
│   │   │   ├── model/                       # Data models
│   │   │   ├── service/                     # Prompt processing
│   │   │   └── ui/                         # Compose UI components
│   │   └── res/                            # Resources
│   ├── test/                               # Unit tests
│   └── androidTest/                        # Instrumented tests
├── build.gradle.kts                        # App build config
└── google-services.json                     # Firebase config (optional)
```

### Key Classes

- **`UIPlaygroundState`**: Main application state
- **`UIComponentState`**: Individual component state
- **`LayoutInstruction`**: Structured prompt results
- **`PromptProcessor`**: Interface for prompt handling
- **`FirebaseAIPromptProcessor`**: LLM-powered implementation
- **`MockedPromptProcessor`**: Fallback implementation

### Adding New Components

1. **Define Component Type**: Add to `ComponentType` enum
2. **Create Properties Class**: Extend component properties
3. **Implement Rendering**: Add to `ComponentRenderer`
4. **Update State Management**: Handle in `MainViewModel`
5. **Add Prompt Support**: Include in prompt processors

## 🐛 Troubleshooting

### Common Issues

#### Build Errors
- **Gradle sync failed**: Try "File → Invalidate Caches and Restart"
- **Missing dependencies**: Ensure internet connection and try "Sync Project with Gradle Files"
- **Version conflicts**: Check `gradle/libs.versions.toml` for compatibility

#### Runtime Issues
- **App crashes on startup**: Check logcat for error details
- **Firebase AI not working**: Verify `google-services.json` is properly configured
- **UI not updating**: Ensure state changes are triggering recomposition

#### Testing Issues
- **Tests failing**: Check that all dependencies are properly configured
- **Emulator issues**: Try cold booting the emulator
- **Device connection**: Ensure USB debugging is enabled

### Debug Mode

Enable debug logging by checking logcat with tag filters:
- `MainViewModel`: State management logs
- `FirebaseAIPromptProcessor`: AI processing logs
- `MockedPromptProcessor`: Mocked response logs

## 📚 API Reference

### Prompt Processing

The app supports two prompt processing modes:

1. **Mocked Mode** (Default): Predefined responses for common commands
2. **LLM Mode** (Optional): Dynamic interpretation using Firebase AI

### State Management

- **`UIPlaygroundState`**: Central state container
- **`updateComponentProperties()`**: Modify component properties
- **`updateBackgroundColor()`**: Change background color
- **`resetToInitialState()`**: Restore initial configuration

### Component System

- **`ComponentType`**: Available component types
- **`ComponentSize`**: Size options (SMALL, MEDIUM, LARGE)
- **`ActionType`**: Supported actions (MODIFY, SHOW, HIDE, RESET)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## 📄 License

This project is part of an LLM Coding Challenge and is provided for educational purposes.

## 🙏 Acknowledgments

- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose)
- UI components from [Material Design 3](https://m3.material.io/)
- AI integration powered by [Firebase AI](https://firebase.google.com/docs/ai)
- Icons from [Material Icons](https://fonts.google.com/icons)

---

**Note**: This app demonstrates modern Android development practices including Jetpack Compose, MVVM architecture, and AI integration. It's designed to showcase how LLMs can be used as development partners for building interactive applications.
