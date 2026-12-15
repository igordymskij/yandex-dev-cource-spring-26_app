package com.spring.app.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.spring.app.model.Post;

/**
 * Кастомный фрагмент репозитория постов.
 *
 * <p>Содержит операции, которые не покрываются стандартным {@code CrudRepository}:
 * поиск с пагинацией, работа с тегами (хранятся в отдельной таблице) и атомарный инкремент лайков.
 */
public interface PostRepositoryCustom {

    /**
     * Возвращает страницу постов, отфильтрованных по строке поиска.
     * Посты дополняются тегами и числом комментариев.
     *
     * @param search     строка поиска (подстрока названия и/или теги)
     * @param pageNumber номер страницы (нумерация с 1)
     * @param pageSize   число постов на странице
     * @return список постов страницы
     */
    List<Post> search(String search, int pageNumber, int pageSize);

    /**
     * Возвращает общее число постов, удовлетворяющих строке поиска.
     *
     * @param search строка поиска
     * @return количество подходящих постов
     */
    long countBySearch(String search);

    /**
     * Возвращает пост по идентификатору вместе с тегами и числом комментариев.
     *
     * @param id идентификатор поста
     * @return пост, если найден
     */
    Optional<Post> findPostById(Long id);

    /**
     * Полностью перезаписывает теги поста.
     *
     * @param postId идентификатор поста
     * @param tags   новый набор тегов
     */
    void saveTags(Long postId, Set<String> tags);

    /**
     * Атомарно увеличивает число лайков поста на единицу.
     *
     * <p>Если пост не существует (в том числе удалён параллельно между
     * проверкой и обновлением), возвращает пустой {@code Optional}.
     *
     * @param postId идентификатор поста
     * @return новое число лайков или пустой {@code Optional}, если пост не найден
     */
    Optional<Integer> incrementLikes(Long postId);
}
