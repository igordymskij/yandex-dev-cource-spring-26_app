package com.spring.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.spring.app.AbstractIntegrationTest;
import com.spring.app.dto.PostCreateRequest;
import com.spring.app.dto.PostListItemResponse;
import com.spring.app.dto.PostPageResponse;
import com.spring.app.dto.PostResponse;
import com.spring.app.dto.PostUpdateRequest;
import com.spring.app.exception.NotFoundException;

/**
 * Интеграционные тесты сервиса постов (сервис ↔ модель) на встроенной БД H2.
 */
class PostServiceTest extends AbstractIntegrationTest {

    @Autowired
    private PostService postService;

    @Test
    void createPostSavesPostWithTagsAndZeroCounters() {
        PostResponse response = postService.createPost(
                new PostCreateRequest("Заголовок", "Текст поста", Set.of("java", "spring")));

        assertThat(response.id()).isNotNull();
        assertThat(response.title()).isEqualTo("Заголовок");
        assertThat(response.tags()).containsExactlyInAnyOrder("java", "spring");
        assertThat(response.likesCount()).isZero();
        assertThat(response.commentsCount()).isZero();
    }

    @Test
    void getPostReturnsFullTextWithoutTruncation() {
        String longText = "A".repeat(200);
        PostResponse created = postService.createPost(new PostCreateRequest("Заголовок", longText, Set.of()));

        PostResponse found = postService.getPost(created.id());

        assertThat(found.text()).isEqualTo(longText);
        assertThat(found.text()).hasSize(200);
    }

    @Test
    void getPostThrowsWhenNotFound() {
        assertThatThrownBy(() -> postService.getPost(9999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updatePostReplacesTitleTextAndTags() {
        PostResponse created = postService.createPost(
                new PostCreateRequest("Старый", "Старый текст", Set.of("old")));

        PostResponse updated = postService.updatePost(created.id(),
                new PostUpdateRequest(created.id(), "Новый", "Новый текст", Set.of("new")));

        assertThat(updated.title()).isEqualTo("Новый");
        assertThat(updated.text()).isEqualTo("Новый текст");
        assertThat(updated.tags()).containsExactly("new");
    }

    @Test
    void deletePostRemovesPostAndComments() {
        PostResponse created = postService.createPost(new PostCreateRequest("Пост", "Текст", Set.of("t")));

        postService.deletePost(created.id());

        assertThatThrownBy(() -> postService.getPost(created.id()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deletePostThrowsWhenNotFound() {
        assertThatThrownBy(() -> postService.deletePost(9999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void incrementLikesReturnsIncrementedValue() {
        PostResponse created = postService.createPost(new PostCreateRequest("Пост", "Текст", Set.of()));

        assertThat(postService.incrementLikes(created.id())).isEqualTo(1);
        assertThat(postService.incrementLikes(created.id())).isEqualTo(2);
    }

    @Test
    void incrementLikesThrowsWhenPostNotFound() {
        assertThatThrownBy(() -> postService.incrementLikes(9999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getPostsTruncatesTextInPreview() {
        postService.createPost(new PostCreateRequest("Пост", "A".repeat(200), Set.of()));

        PostPageResponse page = postService.getPosts("", 1, 10);

        assertThat(page.posts()).hasSize(1);
        PostListItemResponse item = page.posts().get(0);
        assertThat(item.text()).hasSize(129);
        assertThat(item.text()).endsWith("…");
    }

    @Test
    void getPostsCalculatesPaginationFlags() {
        for (int i = 1; i <= 5; i++) {
            postService.createPost(new PostCreateRequest("Пост " + i, "Текст", Set.of()));
        }

        PostPageResponse firstPage = postService.getPosts("", 1, 2);
        assertThat(firstPage.posts()).hasSize(2);
        assertThat(firstPage.hasPrev()).isFalse();
        assertThat(firstPage.hasNext()).isTrue();
        assertThat(firstPage.lastPage()).isEqualTo(3);

        PostPageResponse lastPage = postService.getPosts("", 3, 2);
        assertThat(lastPage.hasPrev()).isTrue();
        assertThat(lastPage.hasNext()).isFalse();
        assertThat(lastPage.lastPage()).isEqualTo(3);
    }

    @Test
    void getPostsOnEmptyResultReturnsSingleLastPage() {
        PostPageResponse page = postService.getPosts("несуществующий", 1, 5);

        assertThat(page.posts()).isEmpty();
        assertThat(page.hasPrev()).isFalse();
        assertThat(page.hasNext()).isFalse();
        assertThat(page.lastPage()).isEqualTo(1);
    }

    @Test
    void updateImageStoresImageAndGetImageReturnsIt() {
        PostResponse created = postService.createPost(new PostCreateRequest("Пост", "Текст", Set.of()));
        byte[] image = {1, 2, 3, 4};

        postService.updateImage(created.id(), image);

        assertThat(postService.getImage(created.id())).isEqualTo(image);
    }

    @Test
    void updateImageUpdatesExistingImage() {
        PostResponse created = postService.createPost(new PostCreateRequest("Пост", "Текст", Set.of()));
        postService.updateImage(created.id(), new byte[]{1, 2, 3});

        postService.updateImage(created.id(), new byte[]{9, 8});

        assertThat(postService.getImage(created.id())).isEqualTo(new byte[]{9, 8});
    }

    @Test
    void getImageThrowsWhenNoImage() {
        PostResponse created = postService.createPost(new PostCreateRequest("Пост", "Текст", Set.of()));

        assertThatThrownBy(() -> postService.getImage(created.id()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getPostsFiltersBySearchQuery() {
        postService.createPost(new PostCreateRequest("Фудзияма поездка", "Текст", Set.of("travel")));
        postService.createPost(new PostCreateRequest("Другое", "Текст", Set.of("other")));

        PostPageResponse byTitle = postService.getPosts("Фудзи", 1, 10);
        assertThat(byTitle.posts()).hasSize(1);

        PostPageResponse byTag = postService.getPosts("#travel", 1, 10);
        assertThat(byTag.posts()).hasSize(1);
        assertThat(byTag.posts().get(0).tags()).contains("travel");
    }

    @Test
    void getPostsRejectsInvalidPagination() {
        assertThatThrownBy(() -> postService.getPosts("", 0, 10))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> postService.getPosts("", 1, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> postService.getPosts("", 1, -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> postService.getPosts("", 1, 101))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getPostsReturnsCommentsCount() {
        PostResponse created = postService.createPost(new PostCreateRequest("Пост", "Текст", Set.of()));
        // счётчик комментариев вычисляется запросом; пока комментариев нет
        PostPageResponse page = postService.getPosts("", 1, 10);

        List<PostListItemResponse> posts = page.posts();
        assertThat(posts).hasSize(1);
        assertThat(posts.get(0).commentsCount()).isZero();
    }
}
