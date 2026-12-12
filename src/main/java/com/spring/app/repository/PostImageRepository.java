package com.spring.app.repository;

import org.springframework.data.repository.CrudRepository;

import com.spring.app.model.PostImage;

/**
 * Репозиторий картинок постов.
 *
 * <p>Картинка вынесена в отдельный агрегат, поэтому используется собственный
 * репозиторий с идентификатором поста в качестве ключа.
 */
public interface PostImageRepository extends CrudRepository<PostImage, Long>, PostImageRepositoryCustom {
}
