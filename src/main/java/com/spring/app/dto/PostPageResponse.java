package com.spring.app.dto;

import java.util.List;

/**
 * Ответ с лентой постов и данными пагинации.
 *
 * @param posts    список постов текущей страницы
 * @param hasPrev  признак наличия предыдущей страницы
 * @param hasNext  признак наличия следующей страницы
 * @param lastPage номер последней страницы
 */
public record PostPageResponse(List<PostListItemResponse> posts, boolean hasPrev,
                               boolean hasNext, int lastPage) {
}
