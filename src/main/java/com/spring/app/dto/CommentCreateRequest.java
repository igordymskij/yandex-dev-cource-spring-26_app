package com.spring.app.dto;

/**
 * Запрос на создание комментария.
 *
 * @param text   текст комментария
 * @param postId идентификатор поста
 */
public record CommentCreateRequest(String text, Long postId) {
}
