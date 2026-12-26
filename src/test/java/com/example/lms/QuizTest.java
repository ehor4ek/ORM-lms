package com.example.lms;

import com.example.lms.dto.CourseDtos.CourseDetails;
import com.example.lms.dto.QuizDtos.*;
import com.example.lms.entity.QuestionType;
import com.example.lms.exception.BusinessException;
import com.example.lms.exception.ConflictException;
import com.example.lms.service.EnrollmentService;
import com.example.lms.service.QuizService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class QuizTest extends IntegrationTestBase {

    @Autowired QuizService quizService;
    @Autowired EnrollmentService enrollmentService;

    Long moduleId;
    Long studentId;
    QuizView quiz;

    @BeforeEach
    void setUp() {
        CourseDetails course = fx.course();
        moduleId = course.modules().get(0).id();
        studentId = fx.student().id();
        enrollmentService.enroll(course.id(), studentId);
        quiz = quizService.create(moduleId, new QuizRequest("Quiz", 10, List.of(
                new QuestionRequest("Q1", QuestionType.SINGLE_CHOICE, List.of(
                        new OptionRequest("A", true), new OptionRequest("B", false))),
                new QuestionRequest("Q2", QuestionType.MULTIPLE_CHOICE, List.of(
                        new OptionRequest("C", true), new OptionRequest("D", true), new OptionRequest("E", false))))));
        flushAndClear();
    }

    private Long option(String questionText, String optionText) {
        return quizService.get(quiz.id()).questions().stream()
                .filter(q -> q.text().equals(questionText)).findFirst().orElseThrow()
                .options().stream().filter(o -> o.text().equals(optionText)).findFirst().orElseThrow().id();
    }

    private Long question(String text) {
        return quizService.get(quiz.id()).questions().stream()
                .filter(q -> q.text().equals(text)).findFirst().orElseThrow().id();
    }

    @Test
    void allAnswersCorrect_gives100AndPassed() {
        var answers = Map.of(
                question("Q1"), Set.of(option("Q1", "A")),
                question("Q2"), Set.of(option("Q2", "C"), option("Q2", "D")));

        QuizResultView result = quizService.take(quiz.id(), new TakeQuizRequest(studentId, answers));

        assertEquals(100, result.score());
        assertTrue(result.passed());
    }

    @Test
    void partialMultipleChoice_countsAsWrong() {
        var answers = Map.of(
                question("Q1"), Set.of(option("Q1", "A")),
                question("Q2"), Set.of(option("Q2", "C")));

        QuizResultView result = quizService.take(quiz.id(), new TakeQuizRequest(studentId, answers));

        assertEquals(50, result.score());
        assertFalse(result.passed());
    }

    @Test
    void resultsAreSavedAndQueryable() {
        quizService.take(quiz.id(), new TakeQuizRequest(studentId, Map.of()));
        flushAndClear();

        assertEquals(1, quizService.resultsOfQuiz(quiz.id()).size());
        assertEquals(0, quizService.resultsOfStudent(studentId).get(0).score());
    }

    @Test
    void quizWithoutCorrectOption_isRejected() {
        Long otherModule = fx.course().modules().get(0).id();
        var bad = new QuizRequest("Bad", null, List.of(new QuestionRequest("Q", QuestionType.SINGLE_CHOICE,
                List.of(new OptionRequest("A", false), new OptionRequest("B", false)))));
        assertThrows(BusinessException.class, () -> quizService.create(otherModule, bad));
    }

    @Test
    void secondQuizForSameModule_isConflict() {
        var again = new QuizRequest("Again", null, List.of(new QuestionRequest("Q", QuestionType.SINGLE_CHOICE,
                List.of(new OptionRequest("A", true), new OptionRequest("B", false)))));
        assertThrows(ConflictException.class, () -> quizService.create(moduleId, again));
    }

    @Test
    void takeByNotEnrolledStudent_isRejected() {
        Long other = fx.student().id();
        assertThrows(BusinessException.class,
                () -> quizService.take(quiz.id(), new TakeQuizRequest(other, Map.of())));
    }
}
