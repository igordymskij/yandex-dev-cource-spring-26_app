package com.spring.app;

import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.config.TestConfig;

/**
 * Базовый класс интеграционных тестов.
 *
 * <p>Подключает единую тестовую конфигурацию {@link TestConfig}, за счёт чего
 * Spring TestContext Framework переиспользует (кэширует) один и тот же контекст
 * для всех наследующих тест-классов.
 *
 * <p>Каждый тестовый метод выполняется в транзакции, которая откатывается
 * по завершении, обеспечивая изоляцию данных между тестами.
 */
@SpringJUnitConfig(TestConfig.class)
@Transactional
public abstract class AbstractIntegrationTest {
}
