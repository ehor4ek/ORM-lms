package com.example.lms.web;

import com.example.lms.dto.AssignmentDtos.SubmissionView;
import com.example.lms.dto.CourseDtos.EnrollmentView;
import com.example.lms.dto.QuizDtos.QuizResultView;
import com.example.lms.dto.UserDtos.ProfileRequest;
import com.example.lms.dto.UserDtos.UserRequest;
import com.example.lms.dto.UserDtos.UserResponse;
import com.example.lms.service.AssignmentService;
import com.example.lms.service.EnrollmentService;
import com.example.lms.service.QuizService;
import com.example.lms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final EnrollmentService enrollmentService;
    private final AssignmentService assignmentService;
    private final QuizService quizService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }

    @GetMapping
    public List<UserResponse> list() {
        return userService.list();
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return userService.get(id);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return userService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }

    @PutMapping("/{id}/profile")
    public UserResponse updateProfile(@PathVariable Long id, @Valid @RequestBody ProfileRequest request) {
        return userService.updateProfile(id, request);
    }

    @GetMapping("/{id}/enrollments")
    public List<EnrollmentView> enrollments(@PathVariable Long id) {
        return enrollmentService.coursesOfStudent(id);
    }

    /** Решения студента (его задания и оценки). */
    @GetMapping("/{id}/assignments")
    public List<SubmissionView> submissions(@PathVariable Long id) {
        return assignmentService.submissionsOfStudent(id);
    }

    @GetMapping("/{id}/quiz-results")
    public List<QuizResultView> quizResults(@PathVariable Long id) {
        return quizService.resultsOfStudent(id);
    }
}
