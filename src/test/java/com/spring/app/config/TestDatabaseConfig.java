package com.spring.app.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Конфигурация источника данных для тестов на встроенной БД H2 (in-memory).
 *
 * <p>Использует H2 в режиме совместимости с PostgreSQL. Схема создаётся
 * из {@code schema.sql} (H2-версия из каталога тестовых ресурсов).
 */
@Configuration
public class TestDatabaseConfig {

    private static final String H2_URL =
            "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=PostgreSQL;"
                    + "DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE";

    private static final String H2_DRIVER = "org.h2.Driver";

    /**
     * Источник данных H2 (in-memory).
     *
     * @return источник данных
     */
    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(H2_DRIVER);
        dataSource.setUrl(H2_URL);
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        return dataSource;
    }

    /**
     * Шаблон JDBC — требуется Spring Data JDBC.
     *
     * @param dataSource источник данных
     * @return шаблон JDBC
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /**
     * Шаблон JDBC с именованными параметрами — используется кастомными фрагментами репозиториев.
     *
     * @param dataSource источник данных
     * @return шаблон JDBC с именованными параметрами
     */
    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate(DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }

    /**
     * Менеджер транзакций на основе источника данных.
     *
     * @param dataSource источник данных
     * @return менеджер транзакций
     */
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    /**
     * Инициализация схемы H2 при старте тестового контекста.
     *
     * @param dataSource источник данных
     * @return инициализатор схемы
     */
    @Bean
    public DataSourceInitializer dataSourceInitializer(DataSource dataSource) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("schema.sql"));

        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);
        initializer.setDatabasePopulator(populator);
        return initializer;
    }
}
