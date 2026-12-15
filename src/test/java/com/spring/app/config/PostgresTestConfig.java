package com.spring.app.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Тестовая конфигурация для прогона на реальном PostgreSQL.
 *
 * <p>Переиспользует основную {@link DatabaseConfig} (тот же источник данных,
 * менеджер транзакций и инициализацию схемы из {@code schema.sql}), поэтому
 * проверяет именно боевую конфигурацию доступа к БД, а не H2-совместимую.
 *
 * <p>Тесты, использующие эту конфигурацию, помечены тегом {@code postgres}
 * и запускаются отдельным профилем Maven ({@code -Ppostgres}) при поднятом
 * PostgreSQL (см. {@code docker-compose.yml}).
 */
@Configuration
@EnableTransactionManagement
@ComponentScan({"com.spring.app.service", "com.spring.app.repository"})
@EnableJdbcRepositories(basePackages = "com.spring.app.repository")
@Import(DatabaseConfig.class)
public class PostgresTestConfig extends AbstractJdbcConfiguration {
}
