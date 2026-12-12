package com.spring.app.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Тестовая конфигурация приложения на базе встроенной БД H2 (in-memory).
 *
 * <p>Повторяет структуру основной конфигурации, но использует H2 вместо PostgreSQL.
 * Схема БД создаётся из {@code schema.sql} (в тестах берётся H2-версия из test-resources).
 */
@Configuration
@EnableTransactionManagement
@ComponentScan({"com.spring.app.service", "com.spring.app.repository"})
@EnableJdbcRepositories(basePackages = "com.spring.app.repository")
@Import(TestDatabaseConfig.class)
public class TestConfig extends AbstractJdbcConfiguration {
}
