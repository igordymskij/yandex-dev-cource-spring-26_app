package com.spring.app.controller;

import java.io.IOException;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.spring.app.dto.PostCreateRequest;
import com.spring.app.dto.PostPageResponse;
import com.spring.app.dto.PostResponse;
import com.spring.app.dto.PostUpdateRequest;
import com.spring.app.service.PostService;

/**
 * REST-контроллер постов.
 *
 * <p>Реализует эндпоинты ленты постов, страницы поста, лайков и картинки поста.
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * Возвращает страницу постов с учётом поиска.
     *
     * @param search     строка поиска
     * @param pageNumber номер страницы
     * @param pageSize   число постов на странице
     * @return страница постов
     */
    @GetMapping
    public PostPageResponse getPosts(@RequestParam String search,
                                     @RequestParam int pageNumber,
                                     @RequestParam int pageSize) {
        return postService.getPosts(search, pageNumber, pageSize);
    }

    /**
     * Возвращает пост по идентификатору (страница поста).
     *
     * <p>Поддерживаются оба метода: {@code POST} (как описано в ТЗ) и {@code GET}
     * (используется фронтендом).
     *
     * @param id идентификатор поста
     * @return данные поста
     */
    @RequestMapping(value = "/{id}", method = {RequestMethod.GET, RequestMethod.POST})
    public PostResponse getPost(@PathVariable Long id) {
        return postService.getPost(id);
    }

    /**
     * Создаёт пост.
     *
     * @param request данные нового поста
     * @return созданный пост
     */
    @PostMapping
    public PostResponse createPost(@RequestBody PostCreateRequest request) {
        return postService.createPost(request);
    }

    /**
     * Редактирует пост.
     *
     * @param id      идентификатор поста
     * @param request новые данные поста
     * @return обновлённый пост
     */
    @PutMapping("/{id}")
    public PostResponse updatePost(@PathVariable Long id, @RequestBody PostUpdateRequest request) {
        return postService.updatePost(id, request);
    }

    /**
     * Удаляет пост вместе с комментариями.
     *
     * @param id идентификатор поста
     */
    @DeleteMapping("/{id}")
    public void deletePost(@PathVariable Long id) {
        postService.deletePost(id);
    }

    /**
     * Увеличивает число лайков поста и возвращает новое значение.
     *
     * @param id идентификатор поста
     * @return новое число лайков
     */
    @PostMapping("/{id}/likes")
    public int incrementLikes(@PathVariable Long id) {
        return postService.incrementLikes(id);
    }

    /**
     * Обновляет картинку поста.
     *
     * <p>Multipart-часть {@code image} обязательна и должна быть непустой.
     * При отсутствии или пустом файле возвращается {@code 400}, при отсутствии
     * поста — {@code 404}.
     *
     * @param id    идентификатор поста
     * @param image файл изображения
     * @throws IOException при ошибке чтения файла
     */
    @PutMapping("/{id}/image")
    public void updateImage(@PathVariable Long id,
                            @RequestParam(value = "image", required = false) MultipartFile image)
            throws IOException {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Файл изображения не передан или пуст");
        }
        postService.updateImage(id, image.getBytes());
    }

    /**
     * Возвращает картинку поста.
     *
     * @param id идентификатор поста
     * @return байты изображения
     */
    @GetMapping("/{id}/image")
    public byte[] getImage(@PathVariable Long id) {
        return postService.getImage(id);
    }
}
