package com.spring.app.dto;

/**
 * Запрос на редактирование комментария.
 *
 * @param id     идентификатор комментария
 * @param text   текст комментария
 * @param postId идентификатор поста
 */
public record CommentUpdateRequest(Long id, String text, Long postId) {
}
