package com.example.lms.web;

import com.example.lms.dto.CourseDtos.*;
import com.example.lms.service.AnnouncementService;
import com.example.lms.service.EnrollmentService;
import com.example.lms.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Всё, что связано со студентами курса: записи, отзывы, объявления. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final ReviewService reviewService;
    private final AnnouncementService announcementService;

    @PostMapping("/courses/{id}/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentView enroll(@PathVariable Long id, @RequestParam("user") Long userId) {
        return enrollmentService.enroll(id, userId);
    }

    @DeleteMapping("/courses/{id}/enroll")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long id, @RequestParam("user") Long userId) {
        enrollmentService.unenroll(id, userId);
    }

    @PostMapping("/courses/{id}/complete")
    public EnrollmentView complete(@PathVariable Long id, @RequestParam("user") Long userId) {
        return enrollmentService.complete(id, userId);
    }

    @GetMapping("/courses/{id}/students")
    public List<EnrollmentView> students(@PathVariable Long id) {
        return enrollmentService.studentsOfCourse(id);
    }

    @PostMapping("/courses/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewView addReview(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
        return reviewService.add(id, request);
    }

    @GetMapping("/courses/{id}/reviews")
    public List<ReviewView> reviews(@PathVariable Long id) {
        return reviewService.list(id);
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable Long id) {
        reviewService.delete(id);
    }

    @PostMapping("/courses/{id}/announcements")
    @ResponseStatus(HttpStatus.CREATED)
    public AnnouncementView addAnnouncement(@PathVariable Long id, @Valid @RequestBody AnnouncementRequest request) {
        return announcementService.add(id, request);
    }

    @GetMapping("/courses/{id}/announcements")
    public List<AnnouncementView> announcements(@PathVariable Long id) {
        return announcementService.list(id);
    }
}
