package com.spring.app.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.dto.PostCreateRequest;
import com.spring.app.dto.PostListItemResponse;
import com.spring.app.dto.PostPageResponse;
import com.spring.app.dto.PostResponse;
import com.spring.app.dto.PostUpdateRequest;
import com.spring.app.exception.NotFoundException;
import com.spring.app.model.Post;
import com.spring.app.model.PostImage;
import com.spring.app.repository.CommentRepository;
import com.spring.app.repository.PostImageRepository;
import com.spring.app.repository.PostRepository;
import com.spring.app.util.TextUtils;

/**
 * Реализация {@link PostService}.
 */
@Service
@Transactional(readOnly = true)
public class PostServiceImpl implements PostService {

    /** Минимальный номер страницы. */
    private static final int MIN_PAGE_NUMBER = 1;

    /** Минимальный размер страницы. */
    private static final int MIN_PAGE_SIZE = 1;

    /** Максимальный размер страницы. */
    private static final int MAX_PAGE_SIZE = 100;

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostImageRepository postImageRepository;

    public PostServiceImpl(PostRepository postRepository,
                           CommentRepository commentRepository,
                           PostImageRepository postImageRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postImageRepository = postImageRepository;
    }

    @Override
    public PostPageResponse getPosts(String search, int pageNumber, int pageSize) {
        validatePagination(pageNumber, pageSize);

        List<Post> posts = postRepository.search(search, pageNumber, pageSize);
        long total = postRepository.countBySearch(search);
        int lastPage = calculateLastPage(total, pageSize);

        List<PostListItemResponse> items = posts.stream()
                .map(this::toListItem)
                .toList();

        boolean hasPrev = pageNumber > 1;
        boolean hasNext = pageNumber < lastPage;

        return new PostPageResponse(items, hasPrev, hasNext, lastPage);
    }

    @Override
    public PostResponse getPost(Long id) {
        Post post = postRepository.findPostById(id)
                .orElseThrow(() -> new NotFoundException("Пост с id=" + id + " не найден"));
        return toResponse(post);
    }

    @Override
    @Transactional
    public PostResponse createPost(PostCreateRequest request) {
        Post post = Post.builder()
                .title(request.title())
                .text(request.text())
                .likesCount(0)
                .build();

        Post saved = postRepository.save(post);

        Set<String> tags = request.tags() == null ? Set.of() : request.tags();
        postRepository.saveTags(saved.getId(), tags);

        saved.setTags(new LinkedHashSet<>(tags));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public PostResponse updatePost(Long id, PostUpdateRequest request) {
        Post existing = postRepository.findPostById(id)
                .orElseThrow(() -> new NotFoundException("Пост с id=" + id + " не найден"));

        existing.setTitle(request.title());
        existing.setText(request.text());
        postRepository.save(existing);

        Set<String> tags = request.tags() == null ? Set.of() : request.tags();
        postRepository.saveTags(id, tags);

        existing.setTags(new LinkedHashSet<>(tags));
        return toResponse(existing);
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        if (!postRepository.existsById(id)) {
            throw new NotFoundException("Пост с id=" + id + " не найден");
        }
        commentRepository.deleteByPostId(id);
        postRepository.saveTags(id, Set.of());
        postImageRepository.deleteById(id);
        postRepository.deleteById(id);
    }

    @Override
    @Transactional
    public int incrementLikes(Long id) {
        if (!postRepository.existsById(id)) {
            throw new NotFoundException("Пост с id=" + id + " не найден");
        }
        return postRepository.incrementLikes(id);
    }

    @Override
    @Transactional
    public void updateImage(Long id, byte[] image) {
        if (!postRepository.existsById(id)) {
            throw new NotFoundException("Пост с id=" + id + " не найден");
        }
        postImageRepository.upsert(PostImage.builder().postId(id).image(image).build());
    }

    @Override
    public byte[] getImage(Long id) {
        return postImageRepository.findById(id)
                .map(PostImage::getImage)
                .orElseThrow(() -> new NotFoundException("Картинка поста id=" + id + " не найдена"));
    }

    /**
     * Проверяет корректность параметров пагинации.
     *
     * @param pageNumber номер страницы
     * @param pageSize   число постов на странице
     * @throws IllegalArgumentException если параметры выходят за допустимые границы
     */
    private void validatePagination(int pageNumber, int pageSize) {
        if (pageNumber < MIN_PAGE_NUMBER) {
            throw new IllegalArgumentException("Номер страницы должен быть не меньше " + MIN_PAGE_NUMBER);
        }
        if (pageSize < MIN_PAGE_SIZE) {
            throw new IllegalArgumentException("Размер страницы должен быть не меньше " + MIN_PAGE_SIZE);
        }
        if (pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Размер страницы не должен превышать " + MAX_PAGE_SIZE);
        }
    }

    /**
     * Вычисляет номер последней страницы. Для пустого результата возвращает 1.
     */
    private int calculateLastPage(long total, int pageSize) {
        if (total == 0 || pageSize <= 0) {
            return 1;
        }
        return (int) ((total + pageSize - 1) / pageSize);
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getText(),
                post.getTags(),
                post.getLikesCount(),
                post.getCommentsCount());
    }

    private PostListItemResponse toListItem(Post post) {
        return new PostListItemResponse(
                post.getId(),
                post.getTitle(),
                TextUtils.truncateForPreview(post.getText()),
                post.getTags(),
                post.getLikesCount(),
                post.getCommentsCount());
    }
}
