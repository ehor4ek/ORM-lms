package com.example.lms.service;

import com.example.lms.entity.Role;
import com.example.lms.entity.User;
import com.example.lms.exception.BusinessException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.repository.EnrollmentRepository;
import com.example.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Общие проверки и поиск, чтобы не дублировать их в каждом сервисе. */
@Component
@RequiredArgsConstructor
public class Lookup {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public User user(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User", id));
    }

    public User student(Long id) {
        return withRole(user(id), Role.STUDENT);
    }

    public User teacher(Long id) {
        return withRole(user(id), Role.TEACHER);
    }

    public void requireEnrolled(Long studentId, Long courseId) {
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new BusinessException("Student " + studentId + " is not enrolled in course " + courseId);
        }
    }

    private User withRole(User user, Role role) {
        if (user.getRole() != role) {
            throw new BusinessException("User " + user.getId() + " is not a " + role.name().toLowerCase());
        }
        return user;
    }
}
