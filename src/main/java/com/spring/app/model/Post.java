package com.spring.app.model;

import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Пост блога.
 *
 * <p>Сущность-агрегат Spring Data JDBC. Хранится в таблице {@code posts}.
 * Число лайков хранится в колонке {@code likes_count} и изменяется атомарно.
 */
@Table("posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post {

    /** Идентификатор поста (генерируется базой данных). */
    @Id
    private Long id;

    /** Название поста. */
    private String title;

    /** Текст поста в формате Markdown. */
    private String text;

    /** Число лайков поста. */
    @Column("likes_count")
    private int likesCount;

    /**
     * Теги поста. Хранятся в отдельной таблице {@code post_tags}
     * и загружаются/сохраняются репозиторием, поэтому исключены из маппинга.
     */
    @Transient
    @Builder.Default
    private Set<String> tags = new LinkedHashSet<>();

    /**
     * Число комментариев поста. Не хранится в БД, а вычисляется запросом
     * (единый источник истины — таблица {@code comments}).
     */
    @Transient
    private int commentsCount;
}
