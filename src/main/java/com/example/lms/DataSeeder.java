package com.example.lms;

import com.example.lms.dto.AssignmentDtos.AssignmentRequest;
import com.example.lms.dto.AssignmentDtos.GradeRequest;
import com.example.lms.dto.AssignmentDtos.SubmitRequest;
import com.example.lms.dto.CourseDtos.*;
import com.example.lms.dto.QuizDtos.*;
import com.example.lms.dto.UserDtos.ProfileRequest;
import com.example.lms.dto.UserDtos.UserRequest;
import com.example.lms.entity.QuestionType;
import com.example.lms.entity.Role;
import com.example.lms.repository.UserRepository;
import com.example.lms.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Демо-данные для профиля dev. Запускается только на пустой базе. */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;
    private final CategoryService categoryService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AssignmentService assignmentService;
    private final QuizService quizService;
    private final ReviewService reviewService;
    private final AnnouncementService announcementService;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database is not empty, skipping demo data");
            return;
        }
        var teacher = userService.create(new UserRequest("Анна Петрова", "anna@lms.local", Role.TEACHER));
        var ivan = userService.create(new UserRequest("Иван Сидоров", "ivan@lms.local", Role.STUDENT));
        var maria = userService.create(new UserRequest("Мария Орлова", "maria@lms.local", Role.STUDENT));
        userService.create(new UserRequest("Админ", "admin@lms.local", Role.ADMIN));
        userService.updateProfile(teacher.id(), new ProfileRequest("Преподаю Java и ORM 8 лет", null));

        var programming = categoryService.create(new CategoryRequest("Программирование"));
        categoryService.create(new CategoryRequest("Базы данных"));

        var course = courseService.create(new CreateCourse(
                "Основы Hibernate", "Курс по JPA и Hibernate", programming.id(), teacher.id(),
                "6 недель", LocalDate.now().plusDays(7), Set.of("java", "hibernate", "beginner"),
                List.of(
                        new ModuleRequest("Введение в ORM", 1, "Зачем нужен ORM", List.of(
                                new LessonRequest("Что такое ORM", "Текст урока", null),
                                new LessonRequest("Первая сущность", "Текст урока", null))),
                        new ModuleRequest("Связи и ленивая загрузка", 2, "Fetch, N+1", List.of(
                                new LessonRequest("OneToMany и ManyToOne", "Текст урока", null))))));

        Long lessonId = course.modules().get(0).lessons().get(0).id();
        Long moduleId = course.modules().get(0).id();

        enrollmentService.enroll(course.id(), ivan.id());
        enrollmentService.enroll(course.id(), maria.id());

        var assignment = assignmentService.create(lessonId, new AssignmentRequest(
                "Первая сущность", "Описать сущность User", LocalDateTime.now().plusDays(14), 100));
        var submission = assignmentService.submit(assignment.id(), new SubmitRequest(ivan.id(), "class User {}"));
        assignmentService.grade(submission.id(), new GradeRequest(90, "Хорошо"));

        var quiz = quizService.create(moduleId, new QuizRequest("Тест по ORM", 15, List.of(
                new QuestionRequest("Что такое ORM?", QuestionType.SINGLE_CHOICE, List.of(
                        new OptionRequest("Объектно-реляционное отображение", true),
                        new OptionRequest("Язык запросов", false))),
                new QuestionRequest("Какие связи бывают в JPA?", QuestionType.MULTIPLE_CHOICE, List.of(
                        new OptionRequest("OneToMany", true),
                        new OptionRequest("ManyToMany", true),
                        new OptionRequest("ManyToNothing", false))))));
        Map<Long, Set<Long>> answers = Map.of(
                quiz.questions().get(0).id(), Set.of(quiz.questions().get(0).options().get(0).id()));
        quizService.take(quiz.id(), new TakeQuizRequest(ivan.id(), answers));

        reviewService.add(course.id(), new ReviewRequest(ivan.id(), 5, "Отличный курс"));
        announcementService.add(course.id(), new AnnouncementRequest(teacher.id(), "Старт курса", "Начинаем в понедельник"));
        log.info("Demo data created");
    }
}
