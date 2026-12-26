package com.example.lms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public final class CourseDtos {
    private CourseDtos() {
    }

    public record CategoryRequest(@NotBlank @Size(max = 100) String name) {
    }

    public record CategoryResponse(Long id, String name) {
    }

    public record LessonRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 10000) String content,
            @Size(max = 500) String videoUrl) {
    }

    public record ModuleRequest(
            @NotBlank @Size(max = 200) String title,
            Integer orderIndex,
            @Size(max = 2000) String description,
            @Valid List<LessonRequest> lessons) {
    }

    public record CreateCourse(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 5000) String description,
            @NotNull Long categoryId,
            @NotNull Long teacherId,
            @Size(max = 50) String duration,
            LocalDate startDate,
            Set<@NotBlank String> tags,
            @Valid List<ModuleRequest> modules) {
    }

    /** categoryId / teacherId необязательны: null = не менять. */
    public record UpdateCourse(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 5000) String description,
            Long categoryId,
            Long teacherId,
            @Size(max = 50) String duration,
            LocalDate startDate) {
    }

    public record CourseSummary(Long id, String title, String category, String teacher,
                                String duration, LocalDate startDate) {
    }

    public record LessonView(Long id, String title, String content, String videoUrl) {
    }

    public record ModuleView(Long id, String title, Integer orderIndex, String description,
                             List<LessonView> lessons, Long quizId) {
    }

    public record CourseDetails(Long id, String title, String description, String category, String teacher,
                                String duration, LocalDate startDate, List<String> tags,
                                List<ModuleView> modules) {
    }

    public record EnrollmentView(Long id, Long studentId, String studentName, Long courseId, String courseTitle,
                                 LocalDate enrollDate, String status, String certificateNumber) {
    }

    public record ReviewRequest(
            @NotNull Long studentId,
            @Min(1) @Max(5) int rating,
            @Size(max = 2000) String comment) {
    }

    public record ReviewView(Long id, Long studentId, String studentName, int rating, String comment,
                             LocalDateTime createdAt) {
    }

    public record AnnouncementRequest(
            @NotNull Long authorId,
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 5000) String body) {
    }

    public record AnnouncementView(Long id, Long authorId, String authorName, String title, String body,
                                   LocalDateTime createdAt) {
    }
}
