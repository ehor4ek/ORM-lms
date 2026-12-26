package com.example.lms;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/** Каждый тест идёт в транзакции, которая откатывается в конце. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public abstract class IntegrationTestBase {

    @Autowired
    protected Fixtures fx;

    @PersistenceContext
    protected EntityManager em;

    protected void flushAndClear() {
        em.flush();
        em.clear();
    }
}
