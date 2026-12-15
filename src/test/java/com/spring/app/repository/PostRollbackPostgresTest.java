package com.spring.app.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.spring.app.AbstractPostgresIntegrationTest;
import com.spring.app.model.Post;

/**
 * Проверка отката транзакции между сохранением поста и его тегов
 * на реальном PostgreSQL.
 */
class PostRollbackPostgresTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void rollbackRemovesPostAndTagsWhenFailureAfterSave() {
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
            Post saved = postRepository.save(Post.builder().title("Пост").text("Текст").build());
            postRepository.saveTags(saved.getId(), Set.of("java"));
            throw new IllegalStateException("сбой после сохранения поста и тегов");
        })).isInstanceOf(IllegalStateException.class);

        Integer posts = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM posts", Integer.class);
        Integer tags = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM post_tags", Integer.class);

        assertThat(posts).isZero();
        assertThat(tags).isZero();
    }
}
