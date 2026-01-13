# RepeatAfterMe API Documentation

## Base URL
```
http://localhost:8080/api/v1
```

## Authentication
Currently no authentication required (to be implemented in Phase 2).

---

## Endpoints

### 1. Generate Lesson

Generate a new Pimsleur-style language learning lesson.

**Endpoint:** `POST /lessons/generate`

**Request Body:**
```json
{
  "prompt": "Common greetings and introductions",
  "language": "fr",
  "voiceStyle": "conversational"
}
```

**Request Fields:**
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| prompt | string | Yes | Description of desired lesson content (10-1000 chars) |
| language | string | Yes | Language code (e.g., "fr", "es", "de", "it") |
| voiceStyle | string | No | Voice style: "conversational", "formal", or "slow" |

**Response:** `201 Created`
```json
{
  "id": 1,
  "prompt": "Common greetings and introductions",
  "language": "fr",
  "voiceStyle": "conversational",
  "audioUrl": "https://bucket.s3.region.amazonaws.com/fr/uuid.mp3",
  "durationSeconds": 90,
  "wordPairs": [
    {
      "targetWord": "Bonjour",
      "translation": "Hello",
      "pronunciation": "bon-ZHOOR",
      "exampleSentence": "Bonjour, comment allez-vous?"
    },
    {
      "targetWord": "Merci",
      "translation": "Thank you",
      "pronunciation": "mehr-SEE",
      "exampleSentence": "Merci beaucoup!"
    }
  ],
  "createdAt": "2024-01-15T10:30:00"
}
```

**Error Responses:**
- `400 Bad Request` - Invalid input
- `500 Internal Server Error` - Server error

---

### 2. Get All Lessons

Retrieve all lessons.

**Endpoint:** `GET /lessons`

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "prompt": "Common greetings",
    "language": "fr",
    "voiceStyle": "conversational",
    "audioUrl": "https://...",
    "durationSeconds": 90,
    "wordPairs": [...],
    "createdAt": "2024-01-15T10:30:00"
  },
  {
    "id": 2,
    "prompt": "Restaurant vocabulary",
    "language": "fr",
    "voiceStyle": "formal",
    "audioUrl": "https://...",
    "durationSeconds": 120,
    "wordPairs": [...],
    "createdAt": "2024-01-15T11:00:00"
  }
]
```

---

### 3. Get Lesson by ID

Retrieve a specific lesson by its ID.

**Endpoint:** `GET /lessons/{id}`

**Path Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| id | integer | Lesson ID |

**Response:** `200 OK`
```json
{
  "id": 1,
  "prompt": "Common greetings",
  "language": "fr",
  "voiceStyle": "conversational",
  "audioUrl": "https://...",
  "durationSeconds": 90,
  "wordPairs": [...],
  "createdAt": "2024-01-15T10:30:00"
}
```

**Error Responses:**
- `404 Not Found` - Lesson not found

---

### 4. Get Lessons by Language

Retrieve all lessons for a specific language.

**Endpoint:** `GET /lessons/language/{language}`

**Path Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| language | string | Language code (e.g., "fr", "es") |

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "prompt": "Common greetings",
    "language": "fr",
    ...
  },
  {
    "id": 3,
    "prompt": "Numbers 1-100",
    "language": "fr",
    ...
  }
]
```

---

### 5. Delete Lesson

Delete a specific lesson.

**Endpoint:** `DELETE /lessons/{id}`

**Path Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| id | integer | Lesson ID |

**Response:** `204 No Content`

**Error Responses:**
- `404 Not Found` - Lesson not found

---

### 6. Health Check

Check if the service is running.

**Endpoint:** `GET /lessons/health`

**Response:** `200 OK`
```
Lesson service is running
```

---

## Data Models

### Lesson
```typescript
{
  id: number;
  prompt: string;
  language: string;
  voiceStyle?: string;
  audioUrl: string;
  durationSeconds: number;
  wordPairs: WordPair[];
  createdAt: string; // ISO 8601 datetime
}
```

### WordPair
```typescript
{
  targetWord: string;
  translation: string;
  pronunciation?: string;
  exampleSentence?: string;
}
```

---

## Language Codes

Supported languages:

| Code | Language |
|------|----------|
| fr | French |
| es | Spanish |
| de | German |
| it | Italian |

More languages coming soon!

---

## Voice Styles

| Style | Description |
|-------|-------------|
| conversational | Natural, everyday speech (default) |
| formal | Formal, clear pronunciation |
| slow | Slower pace for beginners |

---

## Error Handling

All errors follow this format:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Prompt is required",
  "path": "/api/v1/lessons/generate"
}
```

---

## Rate Limiting

Currently no rate limiting (to be implemented).

Recommended limits for production:
- 10 lesson generations per hour per user
- 100 API calls per minute per user

---

## Examples

### cURL Examples

#### Generate Lesson
```bash
curl -X POST http://localhost:8080/api/v1/lessons/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Common French greetings",
    "language": "fr",
    "voiceStyle": "conversational"
  }'
```

#### Get All Lessons
```bash
curl http://localhost:8080/api/v1/lessons
```

#### Get Lesson by ID
```bash
curl http://localhost:8080/api/v1/lessons/1
```

#### Get French Lessons
```bash
curl http://localhost:8080/api/v1/lessons/language/fr
```

#### Delete Lesson
```bash
curl -X DELETE http://localhost:8080/api/v1/lessons/1
```

### JavaScript/Fetch Examples

#### Generate Lesson
```javascript
const response = await fetch('http://localhost:8080/api/v1/lessons/generate', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    prompt: 'Common French greetings',
    language: 'fr',
    voiceStyle: 'conversational'
  })
});

const lesson = await response.json();
console.log(lesson);
```

#### Get All Lessons
```javascript
const response = await fetch('http://localhost:8080/api/v1/lessons');
const lessons = await response.json();
console.log(lessons);
```

### Dart/Flutter Examples

#### Generate Lesson
```dart
import 'package:dio/dio.dart';

final dio = Dio();

final response = await dio.post(
  'http://localhost:8080/api/v1/lessons/generate',
  data: {
    'prompt': 'Common French greetings',
    'language': 'fr',
    'voiceStyle': 'conversational',
  },
);

print(response.data);
```

---

## Future Endpoints (Planned)

### User Management
- `POST /auth/register` - Register new user
- `POST /auth/login` - Login user
- `GET /users/me` - Get current user profile
- `PUT /users/me` - Update user profile

### Progress Tracking
- `GET /progress` - Get user progress
- `POST /progress/complete` - Mark lesson as completed
- `GET /progress/stats` - Get learning statistics

### Advanced Features
- `POST /lessons/{id}/bookmark` - Bookmark a lesson
- `GET /lessons/recommended` - Get recommended lessons
- `POST /lessons/{id}/review` - Submit lesson review

---

## Changelog

### v1.0.0 (Current)
- Initial API release
- Basic CRUD operations for lessons
- Lesson generation endpoint
- Health check endpoint

### Planned for v1.1.0
- User authentication
- Progress tracking
- Lesson bookmarking
- Advanced filtering and search

---

## Support

For API issues or questions:
- Check the [Backend README](../backend/README.md)
- Review the [Quick Start Guide](../QUICKSTART.md)
- See [Design Patterns](../DESIGN_PATTERNS.md) for implementation details
