package com.example.lms.dto;

import com.example.lms.entity.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class QuizDtos {
    private QuizDtos() {
    }

    public record OptionRequest(@NotBlank @Size(max = 1000) String text, boolean correct) {
    }

    public record QuestionRequest(
            @NotBlank @Size(max = 2000) String text,
            @NotNull QuestionType type,
            @NotEmpty @Valid List<OptionRequest> options) {
    }

    public record QuizRequest(
            @NotBlank @Size(max = 200) String title,
            @Min(1) Integer timeLimit,
            @NotEmpty @Valid List<QuestionRequest> questions) {
    }

    /** Для студента: флаг correct не отдаётся. */
    public record OptionView(Long id, String text) {
    }

    public record QuestionView(Long id, String text, QuestionType type, List<OptionView> options) {
    }

    public record QuizView(Long id, Long moduleId, String title, Integer timeLimit, List<QuestionView> questions) {
    }

    /** answers: id вопроса -> id выбранных вариантов. */
    public record TakeQuizRequest(
            @NotNull Long studentId,
            @NotNull Map<Long, Set<Long>> answers) {
    }

    public record QuizResultView(Long id, Long quizId, String quizTitle, Long studentId, String studentName,
                                 int score, boolean passed, LocalDateTime takenAt) {
    }
}
