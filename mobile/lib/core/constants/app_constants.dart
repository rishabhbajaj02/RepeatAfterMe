class AppConstants {
  // API Configuration
  static const String baseUrl = 'http://localhost:8080/api/v1';
  static const Duration connectionTimeout = Duration(seconds: 30);
  static const Duration receiveTimeout = Duration(seconds: 30);
  
  // Storage Keys
  static const String userTokenKey = 'user_token';
  static const String cachedLessonsKey = 'cached_lessons';
  
  // Audio Configuration
  static const double defaultPlaybackSpeed = 1.0;
  static const double minPlaybackSpeed = 0.5;
  static const double maxPlaybackSpeed = 2.0;
  
  // Languages
  static const String languageFrench = 'fr';
  static const String languageEnglish = 'en';
  
  // Pimsleur Style Configuration
  static const Duration defaultPauseDuration = Duration(seconds: 2);
  static const int defaultRepetitions = 3;
}
