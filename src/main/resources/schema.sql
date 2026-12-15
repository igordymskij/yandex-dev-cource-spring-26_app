-- Схема базы данных PostgreSQL для приложения-блога.
-- Применяется при старте приложения (см. Java-конфигурацию).

-- Посты блога.
CREATE TABLE IF NOT EXISTS posts (
    id          BIGSERIAL    PRIMARY KEY,
    title       TEXT         NOT NULL,
    text        TEXT         NOT NULL,
    likes_count INTEGER      NOT NULL DEFAULT 0
);

-- Теги постов (связь пост — тег, тег хранится строкой).
CREATE TABLE IF NOT EXISTS post_tags (
    post_id BIGINT NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
    tag     TEXT   NOT NULL,
    PRIMARY KEY (post_id, tag)
);

-- Индекс для фильтрации постов по тегу.
CREATE INDEX IF NOT EXISTS idx_post_tags_tag ON post_tags (tag);

-- Комментарии к постам.
CREATE TABLE IF NOT EXISTS comments (
    id      BIGSERIAL PRIMARY KEY,
    text    TEXT      NOT NULL,
    post_id BIGINT    NOT NULL REFERENCES posts (id) ON DELETE CASCADE
);

-- Индекс для выборки комментариев поста.
CREATE INDEX IF NOT EXISTS idx_comments_post_id ON comments (post_id);

-- Картинки постов (первичный ключ совпадает с идентификатором поста).
CREATE TABLE IF NOT EXISTS post_images (
    post_id BIGINT PRIMARY KEY REFERENCES posts (id) ON DELETE CASCADE,
    image   BYTEA  NOT NULL
);
