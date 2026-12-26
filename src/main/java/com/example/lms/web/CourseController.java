package com.example.lms.web;

import com.example.lms.dto.CourseDtos.*;
import com.example.lms.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseDetails create(@Valid @RequestBody CreateCourse request) {
        return courseService.create(request);
    }

    @GetMapping("/courses")
    public List<CourseSummary> list(@RequestParam(required = false) Long categoryId) {
        return courseService.list(categoryId);
    }

    @GetMapping("/courses/{id}")
    public CourseDetails get(@PathVariable Long id) {
        return courseService.get(id);
    }

    @PutMapping("/courses/{id}")
    public CourseDetails update(@PathVariable Long id, @Valid @RequestBody UpdateCourse request) {
        return courseService.update(id, request);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        courseService.delete(id);
    }

    @PostMapping("/courses/{id}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleView addModule(@PathVariable Long id, @Valid @RequestBody ModuleRequest request) {
        return courseService.addModule(id, request);
    }

    @PutMapping("/modules/{id}")
    public ModuleView updateModule(@PathVariable Long id, @Valid @RequestBody ModuleRequest request) {
        return courseService.updateModule(id, request);
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable Long id) {
        courseService.deleteModule(id);
    }

    @PostMapping("/modules/{id}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonView addLesson(@PathVariable Long id, @Valid @RequestBody LessonRequest request) {
        return courseService.addLesson(id, request);
    }

    @PutMapping("/lessons/{id}")
    public LessonView updateLesson(@PathVariable Long id, @Valid @RequestBody LessonRequest request) {
        return courseService.updateLesson(id, request);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable Long id) {
        courseService.deleteLesson(id);
    }
}
