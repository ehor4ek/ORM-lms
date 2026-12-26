package com.example.lms.service;

import com.example.lms.dto.CourseDtos.ReviewRequest;
import com.example.lms.dto.CourseDtos.ReviewView;
import com.example.lms.entity.Course;
import com.example.lms.entity.CourseReview;
import com.example.lms.entity.User;
import com.example.lms.exception.ConflictException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.CourseReviewRepository;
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
public class ReviewService {

    private final CourseReviewRepository reviewRepository;
    private final CourseRepository courseRepository;
    private final Lookup lookup;

    @Transactional
    public ReviewView add(Long courseId, ReviewRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course", courseId));
        User student = lookup.student(request.studentId());
        lookup.requireEnrolled(student.getId(), courseId);
        if (reviewRepository.existsByCourseIdAndStudentId(courseId, student.getId())) {
            throw new ConflictException("Student " + student.getId() + " already reviewed course " + courseId);
        }
        CourseReview review = new CourseReview();
        review.setCourse(course);
        review.setStudent(student);
        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setCreatedAt(LocalDateTime.now());
        reviewRepository.save(review);
        log.info("Review added: id={}, course={}", review.getId(), courseId);
        return toView(review);
    }

    public List<ReviewView> list(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new NotFoundException("Course", courseId);
        }
        return reviewRepository.findByCourseId(courseId).stream().map(this::toView).toList();
    }

    @Transactional
    public void delete(Long reviewId) {
        CourseReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException("Review", reviewId));
        reviewRepository.delete(review);
    }

    private ReviewView toView(CourseReview r) {
        return new ReviewView(r.getId(), r.getStudent().getId(), r.getStudent().getName(), r.getRating(),
                r.getComment(), r.getCreatedAt());
    }
}
