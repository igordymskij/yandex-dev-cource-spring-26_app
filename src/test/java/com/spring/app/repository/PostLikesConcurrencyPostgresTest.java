package com.spring.app.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.spring.app.AbstractPostgresIntegrationTest;
import com.spring.app.model.Post;

/**
 * Проверка атомарности инкремента лайков на реальном PostgreSQL.
 *
 * <p>Множество потоков одновременно увеличивают счётчик одного поста;
 * итоговое значение должно точно совпасть с числом инкрементов.
 */
class PostLikesConcurrencyPostgresTest extends AbstractPostgresIntegrationTest {

    private static final int THREADS = 8;
    private static final int INCREMENTS_PER_THREAD = 25;

    @Autowired
    private PostRepository postRepository;

    @Test
    void concurrentIncrementLikesIsAtomic() throws InterruptedException {
        Post saved = postRepository.save(Post.builder().title("Лайки").text("Текст").build());
        Long id = saved.getId();

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(THREADS);

        for (int t = 0; t < THREADS; t++) {
            executor.submit(() -> {
                try {
                    start.await();
                    for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                        postRepository.incrementLikes(id);
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        assertThat(done.await(30, TimeUnit.SECONDS)).isTrue();
        executor.shutdown();

        Integer likes = jdbcTemplate.queryForObject(
                "SELECT likes_count FROM posts WHERE id = ?", Integer.class, id);
        assertThat(likes).isEqualTo(THREADS * INCREMENTS_PER_THREAD);
    }

    @Test
    void incrementLikesOnMissingPostReturnsEmpty() {
        assertThat(postRepository.incrementLikes(9999L)).isEmpty();
    }
}
