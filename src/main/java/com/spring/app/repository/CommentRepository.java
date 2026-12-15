package com.spring.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import com.spring.app.model.Comment;

/**
 * Репозиторий комментариев.
 *
 * <p>Помимо стандартных операций {@code CrudRepository} предоставляет выборку
 * комментариев по посту и подсчёт их числа.
 */
public interface CommentRepository extends CrudRepository<Comment, Long> {

    /**
     * Возвращает комментарии поста в порядке возрастания идентификатора.
     *
     * @param postId идентификатор поста
     * @return список комментариев
     */
    List<Comment> findByPostIdOrderByIdAsc(Long postId);

    /**
     * Возвращает комментарий по его идентификатору и идентификатору поста.
     *
     * @param id     идентификатор комментария
     * @param postId идентификатор поста
     * @return комментарий, если найден
     */
    Optional<Comment> findByIdAndPostId(Long id, Long postId);

    /**
     * Удаляет все комментарии поста.
     *
     * <p>Реализовано явным запросом, так как производный метод удаления
     * в Spring Data JDBC не поддерживает удаление нескольких строк за раз.
     *
     * @param postId идентификатор поста
     */
    @Modifying
    @Query("DELETE FROM comments WHERE post_id = :postId")
    void deleteByPostId(Long postId);

    /**
     * Возвращает число комментариев поста.
     *
     * @param postId идентификатор поста
     * @return количество комментариев
     */
    long countByPostId(Long postId);
}
