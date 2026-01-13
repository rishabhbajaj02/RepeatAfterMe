import 'package:dartz/dartz.dart';
import 'package:injectable/injectable.dart';
import '../entities/lesson.dart';
import '../repositories/lesson_repository.dart';
import '../../core/error/failures.dart';

/// Use case for generating a new lesson
@injectable
class GenerateLessonUseCase {
  final LessonRepository repository;

  GenerateLessonUseCase(this.repository);

  Future<Either<Failure, Lesson>> call({
    required String prompt,
    required String language,
    String? voiceStyle,
  }) async {
    // Validate input
    if (prompt.trim().isEmpty) {
      return const Left(ValidationFailure('Prompt cannot be empty'));
    }

    if (language.trim().isEmpty) {
      return const Left(ValidationFailure('Language must be specified'));
    }

    // Call repository
    return await repository.generateLesson(
      prompt: prompt,
      language: language,
      voiceStyle: voiceStyle,
    );
  }
}

/// Use case for getting cached lessons
@injectable
class GetCachedLessonsUseCase {
  final LessonRepository repository;

  GetCachedLessonsUseCase(this.repository);

  Future<Either<Failure, List<Lesson>>> call() async {
    return await repository.getCachedLessons();
  }
}

/// Use case for deleting a lesson
@injectable
class DeleteLessonUseCase {
  final LessonRepository repository;

  DeleteLessonUseCase(this.repository);

  Future<Either<Failure, void>> call(String lessonId) async {
    if (lessonId.trim().isEmpty) {
      return const Left(ValidationFailure('Lesson ID cannot be empty'));
    }

    return await repository.deleteLesson(lessonId);
  }
}
