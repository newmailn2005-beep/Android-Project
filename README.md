# Branch Messaging Android App

A modern Android messaging application built with Jetpack Compose, demonstrating clean architecture principles and modern Android development practices.

## Demo Videos

### App Functionality Demo

[![Watch App Demo](https://img.shields.io/badge/▶-Watch%20App%20Demo-blue?style=for-the-badge&logo=video)](https://github.com/Optimus-NP/Branch-Take-Home-Project/raw/refs/heads/main/share/demoRecordingBranchMessaging.mov)

> The demo video shows the complete workflow: login authentication, viewing message threads, opening conversations, sending agent responses, and message persistence across sessions.

### Architecture & Design Demo

[![Watch Architecture Demo](https://img.shields.io/badge/▶-Watch%20Architecture%20Demo-green?style=for-the-badge&logo=video)](https://github.com/Optimus-NP/Branch-Take-Home-Project/raw/refs/heads/main/share/branchMessagingArchitectureDemo.mov)

> The architecture demo provides a code walkthrough explaining the clean architecture implementation, MVVM pattern, Room caching strategy, and key technical decisions.

## Features

- **Login Screen**: Email-based authentication with reversed email password
- **Conversations List**: View all message threads with pull-to-refresh functionality
- **Chat Interface**: Full conversation view with message history and reply functionality
- **Session Persistence**: Automatic login state management
- **Modern UI**: Material 3 design with dark/light theme support

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose + Material 3
- **Architecture**: Clean Architecture with MVVM pattern
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp + Moshi
- **Local Storage**: DataStore for preferences
- **Async Programming**: Coroutines + Flow
- **Testing**: JUnit, MockK, Turbine

## Architecture

The app follows Clean Architecture principles with three main layers:

### Overall Architecture Diagram

```mermaid
graph TB
    subgraph "UI Layer (Jetpack Compose)"
        A[LoginScreen] --> B[ThreadsScreen]
        B --> C[ConversationScreen]
        
        A1[LoginViewModel] --> A
        B1[ThreadsViewModel] --> B
        C1[ConversationViewModel] --> C
    end
    
    subgraph "Domain Layer"
        D[AuthRepository Interface]
        E[MessagesRepository Interface]
        F[GetThreadsUseCase]
        G[SendMessageUseCase]
        
        H[Domain Models]
        H1[Message]
        H2[ThreadSummary]
        H3[AppError]
        H4[MessageSource]
    end
    
    subgraph "Data Layer"
        I[AuthRepositoryImpl]
        J[MessagesRepositoryImpl]
        
        K[Network - Retrofit]
        K1[MessagingApi]
        K2[AuthInterceptor]
        
        L[Local - Room DB]
        L1[MessageDao]
        L2[ThreadDao]
        L3[AuthTokenStore]
        
        M[Mappers]
        M1[MessageMapper]
        M2[EntityMapper]
    end
    
    subgraph "External"
        N[Branch API Server]
        O[DataStore]
    end
    
    A1 --> D
    B1 --> E
    B1 --> F
    C1 --> E
    C1 --> G
    
    D --> I
    E --> J
    F --> E
    G --> E
    
    I --> K1
    I --> L1
    I --> L2
    I --> L3
    
    J --> K1
    J --> L1
    J --> L2
    J --> M1
    J --> M2
    
    K1 --> N
    K2 --> N
    L3 --> O
```

### Data Layer
- **Network**: API interfaces and DTOs
- **Local**: Room Database for message caching + DataStore for auth token persistence
- **Repository**: Implementation of domain contracts with smart cache merge

### Domain Layer
- **Models**: Core business entities (Message, ThreadSummary, MessageSource)
- **Repository Interfaces**: Contracts for data operations
- **Use Cases**: Business logic encapsulation (GetThreads, SendMessage)

### UI Layer
- **Screens**: Composable UI components
- **ViewModels**: State management and UI logic
- **Navigation**: Navigation graph and routing

### Smart Message Merge Strategy

```mermaid
flowchart TD
    Start([User Opens Conversation]) --> LoadCache[Load Messages from Room Cache]
    
    LoadCache --> DisplayCache[Display Cached Messages Instantly]
    
    DisplayCache --> FetchServer[Fetch Messages from Server in Background]
    
    FetchServer --> GetCached[Get All Cached Messages]
    GetCached --> GetServer[Get All Server Messages]
    
    GetServer --> Compare{Compare Message IDs}
    
    Compare -->|In Server Response| MarkServer[Mark as SOURCE: SERVER]
    Compare -->|Not in Server Response| MarkCache[Mark as SOURCE: CACHE_ONLY]
    
    MarkServer --> Merge[Merge Both Lists]
    MarkCache --> Merge
    
    Merge --> Sort[Sort by Timestamp]
    
    Sort --> UpdateCache[Update Room Cache with Merged Messages]
    
    UpdateCache --> UpdateUI[Update UI with Complete Message List]
    
    UpdateUI --> Display[Display All Messages]
    
    Display --> End([User Sees Complete Conversation History])
```

### Message Send Flow

```mermaid
sequenceDiagram
    participant U as User
    participant UI as ConversationScreen
    participant VM as ConversationViewModel
    participant UC as SendMessageUseCase
    participant Repo as MessagesRepository
    participant API as Branch API
    participant DB as Room Database
    
    U->>UI: Types message & clicks Send
    UI->>VM: onSendClick()
    
    VM->>VM: Update state (isSending = true)
    VM->>UC: execute(threadId, body)
    
    UC->>Repo: sendMessage(threadId, body)
    Repo->>API: POST /api/messages
    
    API-->>Repo: 200 OK + Message JSON
    Repo->>Repo: Parse JSON to Message
    Repo->>DB: insertMessage(message)
    
    Repo-->>UC: Success(message)
    UC-->>VM: Success(message)
    
    VM->>VM: Add message to UI state
    VM->>UI: Update messages list
    UI-->>U: Message appears immediately
    
    VM->>UC: pollForResponses()
    
    loop Poll 3 times
        UC->>Repo: getAllMessages(forceRefresh=true)
        Repo->>API: GET /api/messages
        API-->>Repo: All messages
        Repo->>Repo: Merge with cache
        Repo-->>UC: Merged messages
        
        alt New messages found
            UC-->>VM: Updated message list
            VM->>UI: Show new messages
            UI-->>U: Customer response appears
        end
    end
```

## Project Structure

```
app/src/main/java/com/branch/messaging/
├── data/
│   ├── local/          # DataStore implementation
│   ├── network/        # API interfaces and DTOs
│   ├── repository/     # Repository implementations
│   └── mapper/         # Data mapping utilities
├── domain/
│   ├── model/          # Domain entities
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Business logic use cases
├── ui/
│   ├── screen/         # UI screens (login, threads, conversation)
│   ├── navigation/     # Navigation setup
│   └── theme/          # UI theming and styling
└── di/                 # Dependency injection modules
```

## Setup Instructions

### Option 1: Build Locally (Recommended)

1. **Download the project files**
   - Download all project files from the remote repository
   - Extract to your local machine

2. **Open in Android Studio**
   - Open Android Studio on your MacBook
   - Select "Open an existing project"
   - Navigate to the project directory

3. **Build and run**
   - Android Studio will automatically sync and build
   - Connect your emulator or device
   - Click "Run" to install and launch the app

### Option 2: Command Line Build

1. **Set up Android SDK**
   - Ensure Android SDK is installed (via Android Studio)
   - Set ANDROID_HOME environment variable:
   ```bash
   export ANDROID_HOME=$HOME/Library/Android/sdk
   export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools
   ```

2. **Build the APK**
   ```bash
   ./gradlew assembleDebug
   ```

3. **Install on emulator**
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

### Option 3: Download Pre-built APK

If building locally isn't possible, the APK can be built on the remote server and downloaded:
- APK location: `app/build/outputs/apk/debug/app-debug.apk`
- Download and install via: `adb install app-debug.apk`

## API Configuration

The app connects to the Branch messaging API at:
- **Base URL**: `https://android-messaging.branch.co/`
- **Endpoints**:
  - `POST /api/login` - User authentication
  - `GET /api/messages` - Fetch all messages
  - `POST /api/messages` - Send new message
  - `POST /api/reset` - Reset API state (for testing)

## Authentication

- **Username**: Any valid email address
- **Password**: The email address reversed (e.g., email: `test@example.com`, password: `moc.elpmaxe@tset`)
- **Session**: Auth token is automatically stored and persists across app restarts

## Key Design Decisions

### Architecture Choices
- **Clean Architecture**: Ensures separation of concerns and testability
- **MVVM Pattern**: Provides clear separation between UI and business logic
- **Repository Pattern**: Abstracts data sources and provides single source of truth
- **Use Cases**: Encapsulate business logic for reusability and testing

### Technology Choices
- **Jetpack Compose**: Modern declarative UI framework for better performance and developer experience
- **Hilt**: Google's recommended DI solution for Android
- **Retrofit + Moshi**: Robust networking stack with JSON serialization
- **DataStore**: Modern replacement for SharedPreferences
- **Flow**: Reactive programming for UI state management

### UI/UX Decisions
- **Material 3**: Latest design system for consistent and modern UI
- **Pull-to-refresh**: Standard pattern for content updates
- **Chat bubbles**: Familiar messaging interface with sender differentiation
- **Accessibility**: Proper content descriptions and semantic markup

## Trade-offs and Limitations

### Current Limitations
1. **No Offline Caching**: Messages are fetched from network on each load
2. **No Real-time Updates**: No WebSocket or push notification support
3. **Basic Error Handling**: Limited retry mechanisms and error recovery
4. **No Pagination**: All messages loaded at once (could impact performance with large datasets)
5. **No Message Status**: No delivery/read receipts
6. **No Media Support**: Text messages only

### Potential Improvements
1. **Room Database**: Add local caching for offline support
2. **WebSocket Integration**: Real-time message updates
3. **Push Notifications**: Background message notifications
4. **Message Pagination**: Load messages in chunks for better performance
5. **Media Messages**: Support for images, files, etc.
6. **Message Search**: Search functionality across conversations
7. **User Profiles**: Enhanced user information and avatars

## Testing

### Unit Tests
Run unit tests with:
```bash
./gradlew test
```

### UI Tests
Run instrumented tests with:
```bash
./gradlew connectedAndroidTest
```

### Test Coverage
- Repository layer: Network error handling, data mapping
- ViewModel layer: State management, user interactions
- Use Cases: Business logic validation

## API Testing

Use the reset endpoint to clear API state during testing:
```bash
curl -X POST https://android-messaging.branch.co/api/reset
```

## Development Notes

- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 34 (Android 14)
- **Compile SDK**: API 34

## License

This project is created as a take-home assignment for Branch.
