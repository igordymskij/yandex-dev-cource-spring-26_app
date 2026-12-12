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
}
