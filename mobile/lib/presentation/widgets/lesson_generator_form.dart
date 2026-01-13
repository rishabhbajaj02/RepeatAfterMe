import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import '../bloc/lesson/lesson_bloc.dart';

class LessonGeneratorForm extends StatefulWidget {
  const LessonGeneratorForm({super.key});

  @override
  State<LessonGeneratorForm> createState() => _LessonGeneratorFormState();
}

class _LessonGeneratorFormState extends State<LessonGeneratorForm> {
  final _formKey = GlobalKey<FormState>();
  final _promptController = TextEditingController();
  String _selectedLanguage = 'fr';
  String _selectedVoiceStyle = 'conversational';

  @override
  void dispose() {
    _promptController.dispose();
    super.dispose();
  }

  void _generateLesson() {
    if (_formKey.currentState!.validate()) {
      context.read<LessonBloc>().add(
            GenerateLessonRequested(
              prompt: _promptController.text,
              language: _selectedLanguage,
              voiceStyle: _selectedVoiceStyle,
            ),
          );
      _promptController.clear();
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    
    return Card(
      margin: const EdgeInsets.all(16),
      elevation: 2,
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                'Generate New Lesson',
                style: theme.textTheme.titleLarge?.copyWith(
                  fontWeight: FontWeight.bold,
                ),
              ),
              const SizedBox(height: 16),
              
              // Prompt Input
              TextFormField(
                controller: _promptController,
                decoration: const InputDecoration(
                  labelText: 'Lesson Prompt',
                  hintText: 'e.g., Common greetings and introductions',
                  border: OutlineInputBorder(),
                  prefixIcon: Icon(Icons.edit_note),
                ),
                maxLines: 3,
                validator: (value) {
                  if (value == null || value.trim().isEmpty) {
                    return 'Please enter a prompt';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16),
              
              // Language Selection
              DropdownButtonFormField<String>(
                value: _selectedLanguage,
                decoration: const InputDecoration(
                  labelText: 'Target Language',
                  border: OutlineInputBorder(),
                  prefixIcon: Icon(Icons.language),
                ),
                items: const [
                  DropdownMenuItem(value: 'fr', child: Text('French')),
                  DropdownMenuItem(value: 'es', child: Text('Spanish')),
                  DropdownMenuItem(value: 'de', child: Text('German')),
                  DropdownMenuItem(value: 'it', child: Text('Italian')),
                ],
                onChanged: (value) {
                  setState(() {
                    _selectedLanguage = value!;
                  });
                },
              ),
              const SizedBox(height: 16),
              
              // Voice Style Selection
              DropdownButtonFormField<String>(
                value: _selectedVoiceStyle,
                decoration: const InputDecoration(
                  labelText: 'Voice Style',
                  border: OutlineInputBorder(),
                  prefixIcon: Icon(Icons.record_voice_over),
                ),
                items: const [
                  DropdownMenuItem(
                    value: 'conversational',
                    child: Text('Conversational'),
                  ),
                  DropdownMenuItem(
                    value: 'formal',
                    child: Text('Formal'),
                  ),
                  DropdownMenuItem(
                    value: 'slow',
                    child: Text('Slow (Beginner)'),
                  ),
                ],
                onChanged: (value) {
                  setState(() {
                    _selectedVoiceStyle = value!;
                  });
                },
              ),
              const SizedBox(height: 20),
              
              // Generate Button
              BlocBuilder<LessonBloc, LessonState>(
                builder: (context, state) {
                  final isLoading = state is LessonLoading;
                  
                  return FilledButton.icon(
                    onPressed: isLoading ? null : _generateLesson,
                    icon: isLoading
                        ? const SizedBox(
                            width: 20,
                            height: 20,
                            child: CircularProgressIndicator(
                              strokeWidth: 2,
                              color: Colors.white,
                            ),
                          )
                        : const Icon(Icons.auto_awesome),
                    label: Text(
                      isLoading ? 'Generating...' : 'Generate Lesson',
                    ),
                    style: FilledButton.styleFrom(
                      padding: const EdgeInsets.symmetric(vertical: 16),
                    ),
                  );
                },
              ),
            ],
          ),
        ),
      ),
    );
  }
}
