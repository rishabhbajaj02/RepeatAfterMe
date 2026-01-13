# Quick Start Guide

## Overview
This guide will help you get RepeatAfterMe up and running quickly.

## Prerequisites
- **Flutter SDK** 3.0+ ([Install Flutter](https://flutter.dev/docs/get-started/install))
- **Java 17+** ([Install Java](https://adoptium.net/))
- **Maven** 3.6+ ([Install Maven](https://maven.apache.org/install.html))
- **Docker** (optional, recommended) ([Install Docker](https://docs.docker.com/get-docker/))

## Quick Start (5 minutes)

### Option 1: Using Docker (Recommended)

#### 1. Start Database and Redis
```bash
docker-compose up -d postgres redis
```

#### 2. Start Backend
```bash
cd backend
mvn spring-boot:run
```

#### 3. Start Mobile App
```bash
cd mobile
flutter pub get
flutter run
```

### Option 2: Manual Setup

#### 1. Install PostgreSQL and Redis
- Install PostgreSQL 14+ and create database `repeatafterme`
- Install Redis 6+

#### 2. Configure Backend
```bash
cd backend

# Edit src/main/resources/application.properties
# Update database credentials and API keys

mvn clean install
mvn spring-boot:run
```

#### 3. Configure Mobile App
```bash
cd mobile

# Edit lib/core/constants/app_constants.dart
# Update baseUrl to your backend URL

flutter pub get
flutter pub run build_runner build --delete-conflicting-outputs
flutter run
```

## Testing the App

### 1. Generate Your First Lesson
1. Open the mobile app
2. Enter a prompt: "Common French greetings"
3. Select language: French
4. Select voice style: Conversational
5. Click "Generate Lesson"

### 2. View Generated Lessons
- Lessons will appear in the list below
- Click on a lesson to view details (player coming soon)

### 3. Test API Directly
```bash
# Health check
curl http://localhost:8080/api/v1/lessons/health

# Generate lesson
curl -X POST http://localhost:8080/api/v1/lessons/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Common greetings",
    "language": "fr",
    "voiceStyle": "conversational"
  }'

# Get all lessons
curl http://localhost:8080/api/v1/lessons
```

## Next Steps

### 1. Configure External Services

#### OpenAI (for word generation)
1. Get API key from [OpenAI](https://platform.openai.com/)
2. Set environment variable: `export OPENAI_API_KEY=your_key`
3. Update `WordSetGeneratorService.java` with actual OpenAI integration

#### Google Cloud TTS (for audio generation)
1. Create project at [Google Cloud Console](https://console.cloud.google.com/)
2. Enable Text-to-Speech API
3. Download credentials JSON
4. Set environment variable: `export GOOGLE_APPLICATION_CREDENTIALS=/path/to/credentials.json`
5. Update `AudioGenerationService.java` with actual TTS integration

#### AWS S3 (for audio storage)
1. Create S3 bucket at [AWS Console](https://console.aws.amazon.com/)
2. Get access keys
3. Set environment variables:
   ```bash
   export AWS_ACCESS_KEY_ID=your_access_key
   export AWS_SECRET_ACCESS_KEY=your_secret_key
   ```
4. Update `StorageService.java` with actual S3 integration

### 2. Implement Missing Features
- [ ] Complete data layer in mobile app (API client, local storage)
- [ ] Add audio player functionality
- [ ] Implement user authentication
- [ ] Add progress tracking
- [ ] Implement spaced repetition algorithm

### 3. Production Deployment
- [ ] Set up CI/CD pipeline
- [ ] Configure production database
- [ ] Set up monitoring and logging
- [ ] Implement rate limiting
- [ ] Add comprehensive error handling

## Troubleshooting

### Backend won't start
- Check PostgreSQL is running: `docker ps` or `pg_isready`
- Check Redis is running: `redis-cli ping`
- Verify Java version: `java -version` (should be 17+)

### Mobile app can't connect to backend
- Check backend is running: `curl http://localhost:8080/api/v1/lessons/health`
- For Android emulator, use `http://10.0.2.2:8080/api/v1`
- For iOS simulator, use `http://localhost:8080/api/v1`
- For physical device, use your computer's IP address

### Build runner errors
```bash
cd mobile
flutter clean
flutter pub get
flutter pub run build_runner clean
flutter pub run build_runner build --delete-conflicting-outputs
```

## Project Structure
```
RepeatAfterMe/
├── mobile/              # Flutter mobile app
├── backend/             # Spring Boot API
├── docs/               # Documentation
├── docker-compose.yml  # Docker setup
└── README.md          # Main README
```

## Resources
- [Main README](./README.md)
- [Mobile README](./mobile/README.md)
- [Backend README](./backend/README.md)
- [Design Patterns](./DESIGN_PATTERNS.md)

## Support
For issues or questions, please check the documentation or create an issue in the repository.

## License
MIT License - see LICENSE file for details
