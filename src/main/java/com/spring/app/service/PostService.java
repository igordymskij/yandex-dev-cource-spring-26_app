package com.spring.app.service;

import com.spring.app.dto.PostCreateRequest;
import com.spring.app.dto.PostPageResponse;
import com.spring.app.dto.PostResponse;
import com.spring.app.dto.PostUpdateRequest;

/**
 * Сервис работы с постами.
 */
public interface PostService {

    /**
     * Возвращает страницу постов с учётом поиска.
     *
     * @param search     строка поиска
     * @param pageNumber номер страницы (с 1)
     * @param pageSize   число постов на странице
     * @return страница постов с данными пагинации
     */
    PostPageResponse getPosts(String search, int pageNumber, int pageSize);

    /**
     * Возвращает пост по идентификатору.
     *
     * @param id идентификатор поста
     * @return данные поста
     */
    PostResponse getPost(Long id);

    /**
     * Создаёт пост.
     *
     * @param request данные нового поста
     * @return созданный пост
     */
    PostResponse createPost(PostCreateRequest request);

    /**
     * Редактирует пост.
     *
     * @param id      идентификатор поста
     * @param request новые данные поста
     * @return обновлённый пост
     */
    PostResponse updatePost(Long id, PostUpdateRequest request);

    /**
     * Удаляет пост вместе с комментариями, тегами и картинкой.
     *
     * @param id идентификатор поста
     */
    void deletePost(Long id);

    /**
     * Увеличивает число лайков поста на единицу.
     *
     * @param id идентификатор поста
     * @return новое число лайков
     */
    int incrementLikes(Long id);

    /**
     * Обновляет картинку поста.
     *
     * @param id    идентификатор поста
     * @param image байты изображения
     */
    void updateImage(Long id, byte[] image);

    /**
     * Возвращает картинку поста.
     *
     * @param id идентификатор поста
     * @return байты изображения
     */
    byte[] getImage(Long id);
}
