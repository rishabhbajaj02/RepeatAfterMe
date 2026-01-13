import 'package:equatable/equatable.dart';

/// Domain entity representing a language learning lesson
class Lesson extends Equatable {
  final String id;
  final String prompt;
  final String language;
  final List<WordPair> wordPairs;
  final String audioUrl;
  final DateTime createdAt;
  final int duration; // in seconds

  const Lesson({
    required this.id,
    required this.prompt,
    required this.language,
    required this.wordPairs,
    required this.audioUrl,
    required this.createdAt,
    required this.duration,
  });

  @override
  List<Object?> get props => [
        id,
        prompt,
        language,
        wordPairs,
        audioUrl,
        createdAt,
        duration,
      ];
}

/// Represents a word pair (target language + translation)
class WordPair extends Equatable {
  final String targetWord;
  final String translation;
  final String? pronunciation;
  final String? exampleSentence;

  const WordPair({
    required this.targetWord,
    required this.translation,
    this.pronunciation,
    this.exampleSentence,
  });

  @override
  List<Object?> get props => [
        targetWord,
        translation,
        pronunciation,
        exampleSentence,
      ];
}
