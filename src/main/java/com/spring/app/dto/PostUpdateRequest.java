package com.spring.app.dto;

import java.util.Set;

/**
 * Запрос на редактирование поста.
 *
 * @param id    идентификатор поста
 * @param title название поста
 * @param text  текст поста в формате Markdown
 * @param tags  список тегов поста
 */
public record PostUpdateRequest(Long id, String title, String text, Set<String> tags) {
}
