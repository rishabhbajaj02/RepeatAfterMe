# RepeatAfterMe - Pimsleur-Style Language Learning App

## Overview
A mobile application that generates custom language learning audio in Pimsleur style. Users enter prompts to generate word sets in French (expandable to other languages), and the app creates conversational audio lessons.

## Architecture

### Frontend (Flutter)
- Cross-platform mobile app (iOS & Android)
- Clean Architecture with BLoC pattern
- Offline-first with local caching

### Backend (Java Spring Boot)
- RESTful API
- Integration with TTS services
- Word set generation using LLM
- Audio file management

## Tech Stack

### Mobile App
- **Framework**: Flutter 3.x
- **State Management**: flutter_bloc
- **HTTP Client**: dio
- **Local Storage**: hive / sqflite
- **Audio Player**: just_audio

### Backend
- **Framework**: Spring Boot 3.x
- **Language**: Java 17+
- **Database**: PostgreSQL
- **Cache**: Redis
- **Storage**: AWS S3 / Firebase Storage
- **TTS**: Google Cloud TTS / ElevenLabs
- **LLM**: OpenAI GPT-4

## Features

### MVP (Phase 1)
- [ ] User authentication
- [ ] Prompt-based word set generation
- [ ] French language support
- [ ] Pimsleur-style audio generation
- [ ] Audio playback with controls
- [ ] Progress tracking

### Future Enhancements
- [ ] Multiple language support
- [ ] Custom voice selection
- [ ] Spaced repetition algorithm
- [ ] Offline mode
- [ ] Social features (sharing progress)

## Project Structure

```
RepeatAfterMe/
├── mobile/                 # Flutter app
│   ├── lib/
│   │   ├── core/          # Core utilities, constants
│   │   ├── data/          # Data layer (repositories, models)
│   │   ├── domain/        # Business logic (entities, use cases)
│   │   ├── presentation/  # UI layer (screens, widgets, BLoC)
│   │   └── main.dart
│   └── pubspec.yaml
│
├── backend/               # Spring Boot API
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/repeatafterme/
│   │   │   │       ├── config/
│   │   │   │       ├── controller/
│   │   │   │       ├── service/
│   │   │   │       ├── repository/
│   │   │   │       ├── model/
│   │   │   │       └── dto/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
│
└── docs/                  # Documentation
    ├── api/              # API documentation
    └── architecture/     # Architecture diagrams
```

## Getting Started

### Prerequisites
- Flutter SDK 3.x
- Java 17+
- PostgreSQL 14+
- Redis
- Docker (optional)

### Setup Instructions
See individual README files in `mobile/` and `backend/` directories.

## Design Patterns Used

See [DESIGN_PATTERNS.md](./DESIGN_PATTERNS.md) for detailed implementation.

## License
MIT