package com.example.lms.repository;

import com.example.lms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @Override
    @EntityGraph(attributePaths = {"category", "teacher"})
    List<Course> findAll();

    @EntityGraph(attributePaths = {"category", "teacher"})
    List<Course> findByCategoryId(Long categoryId);

    /** Курс сразу с категорией, преподавателем и модулями. Уроки и теги догружаются лениво внутри транзакции. */
    @EntityGraph(attributePaths = {"category", "teacher", "modules"})
    @Query("select c from Course c where c.id = :id")
    Optional<Course> findDetailsById(@Param("id") Long id);

    boolean existsByTeacherId(Long teacherId);

    boolean existsByCategoryId(Long categoryId);
}
