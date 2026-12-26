package com.example.lms.service;

import com.example.lms.entity.AnswerOption;
import com.example.lms.entity.Question;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Чистая логика подсчёта результата теста, без доступа к БД. */
@Component
public class QuizGrader {

    public static final int PASS_PERCENT = 60;

    /** Вопрос засчитывается, только если выбранные варианты точно совпадают с правильными. */
    public boolean isCorrect(Question question, Set<Long> selected) {
        Set<Long> right = question.getOptions().stream()
                .filter(AnswerOption::isCorrect)
                .map(AnswerOption::getId)
                .collect(Collectors.toSet());
        return right.equals(selected);
    }

    public int percent(Collection<Question> questions, Map<Long, Set<Long>> answers) {
        if (questions.isEmpty()) {
            return 0;
        }
        long correct = questions.stream()
                .filter(q -> isCorrect(q, answers.getOrDefault(q.getId(), Set.of())))
                .count();
        return (int) Math.round(correct * 100.0 / questions.size());
    }

    public boolean passed(int percent) {
        return percent >= PASS_PERCENT;
    }
}
