import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import '../../../domain/entities/lesson.dart';
import '../../../domain/usecases/lesson_usecases.dart';

// Events
abstract class LessonEvent extends Equatable {
  const LessonEvent();

  @override
  List<Object?> get props => [];
}

class GenerateLessonRequested extends LessonEvent {
  final String prompt;
  final String language;
  final String? voiceStyle;

  const GenerateLessonRequested({
    required this.prompt,
    required this.language,
    this.voiceStyle,
  });

  @override
  List<Object?> get props => [prompt, language, voiceStyle];
}

class LoadCachedLessonsRequested extends LessonEvent {
  const LoadCachedLessonsRequested();
}

class DeleteLessonRequested extends LessonEvent {
  final String lessonId;

  const DeleteLessonRequested(this.lessonId);

  @override
  List<Object?> get props => [lessonId];
}

// States
abstract class LessonState extends Equatable {
  const LessonState();

  @override
  List<Object?> get props => [];
}

class LessonInitial extends LessonState {}

class LessonLoading extends LessonState {}

class LessonGenerated extends LessonState {
  final Lesson lesson;

  const LessonGenerated(this.lesson);

  @override
  List<Object?> get props => [lesson];
}

class LessonsLoaded extends LessonState {
  final List<Lesson> lessons;

  const LessonsLoaded(this.lessons);

  @override
  List<Object?> get props => [lessons];
}

class LessonError extends LessonState {
  final String message;

  const LessonError(this.message);

  @override
  List<Object?> get props => [message];
}

// BLoC
@injectable
class LessonBloc extends Bloc<LessonEvent, LessonState> {
  final GenerateLessonUseCase generateLessonUseCase;
  final GetCachedLessonsUseCase getCachedLessonsUseCase;
  final DeleteLessonUseCase deleteLessonUseCase;

  LessonBloc({
    required this.generateLessonUseCase,
    required this.getCachedLessonsUseCase,
    required this.deleteLessonUseCase,
  }) : super(LessonInitial()) {
    on<GenerateLessonRequested>(_onGenerateLessonRequested);
    on<LoadCachedLessonsRequested>(_onLoadCachedLessonsRequested);
    on<DeleteLessonRequested>(_onDeleteLessonRequested);
  }

  Future<void> _onGenerateLessonRequested(
    GenerateLessonRequested event,
    Emitter<LessonState> emit,
  ) async {
    emit(LessonLoading());

    final result = await generateLessonUseCase(
      prompt: event.prompt,
      language: event.language,
      voiceStyle: event.voiceStyle,
    );

    result.fold(
      (failure) => emit(LessonError(failure.message)),
      (lesson) => emit(LessonGenerated(lesson)),
    );
  }

  Future<void> _onLoadCachedLessonsRequested(
    LoadCachedLessonsRequested event,
    Emitter<LessonState> emit,
  ) async {
    emit(LessonLoading());

    final result = await getCachedLessonsUseCase();

    result.fold(
      (failure) => emit(LessonError(failure.message)),
      (lessons) => emit(LessonsLoaded(lessons)),
    );
  }

  Future<void> _onDeleteLessonRequested(
    DeleteLessonRequested event,
    Emitter<LessonState> emit,
  ) async {
    final result = await deleteLessonUseCase(event.lessonId);

    result.fold(
      (failure) => emit(LessonError(failure.message)),
      (_) {
        // Reload cached lessons after deletion
        add(const LoadCachedLessonsRequested());
      },
    );
  }
}
