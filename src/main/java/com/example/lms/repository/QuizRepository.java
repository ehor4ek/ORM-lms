package com.example.lms.repository;

import com.example.lms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    @Query("select distinct q from Quiz q join fetch q.module left join fetch q.questions where q.id = :id")
    Optional<Quiz> findDetailsById(@Param("id") Long id);

    Optional<Quiz> findByModuleId(Long moduleId);

    boolean existsByModuleId(Long moduleId);
}
