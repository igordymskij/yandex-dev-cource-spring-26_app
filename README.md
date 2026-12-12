# my-blog-back-app

Бэкенд приложения-блога на **Spring Framework** (без Spring Boot). Предоставляет REST API для
управления постами, комментариями, лайками и картинками постов. Фронтенд (React + Nginx) обращается
к бэкенду по REST.

## Стек

- **Java 21**
- **Spring Framework 6.1+** (`spring-webmvc`, `spring-context`, Spring Data JDBC)
- **Servlet-контейнер:** Tomcat / Jetty
- **Сборка:** Maven (упаковка в `war`)
- **БД:** PostgreSQL (основная), H2 (in-memory для тестов)
- **Тесты:** JUnit 5, Spring TestContext Framework

## Функциональность

- CRUD постов (создание, чтение, редактирование, удаление).
- Пагинация и поиск постов (по подстроке названия и по тегам).
- Лайки постов (инкремент счётчика).
- Загрузка и получение картинки поста.
- CRUD комментариев к постам.

## API

Бэкенд доступен на `http://localhost:8080`.

| Метод  | Путь                              | Назначение                                     |
|--------|-----------------------------------|------------------------------------------------|
| GET    | `/api/posts?search=&pageNumber=&pageSize=` | Список постов (пагинация + поиск)     |
| POST   | `/api/posts/{id}`                 | Получить один пост                             |
| POST   | `/api/posts`                      | Создать пост                                   |
| PUT    | `/api/posts/{id}`                 | Редактировать пост                             |
| DELETE | `/api/posts/{id}`                 | Удалить пост и его комментарии                 |
| POST   | `/api/posts/{id}/likes`           | Добавить лайк, вернуть новое число             |
| PUT    | `/api/posts/{id}/image`           | Загрузить картинку поста                       |
| GET    | `/api/posts/{id}/image`           | Получить картинку поста                        |
| GET    | `/api/posts/{id}/comments`        | Список комментариев поста                      |
| GET    | `/api/posts/{id}/comments/{cid}`  | Получить комментарий                           |
| POST   | `/api/posts/{id}/comments`        | Добавить комментарий                           |
| PUT    | `/api/posts/{id}/comments/{cid}`  | Редактировать комментарий                      |
| DELETE | `/api/posts/{id}/comments/{cid}`  | Удалить комментарий                            |

## Сборка и запуск

> Раздел будет дополнен: инструкции по сборке `war`, запуску тестов, настройке PostgreSQL
> и деплою в сервлет-контейнер.

```bash
# сборка war
mvn clean package

# запуск тестов
mvn test
```

## Структура проекта

```
src/main/java/...     — код бэкенда (слои controller / service / repository / model)
src/main/resources/   — конфигурация, SQL-скрипты
src/main/webapp/      — web.xml, статические ресурсы
src/test/java/...     — тесты
```
