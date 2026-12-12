package com.spring.app.dto;

import java.util.Set;

/**
 * Запрос на создание поста.
 *
 * @param title название поста
 * @param text  текст поста в формате Markdown
 * @param tags  список тегов поста
 */
public record PostCreateRequest(String title, String text, Set<String> tags) {
}
