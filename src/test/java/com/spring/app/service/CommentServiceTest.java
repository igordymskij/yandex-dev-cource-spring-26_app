package com.spring.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.spring.app.AbstractIntegrationTest;
import com.spring.app.dto.CommentCreateRequest;
import com.spring.app.dto.CommentResponse;
import com.spring.app.dto.CommentUpdateRequest;
import com.spring.app.dto.PostCreateRequest;
import com.spring.app.dto.PostResponse;
import com.spring.app.exception.NotFoundException;

/**
 * Интеграционные тесты сервиса комментариев (сервис ↔ модель) на встроенной БД H2.
 */
class CommentServiceTest extends AbstractIntegrationTest {

    @Autowired
    private CommentService commentService;

    @Autowired
    private PostService postService;

    @Test
    void createCommentReturnsSavedComment() {
        Long postId = createPost();

        CommentResponse response = commentService.createComment(postId,
                new CommentCreateRequest("Первый комментарий", postId));

        assertThat(response.id()).isNotNull();
        assertThat(response.text()).isEqualTo("Первый комментарий");
        assertThat(response.postId()).isEqualTo(postId);
    }

    @Test
    void createCommentThrowsWhenPostNotFound() {
        assertThatThrownBy(() -> commentService.createComment(9999L,
                new CommentCreateRequest("Текст", 9999L)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getCommentsReturnsCommentsOfPost() {
        Long postId = createPost();
        commentService.createComment(postId, new CommentCreateRequest("Первый", postId));
        commentService.createComment(postId, new CommentCreateRequest("Второй", postId));

        List<CommentResponse> comments = commentService.getComments(postId);

        assertThat(comments).hasSize(2);
        assertThat(comments.get(0).text()).isEqualTo("Первый");
        assertThat(comments.get(1).text()).isEqualTo("Второй");
    }

    @Test
    void getCommentReturnsComment() {
        Long postId = createPost();
        CommentResponse created = commentService.createComment(postId,
                new CommentCreateRequest("Текст", postId));

        CommentResponse found = commentService.getComment(postId, created.id());

        assertThat(found.id()).isEqualTo(created.id());
        assertThat(found.text()).isEqualTo("Текст");
    }

    @Test
    void getCommentThrowsWhenBelongsToAnotherPost() {
        Long firstPostId = createPost();
        Long secondPostId = createPost();
        CommentResponse created = commentService.createComment(firstPostId,
                new CommentCreateRequest("Текст", firstPostId));

        assertThatThrownBy(() -> commentService.getComment(secondPostId, created.id()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateCommentChangesText() {
        Long postId = createPost();
        CommentResponse created = commentService.createComment(postId,
                new CommentCreateRequest("Старый", postId));

        CommentResponse updated = commentService.updateComment(postId, created.id(),
                new CommentUpdateRequest(created.id(), "Новый", postId));

        assertThat(updated.text()).isEqualTo("Новый");
    }

    @Test
    void deleteCommentRemovesComment() {
        Long postId = createPost();
        CommentResponse created = commentService.createComment(postId,
                new CommentCreateRequest("Текст", postId));

        commentService.deleteComment(postId, created.id());

        assertThat(commentService.getComments(postId)).isEmpty();
    }

    @Test
    void deleteCommentThrowsWhenNotFound() {
        Long postId = createPost();

        assertThatThrownBy(() -> commentService.deleteComment(postId, 9999L))
                .isInstanceOf(NotFoundException.class);
    }

    private Long createPost() {
        PostResponse post = postService.createPost(new PostCreateRequest("Пост", "Текст", java.util.Set.of()));
        return post.id();
    }
}
