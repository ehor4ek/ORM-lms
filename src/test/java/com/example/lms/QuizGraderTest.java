package com.example.lms;

import com.example.lms.entity.AnswerOption;
import com.example.lms.entity.Question;
import com.example.lms.service.QuizGrader;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Юнит-тест без Spring и БД. */
class QuizGraderTest {

    private final QuizGrader grader = new QuizGrader();

    private Question question(long id, long correctId, long wrongId) {
        Question q = new Question();
        q.setId(id);
        q.addOption(option(correctId, true));
        q.addOption(option(wrongId, false));
        return q;
    }

    private AnswerOption option(long id, boolean correct) {
        AnswerOption o = new AnswerOption();
        o.setId(id);
        o.setCorrect(correct);
        return o;
    }

    @Test
    void emptyQuiz_scoresZero() {
        assertEquals(0, grader.percent(List.of(), Map.of()));
    }

    @Test
    void halfCorrect_scoresFifty() {
        List<Question> questions = List.of(question(1, 11, 12), question(2, 21, 22));
        int percent = grader.percent(questions, Map.of(1L, Set.of(11L), 2L, Set.of(22L)));
        assertEquals(50, percent);
        assertFalse(grader.passed(percent));
    }

    @Test
    void missingAnswer_isWrong_andPassThresholdIsInclusive() {
        List<Question> questions = List.of(question(1, 11, 12), question(2, 21, 22), question(3, 31, 32));
        int percent = grader.percent(questions, Map.of(1L, Set.of(11L), 2L, Set.of(21L)));
        assertEquals(67, percent);
        assertTrue(grader.passed(percent));
        assertTrue(grader.passed(QuizGrader.PASS_PERCENT));
    }
}
