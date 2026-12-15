package com.spring.app.repository;

import java.util.Map;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.spring.app.model.PostImage;

/**
 * Реализация кастомного фрагмента {@link PostImageRepositoryCustom}.
 *
 * <p>Выполняет upsert переносимым способом: сначала пытается обновить строку,
 * и если она отсутствует — вставляет новую.
 */
@Repository
public class PostImageRepositoryImpl implements PostImageRepositoryCustom {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public PostImageRepositoryImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void upsert(PostImage postImage) {
        int updated = jdbcTemplate.update(
                "UPDATE post_images SET image = :image WHERE post_id = :postId",
                Map.of("image", postImage.getImage(), "postId", postImage.getPostId()));

        if (updated == 0) {
            jdbcTemplate.update(
                    "INSERT INTO post_images (post_id, image) VALUES (:postId, :image)",
                    Map.of("postId", postImage.getPostId(), "image", postImage.getImage()));
        }
    }
}
