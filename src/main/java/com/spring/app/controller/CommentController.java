package com.spring.app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.spring.app.dto.CommentCreateRequest;
import com.spring.app.dto.CommentResponse;
import com.spring.app.dto.CommentUpdateRequest;
import com.spring.app.service.CommentService;

/**
 * REST-контроллер комментариев постов.
 *
 * <p>Все эндпоинты привязаны к конкретному посту (страница поста).
 */
@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * Возвращает комментарии поста.
     *
     * <p>Идентификатор поста принимается строкой, чтобы корректно обрабатывать
     * запросы с невалидным значением (например, {@code undefined} от фронтенда
     * до загрузки поста). В таком случае возвращается пустой список, а не ошибка,
     * так как фронтенд ожидает именно JSON-массив.
     *
     * @param postId идентификатор поста (может быть невалидным)
     * @return список комментариев
     */
    @GetMapping
    public List<CommentResponse> getComments(@PathVariable String postId) {
        Long id = parseIdOrNull(postId);
        return id == null ? List.of() : commentService.getComments(id);
    }

    /**
     * Возвращает комментарий поста.
     *
     * @param postId    идентификатор поста
     * @param commentId идентификатор комментария
     * @return данные комментария
     */
    @GetMapping("/{commentId}")
    public CommentResponse getComment(@PathVariable Long postId, @PathVariable Long commentId) {
        return commentService.getComment(postId, commentId);
    }

    /**
     * Добавляет комментарий к посту.
     *
     * @param postId  идентификатор поста
     * @param request данные комментария
     * @return созданный комментарий
     */
    @PostMapping
    public CommentResponse createComment(@PathVariable Long postId,
                                         @RequestBody CommentCreateRequest request) {
        return commentService.createComment(postId, request);
    }

    /**
     * Редактирует комментарий поста.
     *
     * @param postId    идентификатор поста
     * @param commentId идентификатор комментария
     * @param request   новые данные комментария
     * @return обновлённый комментарий
     */
    @PutMapping("/{commentId}")
    public CommentResponse updateComment(@PathVariable Long postId,
                                         @PathVariable Long commentId,
                                         @RequestBody CommentUpdateRequest request) {
        return commentService.updateComment(postId, commentId, request);
    }

    /**
     * Удаляет комментарий поста.
     *
     * @param postId    идентификатор поста
     * @param commentId идентификатор комментария
     */
    @DeleteMapping("/{commentId}")
    public void deleteComment(@PathVariable Long postId, @PathVariable Long commentId) {
        commentService.deleteComment(postId, commentId);
    }

    /**
     * Разбирает идентификатор поста, возвращая {@code null} для невалидных значений.
     *
     * @param value строковое значение идентификатора
     * @return числовой идентификатор или {@code null}, если значение невалидно
     */
    private Long parseIdOrNull(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
