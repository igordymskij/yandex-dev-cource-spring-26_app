package com.spring.app.dto;

import java.util.Set;

/**
 * Элемент ленты постов. Текст поста обрезается до 128 символов.
 *
 * @param id            идентификатор поста
 * @param title         название поста
 * @param text          текст поста (обрезанный)
 * @param tags          список тегов
 * @param likesCount    число лайков
 * @param commentsCount число комментариев
 */
public record PostListItemResponse(Long id, String title, String text, Set<String> tags,
                                   int likesCount, int commentsCount) {
}
