package com.example.lms.dto;

import com.example.lms.entity.SubmissionStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public final class AssignmentDtos {
    private AssignmentDtos() {
    }

    public record AssignmentRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 5000) String description,
            LocalDateTime dueDate,
            @NotNull @Min(1) Integer maxScore) {
    }

    public record AssignmentView(Long id, Long lessonId, String title, String description,
                                 LocalDateTime dueDate, Integer maxScore) {
    }

    public record SubmitRequest(
            @NotNull Long studentId,
            @NotBlank @Size(max = 10000) String content) {
    }

    public record GradeRequest(
            @NotNull @Min(0) Integer score,
            @Size(max = 2000) String feedback) {
    }

    public record SubmissionView(Long id, Long assignmentId, String assignmentTitle, Long studentId,
                                 String studentName, LocalDateTime submittedAt, String content,
                                 Integer score, String feedback, SubmissionStatus status) {
    }
}
