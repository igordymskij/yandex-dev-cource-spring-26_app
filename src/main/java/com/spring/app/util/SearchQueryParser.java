package com.spring.app.util;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Разбор строки поиска постов в соответствии с правилами из ТЗ.
 *
 * <p>Правила:
 * <ul>
 *     <li>строка разбивается на слова по пробелам;</li>
 *     <li>пустые слова удаляются;</li>
 *     <li>слова, начинающиеся с {@code #}, считаются тегами;</li>
 *     <li>остальные слова склеиваются через пробел и образуют подстроку поиска по названию.</li>
 * </ul>
 */
public final class SearchQueryParser {

    private static final String TAG_PREFIX = "#";

    private SearchQueryParser() {
        // утилитный класс, экземпляры не создаются
    }

    /**
     * Разбирает строку поиска.
     *
     * @param search исходная строка поиска (может быть {@code null} или пустой)
     * @return результат разбора с подстрокой названия и набором тегов
     */
    public static SearchQuery parse(String search) {
        if (search == null || search.isBlank()) {
            return new SearchQuery("", Set.of());
        }

        Set<String> tags = new LinkedHashSet<>();
        StringBuilder titleBuilder = new StringBuilder();

        for (String word : search.split("\\s+")) {
            if (word.isEmpty()) {
                continue;
            }
            if (word.startsWith(TAG_PREFIX)) {
                String tag = word.substring(TAG_PREFIX.length());
                if (!tag.isEmpty()) {
                    tags.add(tag);
                }
            } else {
                if (titleBuilder.length() > 0) {
                    titleBuilder.append(' ');
                }
                titleBuilder.append(word);
            }
        }

        return new SearchQuery(titleBuilder.toString(), tags);
    }
}
