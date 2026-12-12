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
 * Комментарий к посту.
 *
 * <p>Сущность Spring Data JDBC. Хранится в таблице {@code comments}.
 * При удалении поста связанные комментарии удаляются каскадно.
 */
@Table("comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comment {

    /** Идентификатор комментария (генерируется базой данных). */
    @Id
    private Long id;

    /** Текст комментария. */
    private String text;

    /** Идентификатор поста, к которому относится комментарий. */
    @Column("post_id")
    private Long postId;
}
