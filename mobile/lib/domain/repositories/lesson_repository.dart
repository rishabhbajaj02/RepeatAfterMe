import 'package:dartz/dartz.dart';
import '../entities/lesson.dart';
import '../../core/error/failures.dart';

/// Repository interface for lesson operations
abstract class LessonRepository {
  /// Generate a new lesson based on user prompt
  Future<Either<Failure, Lesson>> generateLesson({
    required String prompt,
    required String language,
    String? voiceStyle,
  });

  /// Get cached lessons from local storage
  Future<Either<Failure, List<Lesson>>> getCachedLessons();

  /// Get a specific lesson by ID
  Future<Either<Failure, Lesson>> getLessonById(String id);

  /// Delete a lesson
  Future<Either<Failure, void>> deleteLesson(String id);

  /// Save lesson to local cache
  Future<Either<Failure, void>> cacheLesson(Lesson lesson);
}
