package com.spring.app.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.spring.app.AbstractIntegrationTest;
import com.spring.app.model.Post;
import com.spring.app.model.PostImage;

/**
 * Интеграционные тесты репозитория картинок постов на встроенной БД H2.
 */
class PostImageRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private PostImageRepository postImageRepository;

    @Autowired
    private PostRepository postRepository;

    @Test
    void upsertInsertsNewImage() {
        Long postId = createPost();
        byte[] image = {1, 2, 3};

        postImageRepository.upsert(PostImage.builder().postId(postId).image(image).build());

        Optional<PostImage> found = postImageRepository.findById(postId);
        assertThat(found).isPresent();
        assertThat(found.get().getImage()).isEqualTo(image);
    }

    @Test
    void upsertUpdatesExistingImage() {
        Long postId = createPost();
        postImageRepository.upsert(PostImage.builder().postId(postId).image(new byte[]{1, 2, 3}).build());

        byte[] updated = {4, 5, 6};
        postImageRepository.upsert(PostImage.builder().postId(postId).image(updated).build());

        Optional<PostImage> found = postImageRepository.findById(postId);
        assertThat(found).isPresent();
        assertThat(found.get().getImage()).isEqualTo(updated);
    }

    private Long createPost() {
        return postRepository.save(Post.builder().title("Пост").text("Текст").build()).getId();
    }
}
