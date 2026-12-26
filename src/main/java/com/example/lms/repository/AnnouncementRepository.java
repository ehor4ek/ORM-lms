package com.example.lms.repository;

import com.example.lms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    @EntityGraph(attributePaths = "author")
    List<Announcement> findByCourseIdOrderByCreatedAtDesc(Long courseId);
}
