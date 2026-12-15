package com.spring.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.spring.app.config.PostgresTestConfig;

/**
 * Базовый класс интеграционных тестов на реальном PostgreSQL.
 *
 * <p>Использует боевую конфигурацию доступа к БД ({@link PostgresTestConfig}).
 * Тесты помечены тегом {@code postgres} и по умолчанию исключены из быстрого
 * прогона; запускаются профилем Maven {@code -Ppostgres} при поднятом PostgreSQL.
 *
 * <p>В отличие от H2-тестов, эти тесты выполняются без транзакционного отката
 * (чтобы проверять реальные коммиты, каскады и конкурентный доступ), поэтому
 * таблицы очищаются перед каждым тестом.
 */
@SpringJUnitConfig(PostgresTestConfig.class)
@Tag("postgres")
public abstract class AbstractPostgresIntegrationTest {

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    /**
     * Очищает таблицы перед каждым тестом, чтобы обеспечить изоляцию данных.
     */
    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE post_images, comments, post_tags, posts RESTART IDENTITY CASCADE");
    }
}
