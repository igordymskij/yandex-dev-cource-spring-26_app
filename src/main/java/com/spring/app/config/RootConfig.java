package com.spring.app.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Корневая конфигурация приложения.
 *
 * <p>Поднимает сервисный слой и репозитории Spring Data JDBC,
 * включает управление транзакциями и подключает конфигурацию БД.
 *
 * <p>Наследует {@link AbstractJdbcConfiguration}, который предоставляет
 * инфраструктурные бины Spring Data JDBC (контекст маппинга, конвертер и др.).
 */
@Configuration
@EnableTransactionManagement
@ComponentScan({"com.spring.app.service", "com.spring.app.repository"})
@EnableJdbcRepositories(basePackages = "com.spring.app.repository")
@Import(DatabaseConfig.class)
public class RootConfig extends AbstractJdbcConfiguration {
}
