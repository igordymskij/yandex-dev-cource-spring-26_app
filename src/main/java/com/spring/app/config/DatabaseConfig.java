package com.spring.app.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Конфигурация доступа к базе данных.
 *
 * <p>Создаёт источник данных PostgreSQL, шаблоны JDBC, менеджер транзакций
 * и инициализацию схемы БД при старте приложения.
 *
 * <p>Параметры подключения читаются из {@code db.properties}; значения можно
 * переопределить переменными окружения (например, {@code DB_PASSWORD}).
 */
@Configuration
@PropertySource("classpath:db.properties")
public class DatabaseConfig {

    /**
     * Разрешает плейсхолдеры {@code ${...}} в свойствах и аннотациях {@link Value}.
     * Позволяет подставлять значения из {@code db.properties}, переменных окружения
     * и системных свойств (переменные окружения имеют приоритет над дефолтами).
     *
     * @return конфигуратор источников свойств
     */
    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Value("${db.driver}")
    private String driverClassName;

    @Value("${db.url}")
    private String url;

    @Value("${db.username}")
    private String username;

    @Value("${db.password}")
    private String password;

    /**
     * Источник данных PostgreSQL.
     *
     * @return источник данных
     */
    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName(driverClassName);
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        return dataSource;
    }

    /**
     * Шаблон JDBC — требуется Spring Data JDBC ({@code JdbcAggregateTemplate}).
     *
     * @param dataSource источник данных
     * @return шаблон JDBC
     */
    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /**
     * Шаблон JDBC с именованными параметрами — используется кастомным
     * фрагментом {@code PostRepositoryImpl}.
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
     * Инициализация схемы БД при старте приложения.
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
