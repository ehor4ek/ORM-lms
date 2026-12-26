package com.example.lms.service;

import com.example.lms.dto.CourseDtos.AnnouncementRequest;
import com.example.lms.dto.CourseDtos.AnnouncementView;
import com.example.lms.entity.Announcement;
import com.example.lms.entity.Course;
import com.example.lms.entity.User;
import com.example.lms.exception.BusinessException;
import com.example.lms.exception.NotFoundException;
import com.example.lms.repository.AnnouncementRepository;
import com.example.lms.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final CourseRepository courseRepository;
    private final Lookup lookup;

    @Transactional
    public AnnouncementView add(Long courseId, AnnouncementRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course", courseId));
        User author = lookup.teacher(request.authorId());
        if (!course.getTeacher().getId().equals(author.getId())) {
            throw new BusinessException("Only the course teacher can post announcements");
        }
        Announcement a = new Announcement();
        a.setCourse(course);
        a.setAuthor(author);
        a.setTitle(request.title());
        a.setBody(request.body());
        a.setCreatedAt(LocalDateTime.now());
        announcementRepository.save(a);
        log.info("Announcement added: id={}, course={}", a.getId(), courseId);
        return toView(a);
    }

    public List<AnnouncementView> list(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new NotFoundException("Course", courseId);
        }
        return announcementRepository.findByCourseIdOrderByCreatedAtDesc(courseId).stream().map(this::toView).toList();
    }

    private AnnouncementView toView(Announcement a) {
        return new AnnouncementView(a.getId(), a.getAuthor().getId(), a.getAuthor().getName(), a.getTitle(),
                a.getBody(), a.getCreatedAt());
    }
}
