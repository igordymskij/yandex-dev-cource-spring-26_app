package com.spring.app.repository;

import java.sql.ResultSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.model.Post;
import com.spring.app.util.SearchQuery;
import com.spring.app.util.SearchQueryParser;

/**
 * Реализация кастомного фрагмента репозитория постов на {@link NamedParameterJdbcTemplate}.
 *
 * <p>Отвечает за операции, не покрываемые стандартным {@code CrudRepository}:
 * поиск с пагинацией, загрузку тегов и числа комментариев, работу с тегами и лайками.
 */
@Repository
public class PostRepositoryImpl implements PostRepositoryCustom {

    private static final String SEARCH_BASE_SQL = "SELECT p.id, p.title, p.text, p.likes_count FROM posts p";

    /** Символ экранирования для шаблона {@code LIKE}. */
    private static final char LIKE_ESCAPE_CHAR = '\\';

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public PostRepositoryImpl(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Post> search(String search, int pageNumber, int pageSize) {
        SearchQuery query = SearchQueryParser.parse(search);
        MapSqlParameterSource params = new MapSqlParameterSource();

        String where = buildWhereClause(query, params);
        params.addValue("limit", pageSize);
        params.addValue("offset", (long) (pageNumber - 1) * pageSize);

        String sql = SEARCH_BASE_SQL + where + " ORDER BY p.id DESC LIMIT :limit OFFSET :offset";
        List<Post> posts = jdbcTemplate.query(sql, params, POST_ROW_MAPPER);

        loadTags(posts);
        loadCommentsCount(posts);
        return posts;
    }

    @Override
    public long countBySearch(String search) {
        SearchQuery query = SearchQueryParser.parse(search);
        MapSqlParameterSource params = new MapSqlParameterSource();
        String where = buildWhereClause(query, params);

        String sql = "SELECT COUNT(*) FROM posts p" + where;
        Long count = jdbcTemplate.queryForObject(sql, params, Long.class);
        return count == null ? 0L : count;
    }

    @Override
    public Optional<Post> findPostById(Long id) {
        MapSqlParameterSource params = new MapSqlParameterSource("id", id);
        List<Post> posts = jdbcTemplate.query(SEARCH_BASE_SQL + " WHERE p.id = :id", params, POST_ROW_MAPPER);

        if (posts.isEmpty()) {
            return Optional.empty();
        }

        loadTags(posts);
        loadCommentsCount(posts);
        return Optional.of(posts.get(0));
    }

    @Override
    @Transactional
    public void saveTags(Long postId, Set<String> tags) {
        jdbcTemplate.update("DELETE FROM post_tags WHERE post_id = :postId",
                Map.of("postId", postId));

        if (tags == null || tags.isEmpty()) {
            return;
        }

        SqlParameterSource[] batch = tags.stream()
                .map(tag -> new MapSqlParameterSource()
                        .addValue("postId", postId)
                        .addValue("tag", tag))
                .toArray(SqlParameterSource[]::new);

        jdbcTemplate.batchUpdate("INSERT INTO post_tags (post_id, tag) VALUES (:postId, :tag)", batch);
    }

    @Override
    @Transactional
    public Optional<Integer> incrementLikes(Long postId) {
        int updated = jdbcTemplate.update(
                "UPDATE posts SET likes_count = likes_count + 1 WHERE id = :id",
                Map.of("id", postId));

        if (updated == 0) {
            return Optional.empty();
        }

        Integer likes = jdbcTemplate.queryForObject(
                "SELECT likes_count FROM posts WHERE id = :id",
                Map.of("id", postId),
                Integer.class);

        return Optional.of(likes == null ? 0 : likes);
    }

    /**
     * Строит SQL-фрагмент {@code WHERE} по результату разбора строки поиска и заполняет параметры.
     * Условия по подстроке названия и по тегам объединяются логическим «И».
     */
    private String buildWhereClause(SearchQuery query, MapSqlParameterSource params) {
        StringBuilder where = new StringBuilder();

        if (!query.titleSubstring().isEmpty()) {
            where.append(where.isEmpty() ? " WHERE " : " AND ")
                    .append("LOWER(p.title) LIKE LOWER(:titleSubstring) ESCAPE '")
                    .append(LIKE_ESCAPE_CHAR)
                    .append("'");
            params.addValue("titleSubstring", "%" + escapeLike(query.titleSubstring()) + "%");
        }

        int index = 0;
        for (String tag : query.tags()) {
            String paramName = "tag" + index++;
            where.append(where.isEmpty() ? " WHERE " : " AND ")
                    .append("EXISTS (SELECT 1 FROM post_tags t WHERE t.post_id = p.id AND t.tag = :")
                    .append(paramName)
                    .append(")");
            params.addValue(paramName, tag);
        }

        return where.toString();
    }

    /**
     * Экранирует специальные символы шаблона {@code LIKE} ({@code %}, {@code _})
     * и сам символ экранирования, чтобы поиск трактовал их как обычный текст.
     *
     * @param value исходная подстрока поиска
     * @return подстрока с экранированными специальными символами
     */
    private String escapeLike(String value) {
        StringBuilder escaped = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == LIKE_ESCAPE_CHAR || ch == '%' || ch == '_') {
                escaped.append(LIKE_ESCAPE_CHAR);
            }
            escaped.append(ch);
        }
        return escaped.toString();
    }

    /**
     * Догружает теги для переданных постов одним запросом (без N+1).
     */
    private void loadTags(List<Post> posts) {
        if (posts.isEmpty()) {
            return;
        }

        List<Long> ids = posts.stream().map(Post::getId).toList();
        Map<Long, Set<String>> tagsByPost = new HashMap<>();

        jdbcTemplate.query(
                "SELECT post_id, tag FROM post_tags WHERE post_id IN (:ids) ORDER BY post_id, tag",
                Map.of("ids", ids),
                rs -> {
                    Long postId = rs.getLong("post_id");
                    tagsByPost.computeIfAbsent(postId, key -> new LinkedHashSet<>()).add(rs.getString("tag"));
                });

        posts.forEach(post -> post.setTags(tagsByPost.getOrDefault(post.getId(), new LinkedHashSet<>())));
    }

    /**
     * Догружает число комментариев для переданных постов одним запросом (без N+1).
     */
    private void loadCommentsCount(List<Post> posts) {
        if (posts.isEmpty()) {
            return;
        }

        List<Long> ids = posts.stream().map(Post::getId).toList();
        Map<Long, Integer> countsByPost = new HashMap<>();

        jdbcTemplate.query(
                "SELECT post_id, COUNT(*) AS cnt FROM comments WHERE post_id IN (:ids) GROUP BY post_id",
                Map.of("ids", ids),
                rs -> {
                    countsByPost.put(rs.getLong("post_id"), rs.getInt("cnt"));
                });

        posts.forEach(post -> post.setCommentsCount(countsByPost.getOrDefault(post.getId(), 0)));
    }

    /**
     * Маппер строки таблицы {@code posts} в модель. Теги и число комментариев
     * заполняются отдельно (см. {@link #loadTags(List)} и {@link #loadCommentsCount(List)}).
     */
    private static final RowMapper<Post> POST_ROW_MAPPER = (ResultSet rs, int rowNum) -> Post.builder()
            .id(rs.getLong("id"))
            .title(rs.getString("title"))
            .text(rs.getString("text"))
            .likesCount(rs.getInt("likes_count"))
            .tags(new LinkedHashSet<>())
            .commentsCount(0)
            .build();
}
