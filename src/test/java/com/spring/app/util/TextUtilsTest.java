package com.spring.app.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Юнит-тесты утилиты {@link TextUtils}.
 */
class TextUtilsTest {

    @Test
    void truncateReturnsTextUnchangedWhenShorterThanLimit() {
        assertThat(TextUtils.truncate("короткий текст", 128)).isEqualTo("короткий текст");
    }

    @Test
    void truncateReturnsTextUnchangedWhenEqualsLimit() {
        String text = "A".repeat(128);
        assertThat(TextUtils.truncate(text, 128)).isEqualTo(text);
    }

    @Test
    void truncateCutsTextAndAddsEllipsisWhenLongerThanLimit() {
        String text = "A".repeat(200);
        String result = TextUtils.truncate(text, 128);

        assertThat(result).hasSize(129);
        assertThat(result).startsWith("A".repeat(128));
        assertThat(result).endsWith("…");
    }

    @Test
    void truncateHandlesNull() {
        assertThat(TextUtils.truncate(null, 128)).isNull();
    }

    @Test
    void truncateForPreviewUsesPreviewLimit() {
        String text = "B".repeat(130);
        String result = TextUtils.truncateForPreview(text);

        assertThat(result).hasSize(129);
        assertThat(result).endsWith("…");
    }

    @Test
    void truncateDoesNotSplitSurrogatePairAtBoundary() {
        // 127 обычных символов, затем эмодзи (суррогатная пара) на границе среза
        String text = "A".repeat(127) + "\uD83D\uDE00" + "B".repeat(10);
        String result = TextUtils.truncate(text, 128);

        // эмодзи целиком попадает в результат, а не разрезается на половину
        assertThat(result).startsWith("A".repeat(127) + "\uD83D\uDE00");
        assertThat(result.codePointCount(0, result.length())).isEqualTo(129);
        assertThat(result).endsWith("…");
        assertThat(hasUnpairedSurrogate(result)).isFalse();
    }

    @Test
    void truncateCountsEmojiAsSingleCodePoint() {
        String text = "\uD83D\uDE00".repeat(200);
        String result = TextUtils.truncate(text, 10);

        assertThat(result.codePointCount(0, result.length())).isEqualTo(11);
        assertThat(result).endsWith("…");
        assertThat(hasUnpairedSurrogate(result)).isFalse();
    }

    /**
     * Проверяет наличие непарных суррогатов — признака разрезанного символа.
     */
    private static boolean hasUnpairedSurrogate(String value) {
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (Character.isHighSurrogate(ch)) {
                if (i + 1 >= value.length() || !Character.isLowSurrogate(value.charAt(i + 1))) {
                    return true;
                }
                i++;
            } else if (Character.isLowSurrogate(ch)) {
                return true;
            }
        }
        return false;
    }
}
