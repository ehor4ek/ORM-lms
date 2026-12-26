package com.example.lms.web;

import com.example.lms.dto.QuizDtos.*;
import com.example.lms.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @PostMapping("/modules/{moduleId}/quiz")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizView create(@PathVariable Long moduleId, @Valid @RequestBody QuizRequest request) {
        return quizService.create(moduleId, request);
    }

    @GetMapping("/quizzes/{id}")
    public QuizView get(@PathVariable Long id) {
        return quizService.get(id);
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        quizService.delete(id);
    }

    @PostMapping("/quizzes/{id}/take")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResultView take(@PathVariable Long id, @Valid @RequestBody TakeQuizRequest request) {
        return quizService.take(id, request);
    }

    @GetMapping("/quizzes/{id}/results")
    public List<QuizResultView> results(@PathVariable Long id) {
        return quizService.resultsOfQuiz(id);
    }
}
