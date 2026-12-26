package com.example.lms;

import com.example.lms.dto.CourseDtos.*;
import com.example.lms.entity.Role;
import com.example.lms.exception.BusinessException;
import com.example.lms.exception.ConflictException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.repository.CourseModuleRepository;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.LessonRepository;
import com.example.lms.repository.TagRepository;
import com.example.lms.service.CourseService;
import com.example.lms.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CourseCrudTest extends IntegrationTestBase {

    @Autowired CourseService courseService;
    @Autowired EnrollmentService enrollmentService;
    @Autowired CourseRepository courseRepository;
    @Autowired CourseModuleRepository moduleRepository;
    @Autowired LessonRepository lessonRepository;
    @Autowired TagRepository tagRepository;

    @Test
    void create_cascadesModulesLessonsAndTags() {
        CourseDetails course = fx.course();
        flushAndClear();

        CourseDetails loaded = courseService.get(course.id());
        assertEquals(2, loaded.modules().size());
        assertEquals(2, loaded.modules().get(0).lessons().size());
        assertEquals(List.of("java", "orm"), loaded.tags());
        assertTrue(tagRepository.findByName("java").isPresent());
    }

    @Test
    void create_withNonTeacher_isRejected() {
        var student = fx.student();
        var category = fx.category();
        var request = new CreateCourse("T", null, category.id(), student.id(), null, null, null, null);
        assertThrows(BusinessException.class, () -> courseService.create(request));
    }

    @Test
    void get_unknownCourse_throwsNotFound() {
        assertThrows(NotFoundException.class, () -> courseService.get(-1L));
    }

    @Test
    void update_changesFieldsAndTeacher() {
        CourseDetails course = fx.course();
        var newTeacher = fx.teacher();
        courseService.update(course.id(), new UpdateCourse("New title", "new desc", null,
                newTeacher.id(), "8 weeks", LocalDate.now()));
        flushAndClear();

        CourseDetails loaded = courseService.get(course.id());
        assertEquals("New title", loaded.title());
        assertEquals(newTeacher.name(), loaded.teacher());
        assertEquals("8 weeks", loaded.duration());
    }

    @Test
    void addModuleAndLesson_extendsStructure() {
        CourseDetails course = fx.course();
        ModuleView module = courseService.addModule(course.id(), new ModuleRequest("M3", null, null, null));
        courseService.addLesson(module.id(), new LessonRequest("L4", "text", null));
        flushAndClear();

        CourseDetails loaded = courseService.get(course.id());
        assertEquals(3, loaded.modules().size());
        assertEquals(3, loaded.modules().get(2).orderIndex());
        assertEquals(1, loaded.modules().get(2).lessons().size());
    }

    @Test
    void delete_cascadesToModulesAndLessons() {
        CourseDetails course = fx.course();
        flushAndClear();
        long modules = moduleRepository.count();
        long lessons = lessonRepository.count();

        courseService.delete(course.id());
        flushAndClear();

        assertTrue(courseRepository.findById(course.id()).isEmpty());
        assertEquals(modules - 2, moduleRepository.count());
        assertEquals(lessons - 3, lessonRepository.count());
        assertTrue(tagRepository.findByName("java").isPresent(), "tags must survive course deletion");
    }

    @Test
    void delete_isBlockedWhenStudentsAreEnrolled() {
        CourseDetails course = fx.course();
        enrollmentService.enroll(course.id(), fx.student().id());
        flushAndClear();

        assertThrows(ConflictException.class, () -> courseService.delete(course.id()));
    }

    @Test
    void teacherOfCourse_cannotBeAStudentRole() {
        assertEquals(Role.TEACHER, fx.teacher().role());
    }
}
