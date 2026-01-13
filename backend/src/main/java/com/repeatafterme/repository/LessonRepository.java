package com.repeatafterme.repository;

import com.repeatafterme.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByLanguageOrderByCreatedAtDesc(String language);

    List<Lesson> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("SELECT l FROM Lesson l WHERE l.createdAt > :date ORDER BY l.createdAt DESC")
    List<Lesson> findRecentLessons(@Param("date") LocalDateTime date);

    @Query("SELECT l FROM Lesson l WHERE l.userId = :userId AND l.language = :language ORDER BY l.createdAt DESC")
    List<Lesson> findByUserIdAndLanguage(@Param("userId") Long userId, @Param("language") String language);
}
