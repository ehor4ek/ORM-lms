package com.example.lms.service;

import com.example.lms.dto.CourseDtos.*;
import com.example.lms.entity.*;
import com.example.lms.exception.ConflictException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Курсы, модули и уроки. Весь маппинг в DTO делается внутри транзакции,
 * поэтому лениво загружаемые коллекции здесь безопасны (open-in-view выключен).
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final CourseModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final Lookup lookup;

    @Transactional
    public CourseDetails create(CreateCourse request) {
        Course course = new Course();
        course.setTitle(request.title().trim());
        course.setDescription(request.description());
        course.setDuration(request.duration());
        course.setStartDate(request.startDate());
        course.setCategory(findCategory(request.categoryId()));
        course.setTeacher(lookup.teacher(request.teacherId()));
        course.setTags(resolveTags(request.tags()));
        if (request.modules() != null) {
            int index = 0;
            for (ModuleRequest mr : request.modules()) {
                course.addModule(buildModule(mr, ++index));
            }
        }
        courseRepository.save(course);
        log.info("Course created: id={}, modules={}", course.getId(), course.getModules().size());
        return toDetails(course);
    }

    public CourseDetails get(Long id) {
        return toDetails(courseRepository.findDetailsById(id)
                .orElseThrow(() -> new NotFoundException("Course", id)));
    }

    public List<CourseSummary> list(Long categoryId) {
        List<Course> courses = categoryId == null
                ? courseRepository.findAll()
                : courseRepository.findByCategoryId(categoryId);
        return courses.stream().map(this::toSummary).toList();
    }

    @Transactional
    public CourseDetails update(Long id, UpdateCourse request) {
        Course course = courseRepository.findDetailsById(id)
                .orElseThrow(() -> new NotFoundException("Course", id));
        course.setTitle(request.title().trim());
        course.setDescription(request.description());
        course.setDuration(request.duration());
        course.setStartDate(request.startDate());
        if (request.categoryId() != null) {
            course.setCategory(findCategory(request.categoryId()));
        }
        if (request.teacherId() != null) {
            course.setTeacher(lookup.teacher(request.teacherId()));
        }
        log.info("Course updated: id={}", id);
        return toDetails(course);
    }

    /** Модули, уроки, задания и отзывы удаляются каскадом; курс со студентами удалить нельзя. */
    @Transactional
    public void delete(Long id) {
        Course course = courseRepository.findById(id).orElseThrow(() -> new NotFoundException("Course", id));
        if (enrollmentRepository.existsByCourseId(id)) {
            throw new ConflictException("Course " + id + " has enrolled students");
        }
        courseRepository.delete(course);
        log.info("Course deleted: id={}", id);
    }

    @Transactional
    public ModuleView addModule(Long courseId, ModuleRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course", courseId));
        CourseModule module = buildModule(request, course.getModules().size() + 1);
        course.addModule(module);
        moduleRepository.save(module);
        log.info("Module added: id={}, course={}", module.getId(), courseId);
        return toModuleView(module);
    }

    @Transactional
    public ModuleView updateModule(Long moduleId, ModuleRequest request) {
        CourseModule module = findModule(moduleId);
        module.setTitle(request.title().trim());
        module.setDescription(request.description());
        if (request.orderIndex() != null) {
            module.setOrderIndex(request.orderIndex());
        }
        return toModuleView(module);
    }

    @Transactional
    public void deleteModule(Long moduleId) {
        moduleRepository.delete(findModule(moduleId));
    }

    @Transactional
    public LessonView addLesson(Long moduleId, LessonRequest request) {
        CourseModule module = findModule(moduleId);
        Lesson lesson = buildLesson(request);
        module.addLesson(lesson);
        lessonRepository.save(lesson);
        log.info("Lesson added: id={}, module={}", lesson.getId(), moduleId);
        return toLessonView(lesson);
    }

    @Transactional
    public LessonView updateLesson(Long lessonId, LessonRequest request) {
        Lesson lesson = findLesson(lessonId);
        lesson.setTitle(request.title().trim());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());
        return toLessonView(lesson);
    }

    @Transactional
    public void deleteLesson(Long lessonId) {
        lessonRepository.delete(findLesson(lessonId));
    }

    // ---------- helpers ----------

    private Category findCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new NotFoundException("Category", id));
    }

    private CourseModule findModule(Long id) {
        return moduleRepository.findById(id).orElseThrow(() -> new NotFoundException("Module", id));
    }

    private Lesson findLesson(Long id) {
        return lessonRepository.findById(id).orElseThrow(() -> new NotFoundException("Lesson", id));
    }

    private Set<Tag> resolveTags(Set<String> names) {
        Set<Tag> tags = new HashSet<>();
        if (names == null) {
            return tags;
        }
        for (String raw : names) {
            String name = raw.trim().toLowerCase();
            tags.add(tagRepository.findByName(name).orElseGet(() -> tagRepository.save(new Tag(name))));
        }
        return tags;
    }

    private CourseModule buildModule(ModuleRequest request, int defaultIndex) {
        CourseModule module = new CourseModule();
        module.setTitle(request.title().trim());
        module.setDescription(request.description());
        module.setOrderIndex(request.orderIndex() != null ? request.orderIndex() : defaultIndex);
        if (request.lessons() != null) {
            request.lessons().forEach(lr -> module.addLesson(buildLesson(lr)));
        }
        return module;
    }

    private Lesson buildLesson(LessonRequest request) {
        Lesson lesson = new Lesson();
        lesson.setTitle(request.title().trim());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());
        return lesson;
    }

    private CourseSummary toSummary(Course c) {
        return new CourseSummary(c.getId(), c.getTitle(), c.getCategory().getName(),
                c.getTeacher().getName(), c.getDuration(), c.getStartDate());
    }

    private CourseDetails toDetails(Course c) {
        List<String> tags = c.getTags().stream().map(Tag::getName).sorted().toList();
        List<ModuleView> modules = c.getModules().stream()
                .sorted(Comparator.comparing(CourseModule::getOrderIndex,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toModuleView)
                .toList();
        return new CourseDetails(c.getId(), c.getTitle(), c.getDescription(), c.getCategory().getName(),
                c.getTeacher().getName(), c.getDuration(), c.getStartDate(), tags, modules);
    }

    private ModuleView toModuleView(CourseModule m) {
        List<LessonView> lessons = m.getLessons().stream().map(this::toLessonView).toList();
        Long quizId = m.getQuiz() == null ? null : m.getQuiz().getId();
        return new ModuleView(m.getId(), m.getTitle(), m.getOrderIndex(), m.getDescription(), lessons, quizId);
    }

    private LessonView toLessonView(Lesson l) {
        return new LessonView(l.getId(), l.getTitle(), l.getContent(), l.getVideoUrl());
    }
}
