package com.example.lms.service;

import com.example.lms.dto.QuizDtos.*;
import com.example.lms.entity.*;
import com.example.lms.exception.BusinessException;
import com.example.lms.exception.ConflictException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.repository.CourseModuleRepository;
import com.example.lms.repository.QuizRepository;
import com.example.lms.repository.QuizSubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {

    private final QuizRepository quizRepository;
    private final CourseModuleRepository moduleRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuizGrader grader;
    private final Lookup lookup;

    @Transactional
    public QuizView create(Long moduleId, QuizRequest request) {
        CourseModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module", moduleId));
        if (quizRepository.existsByModuleId(moduleId)) {
            throw new ConflictException("Module " + moduleId + " already has a quiz");
        }
        request.questions().forEach(this::validate);

        Quiz quiz = new Quiz();
        quiz.setModule(module);
        quiz.setTitle(request.title().trim());
        quiz.setTimeLimit(request.timeLimit());
        for (QuestionRequest qr : request.questions()) {
            Question question = new Question();
            question.setText(qr.text());
            question.setType(qr.type());
            qr.options().forEach(or -> {
                AnswerOption option = new AnswerOption();
                option.setText(or.text());
                option.setCorrect(or.correct());
                question.addOption(option);
            });
            quiz.addQuestion(question);
        }
        module.setQuiz(quiz);
        quizRepository.save(quiz);
        log.info("Quiz created: id={}, module={}, questions={}", quiz.getId(), moduleId, quiz.getQuestions().size());
        return toView(quiz);
    }

    public QuizView get(Long quizId) {
        return toView(findDetails(quizId));
    }

    @Transactional
    public void delete(Long quizId) {
        Quiz quiz = findDetails(quizId);
        quiz.getModule().setQuiz(null);
        quizRepository.delete(quiz);
        log.info("Quiz deleted: id={}", quizId);
    }

    /** Считает результат по выбранным вариантам и сохраняет QuizSubmission. */
    @Transactional
    public QuizResultView take(Long quizId, TakeQuizRequest request) {
        Quiz quiz = findDetails(quizId);
        User student = lookup.student(request.studentId());
        lookup.requireEnrolled(student.getId(), quiz.getModule().getCourse().getId());

        int percent = grader.percent(quiz.getQuestions(), request.answers());
        QuizSubmission result = new QuizSubmission();
        result.setQuiz(quiz);
        result.setStudent(student);
        result.setScore(percent);
        result.setPassed(grader.passed(percent));
        result.setTakenAt(LocalDateTime.now());
        quizSubmissionRepository.save(result);
        log.info("Quiz {} taken by student {}: {}%", quizId, student.getId(), percent);
        return toView(result);
    }

    public List<QuizResultView> resultsOfQuiz(Long quizId) {
        findDetails(quizId);
        return quizSubmissionRepository.findByQuizId(quizId).stream().map(this::toView).toList();
    }

    public List<QuizResultView> resultsOfStudent(Long studentId) {
        lookup.user(studentId);
        return quizSubmissionRepository.findByStudentId(studentId).stream().map(this::toView).toList();
    }

    private Quiz findDetails(Long id) {
        return quizRepository.findDetailsById(id).orElseThrow(() -> new NotFoundException("Quiz", id));
    }

    private void validate(QuestionRequest q) {
        long correct = q.options().stream().filter(OptionRequest::correct).count();
        if (q.options().size() < 2) {
            throw new BusinessException("Question needs at least 2 options: " + q.text());
        }
        if (correct == 0) {
            throw new BusinessException("Question needs a correct option: " + q.text());
        }
        if (q.type() == QuestionType.SINGLE_CHOICE && correct != 1) {
            throw new BusinessException("Single-choice question must have exactly one correct option: " + q.text());
        }
    }

    private QuizView toView(Quiz quiz) {
        List<QuestionView> questions = quiz.getQuestions().stream()
                .map(q -> new QuestionView(q.getId(), q.getText(), q.getType(),
                        q.getOptions().stream().map(o -> new OptionView(o.getId(), o.getText())).toList()))
                .toList();
        return new QuizView(quiz.getId(), quiz.getModule().getId(), quiz.getTitle(), quiz.getTimeLimit(), questions);
    }

    private QuizResultView toView(QuizSubmission s) {
        return new QuizResultView(s.getId(), s.getQuiz().getId(), s.getQuiz().getTitle(), s.getStudent().getId(),
                s.getStudent().getName(), s.getScore(), s.isPassed(), s.getTakenAt());
    }
}
