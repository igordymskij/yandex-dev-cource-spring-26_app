# План разработки бэкенда блога (my_blog-back-app)

Источник требований: `src/main/resources/spring-app-tz.md`

## Анализ ТЗ

**Что нужно построить:** бэкенд блога на **чистом Spring Framework 6.1+** (без Spring Boot), работающий
в сервлет-контейнере (Tomcat/Jetty), собираемый в **WAR** через **Maven**, на **Java 21**, с БД
(**PostgreSQL** как основная; **H2 embedded in-memory** — для тестов), REST API и тестами
(JUnit 5 + Spring TestContext + кэширование контекстов).

**Процесс разработки:** обязательны **микрокоммиты** — атомарные коммиты по одной логической задаче,
оставляющие проект собираемым. Ветвление по GitFlow (`main` / `develop` / `feature/*`).

**Ключевые сущности:** `Post` (id, title, text, tags[], likesCount, commentsCount) и
`Comment` (id, text, postId). У поста есть картинка (байты).

**Все эндпоинты (14):**

| Метод  | Путь                              | Назначение                                     |
|--------|-----------------------------------|------------------------------------------------|
| GET    | `/api/posts?search=&pageNumber=&pageSize=` | Список постов (пагинация + поиск)     |
| POST   | `/api/posts/{id}`                 | Получить один пост (по ТЗ именно POST)         |
| POST   | `/api/posts`                      | Создать пост                                   |
| PUT    | `/api/posts/{id}`                 | Редактировать пост                             |
| DELETE | `/api/posts/{id}`                 | Удалить пост + его комментарии                 |
| POST   | `/api/posts/{id}/likes`           | +1 лайк, вернуть новое число                   |
| PUT    | `/api/posts/{id}/image`           | Загрузить картинку (multipart, field `image`)  |
| GET    | `/api/posts/{id}/image`           | Вернуть байты картинки                         |
| GET    | `/api/posts/{id}/comments`        | Список комментариев                            |
| GET    | `/api/posts/{id}/comments/{cid}`  | Один комментарий                               |
| POST   | `/api/posts/{id}/comments`        | Создать комментарий                            |
| PUT    | `/api/posts/{id}/comments/{cid}`  | Редактировать комментарий                      |
| DELETE | `/api/posts/{id}/comments/{cid}`  | Удалить комментарий                            |

**Тонкие моменты, которые надо учесть:**

- `text` в списке постов обрезается до 128 символов + `…`; в детальном посте — не обрезается.
- Поиск: строка разбивается по пробелам; пустые слова убираются; слова с `#` = теги (фильтр по «И»),
  остальные склеиваются через пробел = подстрока в title; теги и подстрока — тоже по «И».
  **Парсинг `search` реализуется на бэкенде.**
- Пагинация: `hasPrev`, `hasNext`, `lastPage` (нумерация страниц — уточнить: ТЗ-пример `pageNumber=1`
  даёт `hasPrev=true`, значит страницы с 1).
- `POST /api/posts/{id}` для чтения поста — нестандартно, но следуем ТЗ буквально.
- Формат ответа/запросов строго по JSON-схемам из ТЗ.

---

## Поэтапный план

### Этап 0 — Подготовка репозитория и GitFlow

- Ветка `main` уже есть и запушена. Создать рабочую ветку `develop` (GitFlow), фичи — в `feature/*`.
- Проверить `.gitignore` (исключить `target/`, `.idea/`, локальные БД-файлы, `.env` с паролями БД).
- **Микрокоммиты обязательны:** один коммит = одна логическая задача, проект остаётся собираемым,
  осмысленные сообщения (Conventional Commits: `feat:`, `fix:`, `test:`, `chore:`, `docs:`, `refactor:`).

### Этап 1 — Сборка и зависимости (`pom.xml`)

- Привести `pom.xml` в порядок: Java 21, Spring 6.1+, war-packaging (уже есть).
- Добавить зависимости: `spring-webmvc`, `spring-jdbc` / **`spring-data-jdbc`**, `spring-context`,
  `spring-test`, `jakarta.servlet-api` (provided), Jackson (`jackson-databind`, `jackson-datatype-jsr310`),
  **PostgreSQL JDBC driver** (runtime), **H2** (test), **Lombok**.
- Добавить тестовые: `junit-jupiter`, `spring-test`, `mockito` (опц.), `hamcrest`.
- Плагины: `maven-compiler-plugin` (release 21), `maven-war-plugin`, `maven-surefire-plugin`.
- **Коммит:** «chore: configure Maven dependencies and build».

### Этап 2 — Доменная модель и схема БД

- Пакет `model`: `Post` (id, title, text, tags, likesCount, commentsCount, image?),
  `Comment` (id, text, postId).
- Хранение тегов: отдельная таблица `post_tags` (`post_id`, `tag`) либо связь через `@MappedCollection`.
- SQL-скрипт схемы для **PostgreSQL**: `posts`, `comments` (FK `post_id` → `posts(id)` ON DELETE CASCADE),
  `post_tags`. Отдельный `schema.sql` (совместимый с H2) для тестов.
- **Коммит:** «feat: add domain model and PostgreSQL schema».

### Этап 3 — Слой DAO (репозитории)

- Пакет `repository`: `PostRepository`, `CommentRepository` (Spring Data JDBC `CrudRepository`
  или `JdbcTemplate`).
- Методы: CRUD, инкремент лайков, подсчёт комментариев, поиск/пагинация по title+tags.
- **Коммит:** «feat: implement DAO layer».

### Этап 4 — Слой сервисов

- Пакет `service`: `PostService`, `CommentService`.
- Бизнес-логика: обрезка text до 128 символов + `…` для списка; парсинг строки поиска
  (`#теги` + подстрока, «И»); пагинация (`hasPrev/hasNext/lastPage`); лайки; каскадное удаление;
  работа с картинками.
- DTO для запросов/ответов по JSON-схемам ТЗ.
- **Коммит:** «feat: implement service layer».

### Этап 5 — Слой контроллеров (REST)

- Пакет `controller`: `PostController`, `CommentController` (или один `PostController`).
- Реализовать все 14 эндпоинтов, `@RestController`, маппинг DTO ↔ модель.
- Multipart-обработка картинки (`MultipartFile`, field `image`), отдача байтов с корректным `Content-Type`.
- Обработка ошибок (404/400), `@ControllerAdvice` (опц.).
- **Коммит:** «feat: implement REST controllers».

### Этап 6 — Конфигурация Spring и интеграция с сервлет-контейнером

- Java-конфиг: `WebApplicationConfig` (`@EnableWebMvc`, сканирование пакетов), `PersistenceConfig`
  (DataSource, `spring-data-jdbc`), CORS для фронта (`localhost:80`).
- Настройка интеграции с контейнером: `web.xml` + `AbstractAnnotationConfigDispatcherServletInitializer`
  (Java) **или** классический `web.xml` с `ContextLoaderListener`/`DispatcherServlet`
  (по ТЗ нужно «прописать классы, которые поднимают контекст»).
- DataSource: **PostgreSQL** (host, port, db, user, password — через параметры/переменные окружения,
  не хардкодить пароль). Для тестов — **H2** (in-memory) через отдельный test-профиль/конфиг.
- **Коммит:** «feat: add Spring configuration and servlet integration».

### Этап 7 — Сборка WAR и деплой

- `mvn clean package` → `my_blog-back-app.war`.
- Поднять PostgreSQL (например, через `docker-compose` или локально), накатить схему.
- Запуск WAR в Tomcat/Jetty локально, проверка `http://localhost:8080`.
- Настроить фронт (Nginx/Docker) на бэкенд, прогнать сценарии из ТЗ
  (создание/редактирование/лайк/комментарии/поиск/пагинация/картинки).
- **Коммит:** «chore: configure war packaging and deploy».

### Этап 8 — Тесты

- **Юнит-тесты** сервисов (Mockito или с контекстом) — обрезка текста, парсинг поиска, пагинация.
- **Интеграционные тесты сервис↔модель** через Spring TestContext (`@ContextConfiguration`,
  `@SpringJUnitConfig`).
- **MVC-тесты**: `@WebMvcTest`-аналог (MockMvc из `spring-test`), проверка всех эндпоинтов.
- **DAO-тесты**: на **embedded H2 in-memory** (по требованию ТЗ).
- Кэширование контекстов: общий базовый класс/конфиг для повторного использования контекста.
- **Коммит:** «test: add unit and integration tests».

### Этап 9 — README и финализация

- `README.md`: описание, стек, структура, как собрать (`mvn clean package`), запустить тесты,
  задеплоить в контейнер, запустить и пользоваться, ссылки на эндпоинты.
- Проверка «зелёных» тестов, `mvn clean verify`.
- Rebase/merge веток, финальный push в `main` через PR.
