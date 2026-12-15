package com.spring.app.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.spring.app.AbstractIntegrationTest;
import com.spring.app.model.Post;

/**
 * Интеграционные тесты репозитория постов на встроенной БД H2.
 */
class PostRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @Test
    void savesAndFindsPost() {
        Post saved = postRepository.save(Post.builder().title("Заголовок").text("Текст").build());

        assertThat(saved.getId()).isNotNull();
        Optional<Post> found = postRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Заголовок");
        assertThat(found.get().getLikesCount()).isZero();
    }

    @Test
    void savesAndLoadsTags() {
        Post saved = postRepository.save(Post.builder().title("С тегами").text("Текст").build());
        postRepository.saveTags(saved.getId(), Set.of("java", "spring"));

        Optional<Post> found = postRepository.findPostById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTags()).containsExactlyInAnyOrder("java", "spring");
    }

    @Test
    void saveTagsReplacesExistingTags() {
        Post saved = postRepository.save(Post.builder().title("С тегами").text("Текст").build());
        postRepository.saveTags(saved.getId(), Set.of("java", "spring"));
        postRepository.saveTags(saved.getId(), Set.of("kotlin"));

        Optional<Post> found = postRepository.findPostById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTags()).containsExactly("kotlin");
    }

    @Test
    void incrementLikesIncreasesAndReturnsNewValue() {
        Post saved = postRepository.save(Post.builder().title("Лайки").text("Текст").build());

        Optional<Integer> first = postRepository.incrementLikes(saved.getId());
        Optional<Integer> second = postRepository.incrementLikes(saved.getId());

        assertThat(first).contains(1);
        assertThat(second).contains(2);
    }

    @Test
    void incrementLikesReturnsEmptyWhenPostMissing() {
        assertThat(postRepository.incrementLikes(9999L)).isEmpty();
    }

    @Test
    void searchFiltersByTitleSubstring() {
        savePost("Поездка на Фудзияму", "текст", Set.of());
        savePost("Другая история", "текст", Set.of());

        List<Post> result = postRepository.search("Фудзи", 1, 10);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Поездка на Фудзияму");
    }

    @Test
    void searchFiltersByTagsWithAndSemantics() {
        savePost("Пост 1", "текст", Set.of("java", "spring"));
        savePost("Пост 2", "текст", Set.of("java"));
        savePost("Пост 3", "текст", Set.of("spring"));

        List<Post> result = postRepository.search("#java #spring", 1, 10);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Пост 1");
    }

    @Test
    void searchCombinesTitleAndTags() {
        savePost("Фудзияма", "текст", Set.of("java"));
        savePost("Фудзияма", "текст", Set.of("kotlin"));
        savePost("Другое", "текст", Set.of("java"));

        List<Post> result = postRepository.search("фудзияма #java", 1, 10);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTags()).containsExactly("java");
    }

    @Test
    void searchPaginatesResults() {
        for (int i = 1; i <= 5; i++) {
            savePost("Пост " + i, "текст", Set.of());
        }

        List<Post> firstPage = postRepository.search("", 1, 2);
        List<Post> secondPage = postRepository.search("", 2, 2);

        assertThat(firstPage).hasSize(2);
        assertThat(secondPage).hasSize(2);
        assertThat(firstPage.get(0).getId()).isNotEqualTo(secondPage.get(0).getId());
    }

    @Test
    void searchTreatsLikeWildcardsAsLiteralText() {
        savePost("Скидка 50% сегодня", "текст", Set.of());
        savePost("Обычный пост", "текст", Set.of());

        List<Post> byPercent = postRepository.search("50%", 1, 10);
        assertThat(byPercent).hasSize(1);
        assertThat(byPercent.get(0).getTitle()).isEqualTo("Скидка 50% сегодня");

        List<Post> byUnderscore = postRepository.search("_", 1, 10);
        assertThat(byUnderscore).isEmpty();

        assertThat(postRepository.countBySearch("%")).isEqualTo(1);
    }

    @Test
    void countBySearchCountsMatchingPosts() {
        savePost("Фудзияма один", "текст", Set.of("java"));
        savePost("Фудзияма два", "текст", Set.of("java"));
        savePost("Другое", "текст", Set.of("kotlin"));

        assertThat(postRepository.countBySearch("Фудзи")).isEqualTo(2);
        assertThat(postRepository.countBySearch("#java")).isEqualTo(2);
        assertThat(postRepository.countBySearch("")).isEqualTo(3);
    }

    @Test
    void findPostByIdReturnsCommentsCount() {
        Post saved = postRepository.save(Post.builder().title("С комментариями").text("Текст").build());
        jdbcTemplate.update("INSERT INTO comments (text, post_id) VALUES (?, ?)", "Комментарий", saved.getId());

        Optional<Post> found = postRepository.findPostById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getCommentsCount()).isEqualTo(1);
    }

    @Test
    void deletePostCascadesToTagsCommentsAndImage() {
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

    private Post savePost(String title, String text, Set<String> tags) {
        Post saved = postRepository.save(Post.builder().title(title).text(text).build());
        if (!tags.isEmpty()) {
            postRepository.saveTags(saved.getId(), tags);
        }
        return saved;
    }
}
