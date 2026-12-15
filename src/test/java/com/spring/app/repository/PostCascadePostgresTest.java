package com.spring.app.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.spring.app.AbstractPostgresIntegrationTest;
import com.spring.app.model.Post;

/**
 * Проверки схемы и каскадного удаления на реальном PostgreSQL.
 *
 * <p>Эти сценарии не покрываются H2-прогоном: они проверяют боевой
 * {@code schema.sql} и {@code ON DELETE CASCADE} на настоящей СУБД.
 */
class PostCascadePostgresTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private PostRepository postRepository;

    @Test
    void schemaCreatesAllTables() {
        for (String table : new String[]{"posts", "post_tags", "comments", "post_images"}) {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = ?",
                    Integer.class, table);
            assertThat(count).as("таблица %s должна существовать", table).isEqualTo(1);
        }
    }

    @Test
    void deletingPostCascadesToChildren() {
        Post saved = postRepository.save(Post.builder().title("Пост").text("Текст").build());
        Long id = saved.getId();
        postRepository.saveTags(id, Set.of("java"));
        jdbcTemplate.update("INSERT INTO comments (text, post_id) VALUES (?, ?)", "Комментарий", id);
        jdbcTemplate.update("INSERT INTO post_images (post_id, image) VALUES (?, ?)", id, new byte[]{1, 2, 3});

        postRepository.deleteById(id);

        assertThat(countRows("post_tags", id)).isZero();
        assertThat(countRows("comments", id)).isZero();
        assertThat(countRows("post_images", id)).isZero();
    }

    private int countRows(String table, Long postId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE post_id = ?", Integer.class, postId);
        return count == null ? 0 : count;
    }
}
