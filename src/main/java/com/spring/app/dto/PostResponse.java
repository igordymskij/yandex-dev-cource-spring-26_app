package com.spring.app.dto;

import java.util.Set;

/**
 * Ответ с данными поста (страница поста).
 * Текст поста не обрезается.
 *
 * @param id            идентификатор поста
 * @param title         название поста
 * @param text          текст поста в формате Markdown
 * @param tags          список тегов
 * @param likesCount    число лайков
 * @param commentsCount число комментариев
 */
public record PostResponse(Long id, String title, String text, Set<String> tags,
                           int likesCount, int commentsCount) {
}
