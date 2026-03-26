package com.example.adaptive.repository;

import com.example.adaptive.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByDifficultyLevel(String difficultyLevel);
    Question findById(long id);
}