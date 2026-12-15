package com.spring.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import org.springframework.web.multipart.MultipartResolver;

/**
 * Конфигурация web-слоя (Spring MVC).
 *
 * <p>Регистрирует контроллеры, настраивает CORS для фронтенда и multipart-обработку
 * (загрузку картинок постов).
 */
@Configuration
@EnableWebMvc
@ComponentScan("com.spring.app.controller")
public class WebConfig implements WebMvcConfigurer {

    /**
     * Настраивает CORS: фронтенд обращается к бэкенду с другого origin.
     *
     * <p>Учитываются оба варианта origin фронтенда: с явным портом 80
     * ({@code http://localhost:80}) и без него ({@code http://localhost}),
     * так как браузер опускает порт по умолчанию.
     *
     * @param registry реестр настроек CORS
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost", "http://localhost:80")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }

    /**
     * Регистрирует multipart-резолвер на основе сервлетного API
     * (нужен для загрузки картинок постов).
     *
     * @return стандартный сервлетный multipart-резолвер
     */
    @Bean
    public MultipartResolver multipartResolver() {
        return new StandardServletMultipartResolver();
    }
}
