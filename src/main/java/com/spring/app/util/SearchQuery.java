package com.spring.app.util;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Результат разбора строки поиска.
 *
 * @param titleSubstring подстрока для поиска по названию поста (может быть пустой)
 * @param tags           набор тегов, по которым фильтруются посты (может быть пустым)
 */
public record SearchQuery(String titleSubstring, Set<String> tags) {

    /**
     * Создаёт объект с неизменяемым набором тегов.
     */
    public SearchQuery {
        tags = Collections.unmodifiableSet(new LinkedHashSet<>(tags));
    }
}
