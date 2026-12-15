package com.spring.app.repository;

import org.springframework.data.repository.CrudRepository;

import com.spring.app.model.Post;

/**
 * Репозиторий постов.
 *
 * <p>Наследует стандартные операции {@code CrudRepository} и кастомный фрагмент
 * {@link PostRepositoryCustom} (поиск, теги, лайки).
 */
public interface PostRepository extends CrudRepository<Post, Long>, PostRepositoryCustom {
}
