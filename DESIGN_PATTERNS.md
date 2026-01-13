# Low-Level Design Patterns for RepeatAfterMe

## Overview
This document outlines the design patterns used in the RepeatAfterMe application to ensure maintainability, scalability, and testability.

---

## Frontend (Flutter) Design Patterns

### 1. **Clean Architecture**
**Purpose**: Separate concerns into distinct layers for better testability and maintainability.

**Layers**:
- **Presentation Layer**: UI components, BLoC/Cubit for state management
- **Domain Layer**: Business logic, use cases, entities
- **Data Layer**: Repositories, data sources (API, local DB)

**Benefits**:
- Independent of frameworks
- Testable business logic
- UI independent of data sources

**Implementation**:
```
lib/
├── core/
├── data/
│   ├── datasources/
│   ├── models/
│   └── repositories/
├── domain/
│   ├── entities/
│   ├── repositories/
│   └── usecases/
└── presentation/
    ├── bloc/
    ├── pages/
    └── widgets/
```

---

### 2. **BLoC (Business Logic Component) Pattern**
**Purpose**: Separate business logic from UI, manage state predictably.

**Components**:
- **Events**: User actions or system events
- **States**: UI states based on business logic
- **BLoC**: Processes events and emits states

**Benefits**:
- Predictable state management
- Easy testing
- Reusable business logic

**Example**:
```dart
// Events
abstract class LessonEvent {}
class GenerateLessonRequested extends LessonEvent {
  final String prompt;
  GenerateLessonRequested(this.prompt);
}

// States
abstract class LessonState {}
class LessonInitial extends LessonState {}
class LessonLoading extends LessonState {}
class LessonLoaded extends LessonState {
  final Lesson lesson;
  LessonLoaded(this.lesson);
}
class LessonError extends LessonState {
  final String message;
  LessonError(this.message);
}

// BLoC
class LessonBloc extends Bloc<LessonEvent, LessonState> {
  final GenerateLessonUseCase generateLessonUseCase;
  
  LessonBloc({required this.generateLessonUseCase}) : super(LessonInitial());
}
```

---

### 3. **Repository Pattern**
**Purpose**: Abstract data sources, provide a clean API for data access.

**Benefits**:
- Single source of truth
- Easy to switch data sources
- Centralized caching logic

**Example**:
```dart
abstract class LessonRepository {
  Future<Either<Failure, Lesson>> generateLesson(String prompt);
  Future<Either<Failure, List<Lesson>>> getCachedLessons();
}

class LessonRepositoryImpl implements LessonRepository {
  final LessonRemoteDataSource remoteDataSource;
  final LessonLocalDataSource localDataSource;
  final NetworkInfo networkInfo;
  
  // Implementation with caching logic
}
```

---

### 4. **Dependency Injection (Service Locator)**
**Purpose**: Manage dependencies, improve testability.

**Tool**: `get_it` package

**Benefits**:
- Loose coupling
- Easy mocking for tests
- Centralized dependency management

**Example**:
```dart
final sl = GetIt.instance;

void init() {
  // BLoC
  sl.registerFactory(() => LessonBloc(generateLessonUseCase: sl()));
  
  // Use cases
  sl.registerLazySingleton(() => GenerateLessonUseCase(sl()));
  
  // Repositories
  sl.registerLazySingleton<LessonRepository>(
    () => LessonRepositoryImpl(
      remoteDataSource: sl(),
      localDataSource: sl(),
      networkInfo: sl(),
    ),
  );
}
```

---

### 5. **Factory Pattern**
**Purpose**: Create objects without specifying exact class.

**Use Case**: Creating different audio player configurations.

**Example**:
```dart
abstract class AudioPlayerFactory {
  AudioPlayer create(AudioConfig config);
}

class StandardAudioPlayerFactory implements AudioPlayerFactory {
  @override
  AudioPlayer create(AudioConfig config) {
    return AudioPlayer()
      ..setSpeed(config.speed)
      ..setVolume(config.volume);
  }
}
```

---

### 6. **Observer Pattern**
**Purpose**: Notify multiple objects about state changes.

**Use Case**: Progress tracking, analytics.

**Example**:
```dart
abstract class LessonProgressObserver {
  void onProgressUpdate(LessonProgress progress);
}

class LessonProgressTracker {
  final List<LessonProgressObserver> _observers = [];
  
  void addObserver(LessonProgressObserver observer) {
    _observers.add(observer);
  }
  
  void notifyProgress(LessonProgress progress) {
    for (var observer in _observers) {
      observer.onProgressUpdate(progress);
    }
  }
}
```

---

## Backend (Java Spring Boot) Design Patterns

### 7. **MVC (Model-View-Controller) Pattern**
**Purpose**: Separate concerns in web applications.

**Components**:
- **Model**: Data entities
- **View**: JSON responses (REST API)
- **Controller**: Handle HTTP requests

**Example**:
```java
@RestController
@RequestMapping("/api/v1/lessons")
public class LessonController {
    private final LessonService lessonService;
    
    @PostMapping("/generate")
    public ResponseEntity<LessonResponse> generateLesson(
        @RequestBody LessonRequest request) {
        return ResponseEntity.ok(lessonService.generateLesson(request));
    }
}
```

---

### 8. **Service Layer Pattern**
**Purpose**: Encapsulate business logic, keep controllers thin.

**Benefits**:
- Reusable business logic
- Transaction management
- Easy testing

**Example**:
```java
@Service
@Transactional
public class LessonService {
    private final LessonRepository lessonRepository;
    private final WordSetGenerator wordSetGenerator;
    private final AudioGenerator audioGenerator;
    private final CacheService cacheService;
    
    public LessonResponse generateLesson(LessonRequest request) {
        // 1. Generate word set using LLM
        WordSet wordSet = wordSetGenerator.generate(request.getPrompt());
        
        // 2. Generate audio
        AudioFile audio = audioGenerator.createPimsleurAudio(wordSet);
        
        // 3. Save to database
        Lesson lesson = lessonRepository.save(new Lesson(wordSet, audio));
        
        // 4. Cache result
        cacheService.cacheLesson(lesson);
        
        return LessonResponse.from(lesson);
    }
}
```

---

### 9. **Repository Pattern (JPA)**
**Purpose**: Abstract database operations.

**Example**:
```java
@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    List<Lesson> findByUserIdAndLanguage(Long userId, String language);
    
    @Query("SELECT l FROM Lesson l WHERE l.createdAt > :date")
    List<Lesson> findRecentLessons(@Param("date") LocalDateTime date);
}
```

---

### 10. **Strategy Pattern**
**Purpose**: Define family of algorithms, make them interchangeable.

**Use Case**: Different TTS providers (Google, ElevenLabs, AWS Polly).

**Example**:
```java
public interface TTSStrategy {
    AudioFile generateSpeech(String text, String language, VoiceConfig config);
}

@Component
public class GoogleTTSStrategy implements TTSStrategy {
    @Override
    public AudioFile generateSpeech(String text, String language, VoiceConfig config) {
        // Google Cloud TTS implementation
    }
}

@Component
public class ElevenLabsTTSStrategy implements TTSStrategy {
    @Override
    public AudioFile generateSpeech(String text, String language, VoiceConfig config) {
        // ElevenLabs implementation
    }
}

@Service
public class TTSService {
    private final Map<String, TTSStrategy> strategies;
    
    public AudioFile generateSpeech(String provider, String text, String language) {
        TTSStrategy strategy = strategies.get(provider);
        return strategy.generateSpeech(text, language, defaultConfig);
    }
}
```

---

### 11. **Builder Pattern**
**Purpose**: Construct complex objects step by step.

**Use Case**: Building Pimsleur-style audio lessons with multiple segments.

**Example**:
```java
public class PimsleurLessonBuilder {
    private List<AudioSegment> segments = new ArrayList<>();
    private VoiceConfig nativeVoice;
    private VoiceConfig learnerVoice;
    private Duration pauseDuration;
    
    public PimsleurLessonBuilder withNativeVoice(VoiceConfig voice) {
        this.nativeVoice = voice;
        return this;
    }
    
    public PimsleurLessonBuilder addWordPair(String french, String english) {
        segments.add(new IntroductionSegment(french, nativeVoice));
        segments.add(new PauseSegment(pauseDuration));
        segments.add(new RepetitionSegment(french, learnerVoice));
        segments.add(new TranslationSegment(english, nativeVoice));
        return this;
    }
    
    public PimsleurLesson build() {
        return new PimsleurLesson(segments, nativeVoice, learnerVoice);
    }
}
```

---

### 12. **Template Method Pattern**
**Purpose**: Define skeleton of algorithm, let subclasses override steps.

**Use Case**: Audio generation workflow.

**Example**:
```java
public abstract class AudioGenerationTemplate {
    
    public final AudioFile generateAudio(WordSet wordSet) {
        List<String> script = prepareScript(wordSet);
        AudioSegments segments = generateSegments(script);
        AudioFile merged = mergeSegments(segments);
        AudioFile processed = postProcess(merged);
        return processed;
    }
    
    protected abstract List<String> prepareScript(WordSet wordSet);
    protected abstract AudioSegments generateSegments(List<String> script);
    
    protected AudioFile mergeSegments(AudioSegments segments) {
        // Default implementation
    }
    
    protected AudioFile postProcess(AudioFile audio) {
        // Default implementation
    }
}

public class PimsleurAudioGenerator extends AudioGenerationTemplate {
    @Override
    protected List<String> prepareScript(WordSet wordSet) {
        // Pimsleur-specific script generation
    }
    
    @Override
    protected AudioSegments generateSegments(List<String> script) {
        // Pimsleur-specific segment generation
    }
}
```

---

### 13. **Facade Pattern**
**Purpose**: Provide simplified interface to complex subsystem.

**Use Case**: Simplify interaction with multiple external services.

**Example**:
```java
@Service
public class LessonGenerationFacade {
    private final OpenAIService openAIService;
    private final TTSService ttsService;
    private final StorageService storageService;
    private final LessonRepository lessonRepository;
    
    public Lesson generateCompleteLesson(String prompt, String language) {
        // 1. Generate word set
        WordSet wordSet = openAIService.generateWordSet(prompt, language);
        
        // 2. Generate audio
        AudioFile audio = ttsService.generatePimsleurAudio(wordSet);
        
        // 3. Upload to storage
        String audioUrl = storageService.uploadAudio(audio);
        
        // 4. Save to database
        Lesson lesson = new Lesson(wordSet, audioUrl);
        return lessonRepository.save(lesson);
    }
}
```

---

### 14. **Chain of Responsibility Pattern**
**Purpose**: Pass request along chain of handlers.

**Use Case**: Audio processing pipeline (normalization, noise reduction, compression).

**Example**:
```java
public abstract class AudioProcessor {
    protected AudioProcessor next;
    
    public void setNext(AudioProcessor processor) {
        this.next = processor;
    }
    
    public AudioFile process(AudioFile audio) {
        AudioFile processed = doProcess(audio);
        if (next != null) {
            return next.process(processed);
        }
        return processed;
    }
    
    protected abstract AudioFile doProcess(AudioFile audio);
}

public class NormalizationProcessor extends AudioProcessor {
    @Override
    protected AudioFile doProcess(AudioFile audio) {
        // Normalize audio levels
    }
}

public class CompressionProcessor extends AudioProcessor {
    @Override
    protected AudioFile doProcess(AudioFile audio) {
        // Compress audio file
    }
}

// Usage
AudioProcessor pipeline = new NormalizationProcessor();
pipeline.setNext(new NoiseReductionProcessor());
pipeline.setNext(new CompressionProcessor());
AudioFile result = pipeline.process(rawAudio);
```

---

### 15. **Singleton Pattern (Spring Managed)**
**Purpose**: Ensure single instance of a class.

**Use Case**: Configuration, connection pools.

**Example**:
```java
@Configuration
public class AppConfig {
    
    @Bean
    @Scope("singleton") // Default in Spring
    public RedisConnectionFactory redisConnectionFactory() {
        return new LettuceConnectionFactory();
    }
}
```

---

### 16. **DTO (Data Transfer Object) Pattern**
**Purpose**: Transfer data between layers, decouple API from domain.

**Example**:
```java
// Request DTO
public class LessonRequest {
    @NotBlank
    private String prompt;
    
    @NotNull
    private String language;
    
    private String voiceStyle;
    
    // Getters, setters
}

// Response DTO
public class LessonResponse {
    private Long id;
    private List<WordPairDTO> words;
    private String audioUrl;
    private LocalDateTime createdAt;
    
    public static LessonResponse from(Lesson lesson) {
        // Map entity to DTO
    }
}
```

---

## Additional Patterns

### 17. **Circuit Breaker Pattern**
**Purpose**: Prevent cascading failures when calling external services.

**Tool**: Resilience4j

**Example**:
```java
@Service
public class TTSService {
    
    @CircuitBreaker(name = "ttsService", fallbackMethod = "fallbackGenerateSpeech")
    @Retry(name = "ttsService")
    public AudioFile generateSpeech(String text) {
        return externalTTSProvider.generate(text);
    }
    
    public AudioFile fallbackGenerateSpeech(String text, Exception e) {
        // Return cached audio or error response
    }
}
```

---

### 18. **Caching Pattern**
**Purpose**: Improve performance, reduce external API calls.

**Strategy**: 
- Cache generated audio files (expensive to regenerate)
- Cache word sets for common prompts
- Use Redis for distributed caching

**Example**:
```java
@Service
public class CacheService {
    
    @Cacheable(value = "lessons", key = "#prompt + '_' + #language")
    public Lesson getCachedLesson(String prompt, String language) {
        return null; // Will trigger actual generation if not cached
    }
    
    @CachePut(value = "lessons", key = "#lesson.prompt + '_' + #lesson.language")
    public Lesson cacheLesson(Lesson lesson) {
        return lesson;
    }
}
```

---

## Summary

### Frontend Patterns:
1. Clean Architecture
2. BLoC Pattern
3. Repository Pattern
4. Dependency Injection
5. Factory Pattern
6. Observer Pattern

### Backend Patterns:
7. MVC Pattern
8. Service Layer Pattern
9. Repository Pattern (JPA)
10. Strategy Pattern (TTS providers)
11. Builder Pattern (Audio lessons)
12. Template Method Pattern (Audio generation)
13. Facade Pattern (Service orchestration)
14. Chain of Responsibility (Audio processing)
15. Singleton Pattern (Configuration)
16. DTO Pattern (API layer)
17. Circuit Breaker Pattern (Resilience)
18. Caching Pattern (Performance)

These patterns will help you build a robust, maintainable, and scalable application!
