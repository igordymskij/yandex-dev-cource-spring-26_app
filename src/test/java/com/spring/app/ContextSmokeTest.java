package com.spring.app;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Проверяет, что тестовый контекст поднимается и схема H2 создана.
 */
class ContextSmokeTest extends AbstractIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoadsAndSchemaIsInitialized() {
        assertThat(dataSource).isNotNull();

        Integer tables = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES "
                        + "WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME IN ('POSTS','POST_TAGS','COMMENTS','POST_IMAGES')",
                Integer.class);

        assertThat(tables).isEqualTo(4);
    }
}
