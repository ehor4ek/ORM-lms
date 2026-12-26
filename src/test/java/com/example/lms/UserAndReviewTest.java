package com.example.lms;

import com.example.lms.dto.CourseDtos.CourseDetails;
import com.example.lms.dto.CourseDtos.ReviewRequest;
import com.example.lms.dto.UserDtos.ProfileRequest;
import com.example.lms.dto.UserDtos.UserRequest;
import com.example.lms.dto.UserDtos.UserResponse;
import com.example.lms.entity.Role;
import com.example.lms.exception.BusinessException;
import com.example.lms.exception.ConflictException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.repository.ProfileRepository;
import com.example.lms.service.EnrollmentService;
import com.example.lms.service.ReviewService;
import com.example.lms.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;

class UserAndReviewTest extends IntegrationTestBase {

    @Autowired UserService userService;
    @Autowired ReviewService reviewService;
    @Autowired EnrollmentService enrollmentService;
    @Autowired ProfileRepository profileRepository;

    @Test
    void duplicateEmail_isConflict() {
        UserResponse u = fx.student();
        assertThrows(ConflictException.class,
                () -> userService.create(new UserRequest("Other", u.email().toUpperCase(), Role.STUDENT)));
    }

    @Test
    void profile_isCreatedAndRemovedWithUser() {
        UserResponse u = fx.student();
        userService.updateProfile(u.id(), new ProfileRequest("bio", "http://img"));
        flushAndClear();
        assertEquals("bio", userService.get(u.id()).bio());
        long profiles = profileRepository.count();

        userService.delete(u.id());
        flushAndClear();

        assertThrows(NotFoundException.class, () -> userService.get(u.id()));
        assertEquals(profiles - 1, profileRepository.count());
    }

    @Test
    void deleteTeacherWithCourses_isBlocked() {
        var teacher = fx.teacher();
        fx.course(teacher.id(), fx.category().id());
        flushAndClear();
        assertThrows(ConflictException.class, () -> userService.delete(teacher.id()));
    }

    @Test
    void review_requiresEnrollmentAndIsUniquePerStudent() {
        CourseDetails course = fx.course();
        var student = fx.student();
        var request = new ReviewRequest(student.id(), 5, "great");
        assertThrows(BusinessException.class, () -> reviewService.add(course.id(), request));

        enrollmentService.enroll(course.id(), student.id());
        reviewService.add(course.id(), request);

        assertEquals(1, reviewService.list(course.id()).size());
        assertThrows(ConflictException.class, () -> reviewService.add(course.id(), request));
    }
}
