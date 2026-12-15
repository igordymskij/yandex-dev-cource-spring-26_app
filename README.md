# my-blog-back-app

Бэкенд приложения-блога на **Spring Framework** (без Spring Boot). Предоставляет REST API для
управления постами, комментариями, лайками и картинками постов. Фронтенд (React + Nginx) обращается
к бэкенду по REST.

## Стек

- **Java 21**
- **Spring Framework 6.2** (`spring-webmvc`, `spring-context`, Spring Data JDBC, Spring Test)
- **Servlet-контейнер:** Apache Tomcat 10.1 (Servlet 6.0)
- **Сборка:** Maven (упаковка в `war`)
- **БД:** PostgreSQL (основная), H2 (in-memory для тестов)
- **Тесты:** JUnit 5, Spring TestContext Framework, MockMvc, AssertJ
- **JSON:** Jackson
- **Прочее:** Lombok

## Функциональность

- CRUD постов (создание, чтение, редактирование, удаление).
- Пагинация и поиск постов (по подстроке названия и по тегам, логика «И»).
- Лайки постов (инкремент счётчика).
- Загрузка и получение картинки поста.
- CRUD комментариев к постам.

## Архитектура

Приложение разделено на слои:

- **Controller** (`com.spring.app.controller`) — REST-контроллеры, обрабатывают HTTP-запросы.
- **Service** (`com.spring.app.service`) — бизнес-логика, транзакции.
- **Repository** (`com.spring.app.repository`) — доступ к данным (Spring Data JDBC + кастомные фрагменты).
- **Model** (`com.spring.app.model`) — доменные сущности (`Post`, `Comment`, `PostImage`).
- **DTO** (`com.spring.app.dto`) — объекты запросов/ответов API.
- **Config** (`com.spring.app.config`) — конфигурация Spring (MVC, БД, репозитории).

### Структура БД

| Таблица | Назначение |
|---|---|
| `posts` | посты (`id`, `title`, `text`, `likes_count`) |
| `post_tags` | теги постов (`post_id`, `tag`) |
| `comments` | комментарии (`id`, `text`, `post_id`) |
| `post_images` | картинки постов (`post_id`, `image`) |

Схема создаётся автоматически при старте приложения из `schema.sql`.

## API

Бэкенд доступен на `http://localhost:8080` (разворачивается как `ROOT`).

| Метод  | Путь                              | Назначение                                     |
|--------|-----------------------------------|------------------------------------------------|
| GET    | `/api/posts?search=&pageNumber=&pageSize=` | Список постов (пагинация + поиск)     |
| GET    | `/api/posts/{id}`                 | Получить один пост                             |
| POST   | `/api/posts/{id}`                 | Получить один пост (метод из ТЗ)               |
| POST   | `/api/posts`                      | Создать пост                                   |
| PUT    | `/api/posts/{id}`                 | Редактировать пост                             |
| DELETE | `/api/posts/{id}`                 | Удалить пост и его комментарии                 |
| POST   | `/api/posts/{id}/likes`           | Добавить лайк, вернуть новое число             |
| PUT    | `/api/posts/{id}/image`           | Загрузить картинку поста (multipart, поле `image`) |
| GET    | `/api/posts/{id}/image`           | Получить картинку поста                        |
| GET    | `/api/posts/{id}/comments`        | Список комментариев поста                      |
| GET    | `/api/posts/{id}/comments/{cid}`  | Получить комментарий                           |
| POST   | `/api/posts/{id}/comments`        | Добавить комментарий                           |
| PUT    | `/api/posts/{id}/comments/{cid}`  | Редактировать комментарий                      |
| DELETE | `/api/posts/{id}/comments/{cid}`  | Удалить комментарий                            |

### Правила поиска

Строка `search` разбивается по пробелам:

- слова, начинающиеся с `#`, считаются тегами (фильтр по «И»);
- остальные слова склеиваются через пробел и образуют подстроку поиска по названию;
- фильтрация по подстроке названия и по тегам — тоже по «И».

## Сборка и запуск

### 1. Запуск PostgreSQL

```bash
docker compose up -d
```

Поднимается PostgreSQL на порту **5434** (база `my_blog`, пользователь `postgres`, пароль `postgres`).
Порт выбран во избежание конфликта с локально установленным PostgreSQL.

### 2. Настройка подключения к БД

Параметры подключения задаются в `src/main/resources/db.properties` и могут быть переопределены
переменными окружения:

| Переменная | Значение по умолчанию |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5434/my_blog` |
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | `postgres` |

> В продакшене пароль следует передавать только через переменную окружения `DB_PASSWORD`
> (не хранить в репозитории).

### 3. Сборка

```bash
mvn clean package
```

Собирается `target/ROOT.war` (имя `ROOT` — приложение разворачивается в корень контекста).

### 4. Деплой в Tomcat

Скопируйте `target/ROOT.war` в каталог `webapps` Tomcat и запустите его:

```bash
cp target/ROOT.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/catalina.bat start   # Windows
$CATALINA_HOME/bin/catalina.sh start    # Linux/macOS
```

Приложение будет доступно по адресу `http://localhost:8080/api/...`.

### 5. Запуск фронтенда

Фронтенд запускается отдельно (React + Nginx) и обращается к бэкенду на `http://localhost:8080`.

## Тесты

```bash
mvn test
```

Тесты покрывают слои утилит, DAO, сервисов и MVC-контроллеров. Интеграционные тесты выполняются
на встроенной БД **H2** (in-memory) и используют кэширование контекстов Spring TestContext Framework.

### Тесты на PostgreSQL

Дополнительно есть прогон на реальном PostgreSQL с боевой конфигурацией (создание схемы,
каскадное удаление, конкурентный инкремент лайков, откат транзакции). Такие тесты помечены
тегом `postgres` и по умолчанию исключены из быстрого прогона.

```bash
docker compose up -d      # поднять PostgreSQL
mvn test -Ppostgres       # прогнать только тесты на PostgreSQL
```

## Структура проекта

```
src/main/java/com/spring/app/
  controller/   — REST-контроллеры
  service/      — бизнес-логика
  repository/   — доступ к данным (Spring Data JDBC)
  model/        — доменные сущности
  dto/          — объекты запросов/ответов
  config/       — конфигурация Spring
  util/         — утилиты (обрезка текста, разбор поиска)
  exception/    — исключения
src/main/resources/
  schema.sql    — схема БД PostgreSQL
  db.properties — параметры подключения
src/main/webapp/WEB-INF/
  web.xml       — дескриптор развёртывания
src/test/java/  — тесты
src/test/resources/
  schema.sql    — схема БД H2 для тестов
docker-compose.yml — PostgreSQL для локального запуска
```

