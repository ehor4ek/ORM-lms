package com.example.lms;

import com.example.lms.dto.CourseDtos.*;
import com.example.lms.dto.UserDtos.UserRequest;
import com.example.lms.dto.UserDtos.UserResponse;
import com.example.lms.entity.Role;
import com.example.lms.service.CategoryService;
import com.example.lms.service.CourseService;
import com.example.lms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Фабрика тестовых данных поверх сервисов. Все имена уникальны. */
@Component
@RequiredArgsConstructor
public class Fixtures {

    private final UserService userService;
    private final CategoryService categoryService;
    private final CourseService courseService;

    public UserResponse teacher() {
        return user(Role.TEACHER);
    }

    public UserResponse student() {
        return user(Role.STUDENT);
    }

    public UserResponse user(Role role) {
        return userService.create(new UserRequest(role.name() + " " + uid(), uid() + "@test.local", role));
    }

    public CategoryResponse category() {
        return categoryService.create(new CategoryRequest("Category " + uid()));
    }

    /** Курс с 2 модулями и 3 уроками (2 + 1). */
    public CourseDetails course(Long teacherId, Long categoryId) {
        return courseService.create(new CreateCourse("Hibernate " + uid(), "desc", categoryId, teacherId,
                "4 weeks", LocalDate.now(), Set.of("java", "orm"),
                List.of(new ModuleRequest("M1", 1, null, List.of(
                                new LessonRequest("L1", "c", null), new LessonRequest("L2", "c", null))),
                        new ModuleRequest("M2", 2, null, List.of(new LessonRequest("L3", "c", null))))));
    }

    public CourseDetails course() {
        return course(teacher().id(), category().id());
    }

    public String uid() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
