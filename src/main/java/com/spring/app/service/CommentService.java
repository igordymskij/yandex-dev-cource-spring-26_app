package com.spring.app.service;

import java.util.List;

import com.spring.app.dto.CommentCreateRequest;
import com.spring.app.dto.CommentResponse;
import com.spring.app.dto.CommentUpdateRequest;

/**
 * Сервис работы с комментариями постов.
 */
public interface CommentService {

    /**
     * Возвращает комментарии поста.
     *
     * @param postId идентификатор поста
     * @return список комментариев
     */
    List<CommentResponse> getComments(Long postId);

    /**
     * Возвращает комментарий поста.
     *
     * @param postId    идентификатор поста
     * @param commentId идентификатор комментария
     * @return данные комментария
     */
    CommentResponse getComment(Long postId, Long commentId);

    /**
     * Создаёт комментарий к посту.
     *
     * @param postId  идентификатор поста
     * @param request данные комментария
     * @return созданный комментарий
     */
    CommentResponse createComment(Long postId, CommentCreateRequest request);

    /**
     * Редактирует комментарий поста.
     *
     * @param postId    идентификатор поста
     * @param commentId идентификатор комментария
     * @param request   новые данные комментария
     * @return обновлённый комментарий
     */
    CommentResponse updateComment(Long postId, Long commentId, CommentUpdateRequest request);

    /**
     * Удаляет комментарий поста.
     *
     * @param postId    идентификатор поста
     * @param commentId идентификатор комментария
     */
    void deleteComment(Long postId, Long commentId);
}
