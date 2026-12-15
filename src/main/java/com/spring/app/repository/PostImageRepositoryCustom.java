package com.spring.app.repository;

import com.spring.app.model.PostImage;

/**
 * Кастомный фрагмент репозитория картинок постов.
 *
 * <p>Стандартный {@code save} не подходит: идентификатор картинки задаётся вручную
 * (совпадает с id поста), поэтому Spring Data JDBC не может отличить вставку от обновления.
 */
public interface PostImageRepositoryCustom {

    /**
     * Создаёт или обновляет картинку поста (upsert).
     *
     * @param postImage картинка поста
     */
    void upsert(PostImage postImage);
}
