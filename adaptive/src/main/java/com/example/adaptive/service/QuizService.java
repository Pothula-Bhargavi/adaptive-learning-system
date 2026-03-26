package com.example.adaptive.service;

import com.example.adaptive.entity.Question;
import com.example.adaptive.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
    private QuestionRepository questionRepository;

    public Question getFirstQuestion(List<Long> shownQuestionIds) {
        List<Question> questions = questionRepository.findByDifficultyLevel("EASY");
        for (Question q : questions) {
            if (!shownQuestionIds.contains(q.getId())) {
                return q;
            }
        }
        return null;
    }

    public Question getQuestionById(Long id) {
        Optional<Question> optionalQuestion = questionRepository.findById(id);
        return optionalQuestion.orElse(null);
    }

    public boolean isCorrectAnswer(Long questionId, String selectedAnswer) {
        Question question = getQuestionById(questionId);
        if (question == null) {
            return false;
        }
        return question.getCorrectAnswer().equals(selectedAnswer);
    }

    public String getNextDifficulty(String currentDifficulty, boolean isCorrect) {
        if (isCorrect) {
            if (currentDifficulty.equals("EASY")) {
                return "MEDIUM";
            } else if (currentDifficulty.equals("MEDIUM")) {
                return "HARD";
            } else {
                return "HARD";
            }
        } else {
            if (currentDifficulty.equals("HARD")) {
                return "MEDIUM";
            } else if (currentDifficulty.equals("MEDIUM")) {
                return "EASY";
            } else {
                return "EASY";
            }
        }
    }

    public Question getNextQuestion(String difficultyLevel, List<Long> shownQuestionIds) {
        List<Question> questions = questionRepository.findByDifficultyLevel(difficultyLevel);
        for (Question q : questions) {
            if (!shownQuestionIds.contains(q.getId())) {
                return q;
            }
        }
        return null;
    }
}