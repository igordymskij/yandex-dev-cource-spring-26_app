package com.spring.app.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Картинка поста.
 *
 * <p>Вынесена в отдельную таблицу {@code post_images}, чтобы байты изображения
 * не загружались при выборке постов (лента постов не нуждается в картинках).
 * Первичный ключ совпадает с идентификатором поста.
 */
@Table("post_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostImage {

    /** Идентификатор поста (первичный ключ, совпадает с posts.id). */
    @Id
    @Column("post_id")
    private Long postId;

    /** Байты изображения. */
    private byte[] image;
}
