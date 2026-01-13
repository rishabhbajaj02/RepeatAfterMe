package com.repeatafterme.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "word_pairs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WordPair {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "target_word", nullable = false, length = 200)
    private String targetWord;

    @Column(nullable = false, length = 200)
    private String translation;

    @Column(length = 200)
    private String pronunciation;

    @Column(name = "example_sentence", length = 500)
    private String exampleSentence;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id", nullable = false)
    @JsonIgnore
    private Lesson lesson;
}
