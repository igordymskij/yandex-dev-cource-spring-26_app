package com.spring.app.exception;

/**
 * Исключение, сигнализирующее об отсутствии запрошенного ресурса.
 *
 * <p>Используется сервисами, когда пост или комментарий не найден.
 * На уровне web-слоя преобразуется в HTTP-ответ 404.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
