package com.example.lms;

import com.example.lms.dto.CourseDtos.CourseDetails;
import com.example.lms.entity.Course;
import com.example.lms.repository.CourseRepository;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Намеренно БЕЗ @Transactional: после repository.findById() сессия закрыта,
 * поэтому обращение к ленивым связям даёт LazyInitializationException.
 */
@SpringBootTest
@ActiveProfiles("test")
class LazyLoadingTest {

    @Autowired Fixtures fx;
    @Autowired CourseRepository courseRepository;

    @Test
    void lazyCollection_outsideTransaction_throws() {
        CourseDetails created = fx.course();

        Course course = courseRepository.findById(created.id()).orElseThrow();

        assertThrows(LazyInitializationException.class, () -> course.getModules().size());
    }

    @Test
    void lazyManyToOne_outsideTransaction_throws() {
        CourseDetails created = fx.course();

        Course course = courseRepository.findById(created.id()).orElseThrow();

        assertThrows(LazyInitializationException.class, () -> course.getCategory().getName());
    }

    @Test
    void entityGraph_loadsAssociationsEagerlyForThisQuery() {
        CourseDetails created = fx.course();

        Course course = courseRepository.findDetailsById(created.id()).orElseThrow();

        assertEquals(2, course.getModules().size());
        assertEquals(created.category(), course.getCategory().getName());
        // уроки в графе не заявлены, поэтому они по-прежнему ленивые
        assertThrows(LazyInitializationException.class, () -> course.getModules().get(0).getLessons().size());
    }
}
