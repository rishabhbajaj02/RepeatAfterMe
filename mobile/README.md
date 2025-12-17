# RepeatAfterMe - Mobile App (Flutter)

## Overview
Cross-platform mobile application for generating and playing Pimsleur-style language learning audio lessons.

## Architecture
This app follows **Clean Architecture** principles with three main layers:

### Layers
1. **Presentation Layer** (`lib/presentation/`)
   - UI components (pages, widgets)
   - BLoC for state management
   - User interaction handling

2. **Domain Layer** (`lib/domain/`)
   - Business entities (Lesson, WordPair)
   - Use cases (business logic)
   - Repository interfaces

3. **Data Layer** (`lib/data/`)
   - Repository implementations
   - Data sources (API, local storage)
   - Data models and mappers

### Design Patterns Used
- **BLoC Pattern**: State management
- **Repository Pattern**: Data abstraction
- **Dependency Injection**: Using `get_it` and `injectable`
- **Clean Architecture**: Separation of concerns

## Prerequisites
- Flutter SDK 3.0 or higher
- Dart 3.0 or higher
- Android Studio / Xcode for mobile development
- Backend API running (see `backend/README.md`)

## Setup

### 1. Install Dependencies
```bash
cd mobile
flutter pub get
```

### 2. Generate Code
Run code generation for dependency injection and JSON serialization:
```bash
flutter pub run build_runner build --delete-conflicting-outputs
```

### 3. Configure API Endpoint
Update the base URL in `lib/core/constants/app_constants.dart`:
```dart
static const String baseUrl = 'http://YOUR_BACKEND_URL/api/v1';
```

For local development:
- **Android Emulator**: `http://10.0.2.2:8080/api/v1`
- **iOS Simulator**: `http://localhost:8080/api/v1`
- **Physical Device**: `http://YOUR_COMPUTER_IP:8080/api/v1`

### 4. Run the App
```bash
flutter run
```

## Project Structure
```
lib/
├── core/
│   ├── constants/        # App-wide constants
│   ├── di/              # Dependency injection setup
│   ├── error/           # Error handling
│   └── utils/           # Utility functions
├── data/
│   ├── datasources/     # API and local data sources
│   ├── models/          # Data models (JSON serializable)
│   └── repositories/    # Repository implementations
├── domain/
│   ├── entities/        # Business entities
│   ├── repositories/    # Repository interfaces
│   └── usecases/        # Business logic use cases
├── presentation/
│   ├── bloc/            # BLoC state management
│   ├── pages/           # Screen/page widgets
│   └── widgets/         # Reusable UI components
└── main.dart            # App entry point
```

## Key Features
- ✅ Generate custom language lessons with AI
- ✅ Pimsleur-style audio playback
- ✅ Offline caching of lessons
- ✅ Multiple language support
- ✅ Clean, modern UI with Material 3

## Development

### Adding a New Feature
1. Create entity in `domain/entities/`
2. Define repository interface in `domain/repositories/`
3. Create use case in `domain/usecases/`
4. Implement repository in `data/repositories/`
5. Create BLoC in `presentation/bloc/`
6. Build UI in `presentation/pages/` or `presentation/widgets/`

### Running Tests
```bash
flutter test
```

### Code Generation
After modifying files with `@injectable` or JSON serialization:
```bash
flutter pub run build_runner build --delete-conflicting-outputs
```

## Dependencies
- **State Management**: `flutter_bloc`, `equatable`
- **Dependency Injection**: `get_it`, `injectable`
- **Networking**: `dio`, `retrofit`
- **Local Storage**: `hive`, `shared_preferences`
- **Audio**: `just_audio`
- **UI**: `google_fonts`, `cached_network_image`

## Troubleshooting

### Build Runner Issues
```bash
flutter clean
flutter pub get
flutter pub run build_runner clean
flutter pub run build_runner build --delete-conflicting-outputs
```

### API Connection Issues
- Ensure backend is running
- Check firewall settings
- Verify correct IP address for physical devices

## Next Steps
1. Implement data layer (API client, local storage)
2. Add audio player functionality
3. Implement user authentication
4. Add progress tracking
5. Implement spaced repetition algorithm

## Contributing
Follow the existing architecture and design patterns when adding new features.
