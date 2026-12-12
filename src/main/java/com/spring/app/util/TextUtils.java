package com.spring.app.util;

/**
 * Утилиты для работы с текстом.
 */
public final class TextUtils {

    /** Максимальная длина текста в ленте постов. */
    public static final int PREVIEW_MAX_LENGTH = 128;

    /** Суффикс, добавляемый к обрезанному тексту. */
    private static final String ELLIPSIS = "…";

    private TextUtils() {
        // утилитный класс, экземпляры не создаются
    }

    /**
     * Обрезает текст до максимальной длины, добавляя многоточие,
     * если текст был длиннее предела.
     *
     * @param text      исходный текст (может быть {@code null})
     * @param maxLength максимальная длина
     * @return обрезанный текст или исходный, если он не превышает предел
     */
    public static String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + ELLIPSIS;
    }

    /**
     * Обрезает текст для превью в ленте постов (до {@link #PREVIEW_MAX_LENGTH} символов).
     *
     * @param text исходный текст
     * @return обрезанный текст
     */
    public static String truncateForPreview(String text) {
        return truncate(text, PREVIEW_MAX_LENGTH);
    }
}
