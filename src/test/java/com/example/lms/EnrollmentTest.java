package com.example.lms;

import com.example.lms.dto.CourseDtos.CourseDetails;
import com.example.lms.dto.CourseDtos.EnrollmentView;
import com.example.lms.exception.BusinessException;
import com.example.lms.exception.ConflictException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentTest extends IntegrationTestBase {

    @Autowired EnrollmentService enrollmentService;

    @Test
    void enroll_createsActiveEnrollment() {
        CourseDetails course = fx.course();
        var student = fx.student();

        EnrollmentView view = enrollmentService.enroll(course.id(), student.id());

        assertEquals("ACTIVE", view.status());
        assertEquals(student.id(), view.studentId());
        assertEquals(course.id(), view.courseId());
    }

    @Test
    void enroll_twice_isConflict() {
        CourseDetails course = fx.course();
        var student = fx.student();
        enrollmentService.enroll(course.id(), student.id());

        assertThrows(ConflictException.class, () -> enrollmentService.enroll(course.id(), student.id()));
    }

    @Test
    void enroll_teacher_isRejected() {
        CourseDetails course = fx.course();
        assertThrows(BusinessException.class, () -> enrollmentService.enroll(course.id(), fx.teacher().id()));
    }

    @Test
    void listsOfStudentsAndCourses() {
        CourseDetails c1 = fx.course();
        CourseDetails c2 = fx.course();
        var s1 = fx.student();
        var s2 = fx.student();
        enrollmentService.enroll(c1.id(), s1.id());
        enrollmentService.enroll(c1.id(), s2.id());
        enrollmentService.enroll(c2.id(), s1.id());
        flushAndClear();

        assertEquals(2, enrollmentService.studentsOfCourse(c1.id()).size());
        List<EnrollmentView> courses = enrollmentService.coursesOfStudent(s1.id());
        assertEquals(2, courses.size());
    }

    @Test
    void unenroll_removesEnrollment() {
        CourseDetails course = fx.course();
        var student = fx.student();
        enrollmentService.enroll(course.id(), student.id());

        enrollmentService.unenroll(course.id(), student.id());
        flushAndClear();

        assertTrue(enrollmentService.studentsOfCourse(course.id()).isEmpty());
        assertThrows(NotFoundException.class, () -> enrollmentService.unenroll(course.id(), student.id()));
    }

    @Test
    void complete_issuesCertificateOnce() {
        CourseDetails course = fx.course();
        var student = fx.student();
        enrollmentService.enroll(course.id(), student.id());

        EnrollmentView first = enrollmentService.complete(course.id(), student.id());
        EnrollmentView second = enrollmentService.complete(course.id(), student.id());

        assertEquals("COMPLETED", first.status());
        assertNotNull(first.certificateNumber());
        assertEquals(first.certificateNumber(), second.certificateNumber());
    }
}
