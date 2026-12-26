package com.example.lms;

import com.example.lms.dto.AssignmentDtos.*;
import com.example.lms.dto.CourseDtos.CourseDetails;
import com.example.lms.entity.SubmissionStatus;
import com.example.lms.exception.BusinessException;
import com.example.lms.exception.ConflictException;
import com.example.lms.repository.SubmissionRepository;
import com.example.lms.service.AssignmentService;
import com.example.lms.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentTest extends IntegrationTestBase {

    @Autowired AssignmentService assignmentService;
    @Autowired EnrollmentService enrollmentService;
    @Autowired SubmissionRepository submissionRepository;

    Long studentId;
    Long assignmentId;

    @BeforeEach
    void setUp() {
        CourseDetails course = fx.course();
        studentId = fx.student().id();
        enrollmentService.enroll(course.id(), studentId);
        Long lessonId = course.modules().get(0).lessons().get(0).id();
        assignmentId = assignmentService.create(lessonId,
                new AssignmentRequest("HW", "desc", LocalDateTime.now().plusDays(7), 100)).id();
    }

    @Test
    void submitThenGrade_fullCycle() {
        SubmissionView sub = assignmentService.submit(assignmentId, new SubmitRequest(studentId, "answer"));
        assertEquals(SubmissionStatus.SUBMITTED, sub.status());
        assertNull(sub.score());

        SubmissionView graded = assignmentService.grade(sub.id(), new GradeRequest(90, "good"));
        flushAndClear();

        assertEquals(SubmissionStatus.GRADED, graded.status());
        assertEquals(90, assignmentService.submissionsOfStudent(studentId).get(0).score());
        assertEquals(1, assignmentService.submissionsOfAssignment(assignmentId).size());
    }

    @Test
    void secondSubmission_isConflict() {
        assignmentService.submit(assignmentId, new SubmitRequest(studentId, "a"));
        assertThrows(ConflictException.class,
                () -> assignmentService.submit(assignmentId, new SubmitRequest(studentId, "b")));
    }

    @Test
    void submit_byStudentNotEnrolled_isRejected() {
        Long other = fx.student().id();
        assertThrows(BusinessException.class,
                () -> assignmentService.submit(assignmentId, new SubmitRequest(other, "a")));
    }

    @Test
    void grade_aboveMaxScore_isRejected() {
        SubmissionView sub = assignmentService.submit(assignmentId, new SubmitRequest(studentId, "a"));
        assertThrows(BusinessException.class, () -> assignmentService.grade(sub.id(), new GradeRequest(101, null)));
    }

    @Test
    void deleteAssignment_cascadesToSubmissions() {
        assignmentService.submit(assignmentId, new SubmitRequest(studentId, "a"));
        flushAndClear();
        long before = submissionRepository.count();

        assignmentService.delete(assignmentId);
        flushAndClear();

        assertEquals(before - 1, submissionRepository.count());
    }
}
