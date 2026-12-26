package com.example.lms.service;

import com.example.lms.dto.CourseDtos.EnrollmentView;
import com.example.lms.entity.*;
import com.example.lms.exception.ConflictException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final Lookup lookup;

    @Transactional
    public EnrollmentView enroll(Long courseId, Long studentId) {
        Course course = findCourse(courseId);
        User student = lookup.student(studentId);
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new ConflictException("Student " + studentId + " is already enrolled in course " + courseId);
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollDate(LocalDate.now());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollmentRepository.save(enrollment);
        log.info("Student {} enrolled in course {}", studentId, courseId);
        return toView(enrollment);
    }

    @Transactional
    public void unenroll(Long courseId, Long studentId) {
        Enrollment enrollment = find(courseId, studentId);
        enrollmentRepository.delete(enrollment);
        log.info("Student {} left course {}", studentId, courseId);
    }

    /** Завершает курс и выдаёт сертификат (1-1 с записью). */
    @Transactional
    public EnrollmentView complete(Long courseId, Long studentId) {
        Enrollment enrollment = find(courseId, studentId);
        enrollment.setStatus(EnrollmentStatus.COMPLETED);
        if (enrollment.getCertificate() == null) {
            Certificate certificate = new Certificate();
            certificate.setEnrollment(enrollment);
            certificate.setNumber("CERT-" + UUID.randomUUID());
            certificate.setIssuedAt(LocalDate.now());
            enrollment.setCertificate(certificate);
        }
        enrollmentRepository.flush();
        log.info("Course {} completed by student {}", courseId, studentId);
        return toView(enrollment);
    }

    public List<EnrollmentView> studentsOfCourse(Long courseId) {
        findCourse(courseId);
        return enrollmentRepository.findByCourseId(courseId).stream().map(this::toView).toList();
    }

    public List<EnrollmentView> coursesOfStudent(Long studentId) {
        lookup.user(studentId);
        return enrollmentRepository.findByStudentId(studentId).stream().map(this::toView).toList();
    }

    private Enrollment find(Long courseId, Long studentId) {
        return enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new NotFoundException("Enrollment",
                        "student=" + studentId + ", course=" + courseId));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id).orElseThrow(() -> new NotFoundException("Course", id));
    }

    private EnrollmentView toView(Enrollment e) {
        Certificate cert = e.getCertificate();
        return new EnrollmentView(e.getId(), e.getStudent().getId(), e.getStudent().getName(),
                e.getCourse().getId(), e.getCourse().getTitle(), e.getEnrollDate(), e.getStatus().name(),
                cert == null ? null : cert.getNumber());
    }
}
