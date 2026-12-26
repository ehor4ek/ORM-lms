package com.example.lms;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchemaTest extends IntegrationTestBase {

    @Autowired
    EntityManagerFactory emf;
    @Autowired
    JdbcTemplate jdbc;

    @Test
    void entityCountIsWithinRequiredRange() {
        int count = emf.getMetamodel().getEntities().size();
        assertTrue(count >= 15 && count <= 20, "entities: " + count);
    }

    @Test
    void manyToManyJoinTableIsCreated() {
        // сам запрос падает, если таблицы course_tag нет; число строк зависит от других тестов
        Integer rows = jdbc.queryForObject("select count(*) from course_tag", Integer.class);
        assertNotNull(rows);
    }

    @Test
    void manyToManyJoinTableHasForeignKeys() {
        Integer fks = jdbc.queryForObject(
                "select count(*) from information_schema.referential_constraints "
                        + "where lower(constraint_name) in "
                        + "(select lower(constraint_name) from information_schema.table_constraints "
                        + "where lower(table_name) = 'course_tag' and constraint_type = 'FOREIGN KEY')",
                Integer.class);
        assertTrue(fks != null && fks >= 2, "course_tag foreign keys: " + fks);
    }
}