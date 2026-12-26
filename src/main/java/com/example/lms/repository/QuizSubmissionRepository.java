package com.example.lms.repository;

import com.example.lms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    @EntityGraph(attributePaths = {"quiz", "student"})
    List<QuizSubmission> findByQuizId(Long quizId);

    @EntityGraph(attributePaths = {"quiz", "student"})
    List<QuizSubmission> findByStudentId(Long studentId);
}
