package com.spring.app.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.spring.app.exception.NotFoundException;

/**
 * Глобальный обработчик исключений REST-слоя.
 *
 * <p>Преобразует исключения приложения в HTTP-ответы с телом в формате JSON.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Обрабатывает отсутствие ресурса — возвращает 404.
     *
     * @param exception исключение об отсутствии ресурса
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    /**
     * Обрабатывает некорректные аргументы запроса — возвращает 400.
     *
     * @param exception исключение о некорректном аргументе
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", exception.getMessage()));
    }
}
