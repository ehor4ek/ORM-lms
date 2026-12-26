# orm-lms

Учебная платформа: Spring Boot 3 + Hibernate/JPA + PostgreSQL. Курсы → модули → уроки → задания, тесты, записи на курс.

## Запуск
Нужны Java 17+, Maven, Docker (для БД).

```bash
cp .env.example .env              # поменять DB_PASSWORD
docker compose up -d              # PostgreSQL в контейнере
set -a; source .env; set +a       # экспорт DB_* для приложения (Windows: задать $env:DB_PASSWORD вручную)
mvn spring-boot:run
```

Профиль `dev` включён по умолчанию: схема создаётся Hibernate (`ddl-auto=update`), на пустой БД `DataSeeder` кладёт демо-данные.
Приложение: http://localhost:8080/api/courses

### БД
```bash
docker compose ps                 # статус (healthy когда готова)
docker compose logs -f db         # логи
docker compose stop               # остановить, данные сохранятся
docker compose down -v            # снести вместе с данными (демо-данные зальются заново)
docker exec -it lms-db psql -U lms -d lms
```
Данные лежат в volume `lms-db-data`.

Свой PostgreSQL без Docker: создать базу и пользователя, задать `DB_URL`, `DB_USER`, `DB_PASSWORD`
(по умолчанию `jdbc:postgresql://localhost:5432/lms`, `lms`).

## Тесты
```bash
mvn test
```
Профиль `test`, H2 в памяти (режим PostgreSQL), Docker и PostgreSQL не нужны.

## Структура
`entity` · `repository` · `service` · `web` (REST) · `dto` · `exception` (ControllerAdvice)

## Модель (17 сущностей)
User, Profile, Category, Course, Tag, CourseModule, Lesson, Assignment, Submission, Quiz, Question, AnswerOption, QuizSubmission, Enrollment, Certificate, CourseReview, Announcement.

- 1-1: User–Profile, CourseModule–Quiz, Enrollment–Certificate
- 1-M: Category→Course, Course→CourseModule→Lesson→Assignment→Submission, Quiz→Question→AnswerOption и др.
- M-M: Student↔Course через Enrollment; Course↔Tag через `course_tag`
- `Module` из схемы назван `CourseModule` (конфликт с `java.lang.Module`)
- Все связи LAZY, `open-in-view=false`

## Каскады / удаление
- Курс → каскадом модули, уроки, задания, решения, тест, отзывы
- Курс со студентами, преподаватель с курсами, категория с курсами → 409
- Пользователь → каскадом профиль, записи, решения, результаты тестов, отзывы

## Lazy
- Сервисы мапят в DTO внутри транзакции
- `@EntityGraph` в `CourseRepository` для category/teacher/modules; `@BatchSize` на уроках
- `LazyLoadingTest` показывает `LazyInitializationException` вне транзакции и фикс через EntityGraph

## REST
| | |
|---|---|
| `POST/GET /api/users`, `GET/PUT/DELETE /api/users/{id}` | пользователи |
| `PUT /api/users/{id}/profile` | профиль |
| `GET /api/users/{id}/enrollments` · `/assignments` · `/quiz-results` | курсы, решения, тесты студента |
| `POST/GET /api/categories`, `DELETE /api/categories/{id}` | категории |
| `POST/GET /api/courses` (`?categoryId=`), `GET/PUT/DELETE /api/courses/{id}` | курсы |
| `POST /api/courses/{id}/modules`, `PUT/DELETE /api/modules/{id}` | модули |
| `POST /api/modules/{id}/lessons`, `PUT/DELETE /api/lessons/{id}` | уроки |
| `POST/DELETE /api/courses/{id}/enroll?user=` | запись / отписка |
| `POST /api/courses/{id}/complete?user=` | завершить курс, сертификат |
| `GET /api/courses/{id}/students` | студенты курса |
| `POST/GET /api/courses/{id}/reviews`, `DELETE /api/reviews/{id}` | отзывы |
| `POST/GET /api/courses/{id}/announcements` | объявления |
| `POST /api/lessons/{id}/assignments`, `GET/PUT/DELETE /api/assignments/{id}` | задания |
| `POST /api/assignments/{id}/submit` | сдать решение |
| `GET /api/assignments/{id}/submissions`, `PUT /api/submissions/{id}/grade` | проверка |
| `POST /api/modules/{id}/quiz`, `GET/DELETE /api/quizzes/{id}` | тест |
| `POST /api/quizzes/{id}/take`, `GET /api/quizzes/{id}/results` | прохождение, результаты |

Ошибки: 400 валидация, 404 не найдено, 409 конфликт/дубликат, 500 прочее. Формат: `{timestamp,status,error,message,details}`.

Пример:
```bash
curl -X POST "localhost:8080/api/courses/1/enroll?user=2"
curl -X POST localhost:8080/api/quizzes/1/take -H 'Content-Type: application/json' \
  -d '{"studentId":2,"answers":{"1":[1]}}'
```
Тест считается пройденным при ≥ 60%; вопрос засчитывается только при точном совпадении выбранных вариантов.