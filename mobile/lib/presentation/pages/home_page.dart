import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import '../bloc/lesson/lesson_bloc.dart';
import '../widgets/lesson_generator_form.dart';
import '../widgets/lesson_list_view.dart';

class HomePage extends StatefulWidget {
  const HomePage({super.key});

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  @override
  void initState() {
    super.initState();
    // Load cached lessons on startup
    context.read<LessonBloc>().add(const LoadCachedLessonsRequested());
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('RepeatAfterMe'),
        elevation: 0,
      ),
      body: BlocConsumer<LessonBloc, LessonState>(
        listener: (context, state) {
          if (state is LessonError) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text(state.message),
                backgroundColor: Colors.red,
              ),
            );
          } else if (state is LessonGenerated) {
            ScaffoldMessenger.of(context).showSnackBar(
              const SnackBar(
                content: Text('Lesson generated successfully!'),
                backgroundColor: Colors.green,
              ),
            );
            // Navigate to lesson player or reload list
            context.read<LessonBloc>().add(const LoadCachedLessonsRequested());
          }
        },
        builder: (context, state) {
          return Column(
            children: [
              // Lesson Generator Form
              const LessonGeneratorForm(),
              
              const Divider(height: 1),
              
              // Lesson List
              Expanded(
                child: _buildLessonList(state),
              ),
            ],
          );
        },
      ),
    );
  }

  Widget _buildLessonList(LessonState state) {
    if (state is LessonLoading) {
      return const Center(
        child: CircularProgressIndicator(),
      );
    } else if (state is LessonsLoaded) {
      if (state.lessons.isEmpty) {
        return const Center(
          child: Text('No lessons yet. Generate your first lesson!'),
        );
      }
      return LessonListView(lessons: state.lessons);
    } else if (state is LessonError) {
      return Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            const Icon(Icons.error_outline, size: 64, color: Colors.red),
            const SizedBox(height: 16),
            Text(state.message),
            const SizedBox(height: 16),
            ElevatedButton(
              onPressed: () {
                context.read<LessonBloc>().add(const LoadCachedLessonsRequested());
              },
              child: const Text('Retry'),
            ),
          ],
        ),
      );
    }
    
    return const Center(
      child: Text('Welcome! Generate a lesson to get started.'),
    );
  }
}
