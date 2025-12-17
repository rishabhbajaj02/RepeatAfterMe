# RepeatAfterMe - Backend API (Spring Boot)

## Overview
RESTful API backend for generating Pimsleur-style language learning audio lessons using AI.

## Architecture
This backend follows **layered architecture** with clear separation of concerns:

### Layers
1. **Controller Layer** (`controller/`)
   - REST endpoints
   - Request/response handling
   - Input validation

2. **Service Layer** (`service/`)
   - Business logic
   - Orchestration of operations
   - Transaction management

3. **Repository Layer** (`repository/`)
   - Data access
   - Database operations

4. **Model Layer** (`model/`, `dto/`)
   - JPA entities
   - Data Transfer Objects

### Design Patterns Used
- **MVC Pattern**: Web application structure
- **Service Layer Pattern**: Business logic encapsulation
- **Repository Pattern**: Data access abstraction
- **Strategy Pattern**: Multiple TTS providers
- **Builder Pattern**: Complex object construction
- **Template Method Pattern**: Audio generation workflow
- **Facade Pattern**: Service orchestration
- **Circuit Breaker Pattern**: Resilience for external services
- **DTO Pattern**: API layer decoupling

## Tech Stack
- **Framework**: Spring Boot 3.2
- **Language**: Java 17
- **Database**: PostgreSQL
- **Cache**: Redis
- **Storage**: AWS S3 (or Firebase Storage)
- **TTS**: Google Cloud Text-to-Speech / ElevenLabs
- **LLM**: OpenAI GPT-4
- **Build Tool**: Maven

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 14+
- Redis 6+
- Docker (optional, for containerization)

## Setup

### 1. Install Dependencies
```bash
cd backend
mvn clean install
```

### 2. Configure Database
Create a PostgreSQL database:
```sql
CREATE DATABASE repeatafterme;
```

### 3. Configure Environment Variables
Create a `.env` file or set environment variables:
```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/repeatafterme
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_password

# Redis
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379

# OpenAI
OPENAI_API_KEY=your_openai_api_key

# Google Cloud (if using Google TTS)
GOOGLE_CLOUD_PROJECT_ID=your_project_id
GOOGLE_APPLICATION_CREDENTIALS=/path/to/credentials.json

# AWS S3 (if using S3)
AWS_ACCESS_KEY_ID=your_access_key
AWS_SECRET_ACCESS_KEY=your_secret_key
AWS_S3_BUCKET_NAME=repeatafterme-audio
AWS_S3_REGION=us-east-1
```

### 4. Update application.properties
Edit `src/main/resources/application.properties` with your configuration.

### 5. Run the Application
```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

## API Endpoints

### Lesson Management

#### Generate Lesson
```http
POST /api/v1/lessons/generate
Content-Type: application/json

{
  "prompt": "Common greetings and introductions",
  "language": "fr",
  "voiceStyle": "conversational"
}
```

#### Get All Lessons
```http
GET /api/v1/lessons
```

#### Get Lesson by ID
```http
GET /api/v1/lessons/{id}
```

#### Get Lessons by Language
```http
GET /api/v1/lessons/language/{language}
```

#### Delete Lesson
```http
DELETE /api/v1/lessons/{id}
```

#### Health Check
```http
GET /api/v1/lessons/health
```

## Project Structure
```
src/main/java/com/repeatafterme/
├── RepeatAfterMeApplication.java  # Main application class
├── config/                        # Configuration classes
├── controller/                    # REST controllers
│   └── LessonController.java
├── service/                       # Business logic
│   ├── LessonService.java
│   ├── WordSetGeneratorService.java
│   ├── AudioGenerationService.java
│   └── StorageService.java
├── repository/                    # Data access
│   └── LessonRepository.java
├── model/                         # JPA entities
│   ├── Lesson.java
│   └── WordPair.java
└── dto/                          # Data Transfer Objects
    ├── LessonRequest.java
    └── LessonResponse.java
```

## Database Schema

### Lessons Table
```sql
CREATE TABLE lessons (
    id BIGSERIAL PRIMARY KEY,
    prompt VARCHAR(1000) NOT NULL,
    language VARCHAR(10) NOT NULL,
    voice_style VARCHAR(50),
    audio_url VARCHAR(500),
    duration_seconds INTEGER,
    created_at TIMESTAMP NOT NULL,
    user_id BIGINT
);
```

### Word Pairs Table
```sql
CREATE TABLE word_pairs (
    id BIGSERIAL PRIMARY KEY,
    target_word VARCHAR(200) NOT NULL,
    translation VARCHAR(200) NOT NULL,
    pronunciation VARCHAR(200),
    example_sentence VARCHAR(500),
    lesson_id BIGINT NOT NULL,
    FOREIGN KEY (lesson_id) REFERENCES lessons(id) ON DELETE CASCADE
);
```

## Development

### Running with Docker
```bash
# Build image
docker build -t repeatafterme-backend .

# Run container
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/repeatafterme \
  -e OPENAI_API_KEY=your_key \
  repeatafterme-backend
```

### Running Tests
```bash
mvn test
```

### Building for Production
```bash
mvn clean package -DskipTests
java -jar target/repeat-after-me-backend-1.0.0.jar
```

## External Service Integration

### OpenAI GPT-4 (Word Set Generation)
The `WordSetGeneratorService` needs to be updated to integrate with OpenAI API:
```java
// Use OpenAI Java client to generate word sets
// See: https://github.com/TheoKanning/openai-java
```

### Google Cloud Text-to-Speech
The `AudioGenerationService` needs Google Cloud TTS integration:
```java
// Use Google Cloud TTS client
// See: https://cloud.google.com/text-to-speech/docs/libraries
```

### AWS S3 Storage
The `StorageService` needs AWS S3 SDK integration:
```java
// Use AWS SDK v2 for S3 operations
// See: https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/examples-s3.html
```

## Caching Strategy
- **Lessons**: Cached for 1 hour
- **Audio Files**: Stored in S3, URLs cached
- **Word Sets**: Common prompts cached in Redis

## Resilience
- **Circuit Breaker**: Protects against TTS service failures
- **Retry**: Automatic retry for transient failures
- **Fallback**: Returns cached data when services are down

## Performance Considerations
1. **Async Processing**: Consider making lesson generation asynchronous for long operations
2. **Database Indexing**: Add indexes on frequently queried columns
3. **Connection Pooling**: Configure HikariCP for optimal database connections
4. **Rate Limiting**: Implement rate limiting for API endpoints

## Security Considerations
1. Add authentication (JWT, OAuth2)
2. Implement authorization for user-specific lessons
3. Validate and sanitize all inputs
4. Use HTTPS in production
5. Secure API keys using environment variables or secret management

## Monitoring
Consider adding:
- Spring Boot Actuator for health checks
- Prometheus metrics
- Logging with ELK stack
- APM tools (New Relic, Datadog)

## Next Steps
1. Implement actual OpenAI integration
2. Implement actual Google Cloud TTS integration
3. Implement actual AWS S3 integration
4. Add user authentication
5. Add async processing for lesson generation
6. Add comprehensive error handling
7. Add API documentation (Swagger/OpenAPI)
8. Add integration tests

## Contributing
Follow the existing architecture and design patterns when adding new features.
