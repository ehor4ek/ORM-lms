package com.example.lms.web;

import com.example.lms.dto.AssignmentDtos.*;
import com.example.lms.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping("/lessons/{lessonId}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentView create(@PathVariable Long lessonId, @Valid @RequestBody AssignmentRequest request) {
        return assignmentService.create(lessonId, request);
    }

    @GetMapping("/assignments/{id}")
    public AssignmentView get(@PathVariable Long id) {
        return assignmentService.get(id);
    }

    @PutMapping("/assignments/{id}")
    public AssignmentView update(@PathVariable Long id, @Valid @RequestBody AssignmentRequest request) {
        return assignmentService.update(id, request);
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        assignmentService.delete(id);
    }

    @PostMapping("/assignments/{id}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionView submit(@PathVariable Long id, @Valid @RequestBody SubmitRequest request) {
        return assignmentService.submit(id, request);
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<SubmissionView> submissions(@PathVariable Long id) {
        return assignmentService.submissionsOfAssignment(id);
    }

    @PutMapping("/submissions/{id}/grade")
    public SubmissionView grade(@PathVariable Long id, @Valid @RequestBody GradeRequest request) {
        return assignmentService.grade(id, request);
    }
}
