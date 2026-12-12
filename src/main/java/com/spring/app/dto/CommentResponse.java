package com.spring.app.dto;

/**
 * Ответ с данными комментария.
 *
 * @param id     идентификатор комментария
 * @param text   текст комментария
 * @param postId идентификатор поста
 */
public record CommentResponse(Long id, String text, Long postId) {
}
