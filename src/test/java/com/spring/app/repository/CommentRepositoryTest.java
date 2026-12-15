package com.spring.app.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.spring.app.AbstractIntegrationTest;
import com.spring.app.model.Comment;
import com.spring.app.model.Post;

/**
 * Интеграционные тесты репозитория комментариев на встроенной БД H2.
 */
class CommentRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Test
    void savesAndFindsComment() {
        Long postId = createPost("Пост");

        Comment saved = commentRepository.save(Comment.builder().text("Комментарий").postId(postId).build());

        assertThat(saved.getId()).isNotNull();
        Optional<Comment> found = commentRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getText()).isEqualTo("Комментарий");
        assertThat(found.get().getPostId()).isEqualTo(postId);
    }

    @Test
    void findByPostIdOrderByIdAscReturnsOrderedComments() {
        Long postId = createPost("Пост");
        Comment first = commentRepository.save(Comment.builder().text("Первый").postId(postId).build());
        Comment second = commentRepository.save(Comment.builder().text("Второй").postId(postId).build());

        List<Comment> comments = commentRepository.findByPostIdOrderByIdAsc(postId);

        assertThat(comments).extracting(Comment::getId).containsExactly(first.getId(), second.getId());
    }

    @Test
    void findByPostIdReturnsOnlyCommentsOfThatPost() {
        Long firstPostId = createPost("Пост 1");
        Long secondPostId = createPost("Пост 2");
        commentRepository.save(Comment.builder().text("К первому").postId(firstPostId).build());
        commentRepository.save(Comment.builder().text("Ко второму").postId(secondPostId).build());

        List<Comment> comments = commentRepository.findByPostIdOrderByIdAsc(firstPostId);

        assertThat(comments).hasSize(1);
        assertThat(comments.get(0).getText()).isEqualTo("К первому");
    }

    @Test
    void findByIdAndPostIdReturnsCommentOnlyForMatchingPost() {
        Long firstPostId = createPost("Пост 1");
        Long secondPostId = createPost("Пост 2");
        Comment comment = commentRepository.save(Comment.builder().text("Текст").postId(firstPostId).build());

        assertThat(commentRepository.findByIdAndPostId(comment.getId(), firstPostId)).isPresent();
        assertThat(commentRepository.findByIdAndPostId(comment.getId(), secondPostId)).isEmpty();
    }

    @Test
    void countByPostIdCountsComments() {
        Long postId = createPost("Пост");
        commentRepository.save(Comment.builder().text("Раз").postId(postId).build());
        commentRepository.save(Comment.builder().text("Два").postId(postId).build());

        assertThat(commentRepository.countByPostId(postId)).isEqualTo(2);
    }

    @Test
    void deleteByPostIdRemovesAllCommentsOfPost() {
        Long postId = createPost("Пост");
        commentRepository.save(Comment.builder().text("Раз").postId(postId).build());
        commentRepository.save(Comment.builder().text("Два").postId(postId).build());

        commentRepository.deleteByPostId(postId);

        assertThat(commentRepository.findByPostIdOrderByIdAsc(postId)).isEmpty();
    }

    private Long createPost(String title) {
        return postRepository.save(Post.builder().title(title).text("Текст").build()).getId();
    }
}
