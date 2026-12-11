# Каталог книг з відгуками

Багатомодульний Maven-проєкт:

- `core` - доменні класи (Book, Comment, Page, PageRequest), порти репозиторіїв і сервіси з правилами
- `persistence` - JPA/Hibernate: сутності, репозиторії Spring Data і адаптери, які реалізують порти з `core`. Схему БД веде Flyway
- `web` - Spring MVC: контролери, шаблони Thymeleaf і FreeMarker, REST API, Spring Security, листи, AOP

Залежності йдуть тільки так: `web -> core`, `persistence -> core`. `web` бачить `persistence` лише в пакеті `config`, де все збирається докупи.

## Запуск

JDK 21, Maven 3.9.

```
mvn clean install
java -jar web/target/app.jar
```

Відкрити http://localhost:8080/ і увійти як `admin` / `admin123` або `olena` / `olena123`.

Кожна лабораторна лежить в окремій гілці: `lab1`, `lab2`, `lab3-javalin`, `lab4` ... `lab10`, `deploy`. Нижче описано все від останньої лаби до першої.

## Розгортання на Render (гілка deploy)

### Як усе влаштовано

- код лежить на GitHub, гілка `deploy`
- Render сам збирає Docker-образ з `Dockerfile` у корені і запускає його як Web Service
- база - окремий сервіс PostgreSQL на Render
- застосунок дізнається адресу, логін і пароль бази тільки зі змінних середовища, у коді їх немає
- схему в PostgreSQL створює Flyway при старті, Hibernate лише звіряє її (`ddl-auto=validate`)
- GitHub Actions (`.github/workflows/ci.yml`) на кожен push ганяє `mvn test` і збирає `app.jar`

### Профілі

| Профіль | База | Коли |
|---|---|---|
| без профілю | H2 у файлі `./data/books` | локально, нічого ставити не треба |
| `prod` | PostgreSQL | Docker і Render |

Змінні для `prod`:

| Змінна | Приклад |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://dpg-xxxx-a:5432/mpf_labs` |
| `SPRING_DATASOURCE_USERNAME` | `mpf_user` |
| `SPRING_DATASOURCE_PASSWORD` | пароль з Render |
| `PORT` | Render ставить сам |
| `APP_BASE_URL` | `https://mpf-labs.onrender.com` |
| `MAIL_ENABLED`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `APP_MAIL_ADMIN` | якщо потрібна пошта |

Замість `SPRING_DATASOURCE_*` можна дати окремо `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` (так робить `render.yaml`).

Увага: Render показує Internal Database URL у вигляді `postgresql://user:pass@host/db`. Для Java треба переписати його як `jdbc:postgresql://host:5432/db`, а логін і пароль покласти в окремі змінні.

### Локально з PostgreSQL

```
mvn clean package -pl web -am -DskipTests
docker build -t mpf-labs-web .
docker run -p 8080:8080 -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/mpf_labs -e SPRING_DATASOURCE_USERNAME=mpf_user -e SPRING_DATASOURCE_PASSWORD=mpf_pass mpf-labs-web
```

### Кроки на Render

1. New - PostgreSQL, назва `mpf-labs-db`, база `mpf_labs`, план Free. Після створення скопіювати Internal Database URL, логін і пароль.
2. New - Web Service - підключити репозиторій `MPF_Labs`, гілка `deploy`, Runtime: Docker, Dockerfile Path: `./Dockerfile`.
3. У розділі Environment додати змінні з таблиці вище (`SPRING_PROFILES_ACTIVE=prod` вже стоїть у Dockerfile).
4. Health Check Path: `/actuator/health`.
5. Deploy. У логах має бути `Successfully applied 3 migrations` і `Started AppInit`.

Або простіше: New - Blueprint і вибрати цей репозиторій, Render прочитає `render.yaml` і створить і базу, і сервіс разом.

### Actuator

| Адреса | Хто бачить |
|---|---|
| `/actuator/health` | усі (`{"status":"UP"}`), адмін бачить деталі: стан бази і диска |
| `/actuator/info` | усі: назва, версія, Java, ОС |
| `/actuator/metrics`, `/actuator/flyway`, `/actuator/env`, `/actuator/loggers`, `/actuator/beans`, `/actuator/mappings` | тільки ADMIN |

```
curl https://mpf-labs.onrender.com/actuator/health
curl -u admin:admin123 https://mpf-labs.onrender.com/actuator/health
curl -u admin:admin123 https://mpf-labs.onrender.com/actuator/metrics/http.server.requests
```

## Винятки, AOP і тести (гілка lab10)

### Власні винятки в `core`

| Виняток | Коли | HTTP |
|---|---|---|
| `InvalidCommentDeleteException` | `bookId` або `commentId` не більші за 0, не передано `createdAt` | 400 |
| `CommentTooOldException` | відгуку більше 24 годин | 400 |
| `BookNotFoundException` | книги з таким id немає | 404 |
| `BadCommentTextException` | порожній текст, більше 1000 символів або заборонене слово | 400 |

`CommentService.delete(bookId, commentId, createdAt)` спочатку все перевіряє і тільки потім викликає `repo.delete(...)`. `CommentService.checkText(...)` перевіряє текст нового відгуку.

### Обробка помилок

- `GlobalApiExceptionHandler` (`@RestControllerAdvice`) - для REST-контролерів, відповідь завжди `{"error": "...", "status": ..., "path": ..., "timestamp": ...}`
- `PageExceptionHandler` (`@ControllerAdvice`) - для HTML-сторінок. Проблеми з видаленням відгуку - редірект на `/oops` з повідомленням, інше - сторінка помилки з кодом

Перевірка:

```
curl -u admin:admin123 -X POST "http://localhost:8080/comments/delete?bookId=1&commentId=1&createdAt=2024-01-01T00:00:00Z"
{"error":"Коментар створено більше ніж 24 години тому і не може бути видалений","status":400,...}
```

### AOP

- `CommentServiceLoggingAspect` - `@Around` на `CommentService.delete(..)`: пише параметри, час і помилку, виняток далі не ковтає
- `ServiceTimingAspect` - міряє час усіх методів `sumdu.edu.ua.core.service..*`, повільніші за 300 мс пише як WARN, решту як DEBUG

### Тести

```
mvn test
```

- `core/.../CommentServiceTest` - JUnit 5 + Mockito, 11 тестів: неправильні id, немає дати, старий відгук, нормальне видалення, межа рівно 24 години, порожній/довгий текст, заборонене слово, неіснуюча книга
- `web/.../CommentDeleteExceptionIT` - `@SpringBootTest` + MockMvc, `CommentService` замінено через `@MockBean`. Перевіряє, що винятки з `core` стають правильними HTTP-відповідями (400, 404), а також 403 для USER і 401 для гостя
- `NewBookTemplateTest` - шаблон листа
- ArchUnit-тести в кожному модулі

## Вхід, ролі і доступ (гілка lab9)

Spring Security. Користувачі лежать у таблиці `users`, паролі в BCrypt. Міграція `V3__security.sql` додає колонки `enabled`, `confirm_code` і ставить паролі тестовим акаунтам:

| Логін | Пароль | Роль |
|---|---|---|
| admin | admin123 | ADMIN |
| olena | olena123 | USER |
| petro | petro123 | USER |

Хто що може:

| | Гість | USER | ADMIN |
|---|---|---|---|
| `/login`, `/register` | так | так | так |
| дивитись книги і відгуки | ні, кидає на `/login` | так | так |
| писати відгук | ні | так | так |
| додавати книги, видаляти відгуки | ні | ні, 403 | так |
| `/api/**` | 401 | тільки GET і новий відгук | усе |
| `/h2-console` | ні | ні | так |

Що де:

- `web.security.SecurityConfig` - правила доступу, форма входу `/login`, вихід на `/login?logout`, HTTP Basic для API, 401 для API замість редіректу, своя сторінка `/403`
- `core.service.AppUserDetailsService` - своя реалізація `UserDetailsService`, бере користувача з БД через порт
- `core.service.UserService` - реєстрація (перевірка логіна, пароля, дублікатів, хешування) і підтвердження акаунта
- `@PreAuthorize` на методах `CatalogService.add`, `CommentService.add` і `CommentService.delete` - друга лінія захисту, навіть якщо хтось обійде URL-правила
- `web.security.SecurityAudit` - пише в лог `security.audit` вхід, невдалий вхід, вихід і відмови в доступі
- у шаблонах `sec:authorize` ховає кнопки адміна від звичайних користувачів, у шапці видно ім'я (`sec:authentication="name"`) і кнопку «Вийти»

Реєстрація: `/register`. Якщо пошта вимкнена (`MAIL_ENABLED=false`), акаунт одразу активний. Якщо увімкнена - акаунт неактивний, поки не перейти за посиланням `/confirm?code=...` з листа.

API з Postman або curl:

```
curl -i http://localhost:8080/api/books                       # 401
curl -u olena:olena123 http://localhost:8080/api/books        # 200
curl -u olena:olena123 -X POST -H "Content-Type: application/json" -d "{\"title\":\"X\",\"author\":\"Y\",\"pubYear\":2000}" http://localhost:8080/api/books   # 403
curl -u admin:admin123 -X POST -H "Content-Type: application/json" -d "{\"title\":\"X\",\"author\":\"Y\",\"pubYear\":2000}" http://localhost:8080/api/books   # 201
```

## База через JPA і Flyway (гілка lab8)

JDBC-коду більше немає ніде. У `persistence`:

- `entity` - `BookEntity`, `UserEntity`, `CommentEntity`. Книга і користувач мають `@OneToMany` на відгуки (`cascade = ALL`, `orphanRemoval`), відгук має два `@ManyToOne` з `FetchType.LAZY`
- `repository` - `BookRepository`, `UserRepository`, `CommentRepository` (є `findByUserId`)
- `adapter` - `JpaCatalogAdapter`, `JpaCommentAdapter`, `JpaUserAdapter`: перетворюють сутності в доменні класи `core`, тут же `@Transactional`
- `db/migration/V1__init.sql` - таблиці `books`, `users`, `comments` із зовнішніми ключами
- `db/migration/V2__sample_data.sql` - тестові книги, користувачі (`admin`, `olena`, `petro`) і кілька відгуків

`spring.jpa.hibernate.ddl-auto=none`, тобто схему створює тільки Flyway. SQL-запити Hibernate видно в консолі (`show-sql`).

Нова сторінка `/users/{id}/comments` - усі відгуки одного користувача, зроблена на FreeMarker (`templates/user-comments.ftlh`). На сторінці книги ім'я автора відгуку веде туди.

### H2 Console

http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:file:./data/books;AUTO_SERVER=TRUE` (шлях відносно папки, звідки запускали)
- User: `sa`, пароль порожній

## Листи на FreeMarker (гілка lab7)

Після того як книгу додали через форму `/books/add`, застосунок шле HTML-лист про нову книгу.

- `mail-templates/new_book.ftl` - шаблон листа: назва, автор, рік, дата додавання, логотип з GitHub, позначка «Раритетне видання!» для книг до 2000 року, кнопка і підвал
- `EmailFreemarkerConfig` - окрема конфігурація FreeMarker тільки для листів
- `EmailTemplateProcessor` - рендерить шаблон у рядок
- `MailService` - збирає модель, рендерить і відправляє через `JavaMailSender`

Сторінки сайту лишились на Thymeleaf.

### Як увімкнути пошту

Паролів у коді немає, все задається змінними середовища:

| Змінна | Що це |
|---|---|
| `MAIL_ENABLED` | `true`, щоб реально слати листи |
| `MAIL_USERNAME` | ваша адреса Gmail |
| `MAIL_PASSWORD` | 16-символьний App Password (Google Account - Security - App passwords, потрібна двофакторка) |
| `MAIL_TO` | куди слати лист |

Windows PowerShell:

```
$env:MAIL_ENABLED="true"
$env:MAIL_USERNAME="you@gmail.com"
$env:MAIL_PASSWORD="xxxx xxxx xxxx xxxx"
$env:MAIL_TO="you@gmail.com"
java -jar web/target/web.war
```

Якщо пошта вимкнена або Gmail не пустив, книга все одно зберігається, а в лозі буде рядок про те, що лист не пішов.

Подивитись, як виглядає лист, можна без пошти: http://localhost:8080/mail/preview/1

## Сторінки на Thymeleaf (гілка lab6)

| Адреса | Шаблон | Що там |
|---|---|---|
| `/books` | `books.html` | список книг, пошук, сортування, сторінки. Якщо нічого немає - напис «Немає книг» (`th:if` / `th:unless`) |
| `/books/{id}` | `book.html` | книга, відгуки, форма відгуку, кнопка видалення |
| `/books/add` | `book-form.html` | форма нової книги, поля прив'язані до `BookForm` через `th:object` і `th:field`, помилки біля полів |
| будь-яка помилка | `error.html` | 400 / 404 / 409 з поясненням |

Шапка, підвал і `<head>` винесені в `templates/fragments/header.html` і підключаються через `th:replace`.

Тексти інтерфейсу лежать у `messages.properties` (українська) і `messages_en.properties` (англійська). Мова береться із заголовка `Accept-Language` браузера, а ще її можна перемкнути посиланнями UA / EN у шапці (параметр `?lang=en`, запам'ятовується в cookie).

Перевірити переклад з консолі:

```
curl -H "Accept-Language: en" http://localhost:8080/books
```

JSON API нікуди не зникло, тільки переїхало на `/api/...`.

## JSON API (`/api`)

Сервлетів більше немає, запити розбирає `DispatcherServlet`, а обробляють `@RestController`-и з пакета `web.controller`. MVC налаштовано вручну в `WebConfig` (`@EnableWebMvc`): конвертери JSON і роздача статичних сторінок.

| Метод | Адреса | Відповідь |
|---|---|---|
| GET | `/api/books?q=&page=0&size=5&sort=title` | сторінка книг. `sort`: id, title, author, pubYear, з мінусом спереду - у зворотному порядку |
| GET | `/api/books/{id}` | книга і її відгуки |
| POST | `/api/books` | нова книга, JSON `{"title","author","pubYear"}`, 201 |
| GET | `/api/books/{id}/comments` | відгуки до книги |
| POST | `/api/comments` | новий відгук від поточного користувача, JSON `{"bookId","text"}`, 201 |
| DELETE | `/api/books/{id}/comments/{commentId}` | видалити відгук, 204. Старший за 24 години - 409 |
| GET | `/api/info` | назва застосунку і кількість книг |

Приклади:

```
curl -u olena:olena123 "http://localhost:8080/api/books?q=жадан"
curl -u olena:olena123 http://localhost:8080/api/books/1
curl -X POST -H "Content-Type: application/json" -u olena:olena123 -d "{\"bookId\":1,\"text\":\"Класна\"}" http://localhost:8080/api/comments
```

Помилки API ловить `ApiExceptionHandler` (`@RestControllerAdvice`), а помилки сторінок - `PageExceptionHandler` і завжди віддає один формат:

```json
{"status":404,"error":"Not Found","message":"Book 999 not found","path":"/api/books/999","timestamp":"..."}
```

400 - кривий параметр або пусте поле, 404 - немає такої книги/відгуку чи адреси, 405 - не той метод, 409 - відгук уже не можна видалити, 500 - щось з базою.

## Логи

- INFO - нова книга, новий відгук, видалення
- WARN - усі відповіді 4xx
- ERROR - 5xx разом зі стектрейсом

## Spring Boot (гілка lab4)

Сервлети лишились, але тепер їх створює і реєструє Spring (`ServletConfig`), а залежності приходять через конструктор. `web.xml` більше немає.

- `@Repository` - JDBC-репозиторії в `persistence`
- `@Configuration` + `@Bean` - `ServiceConfig` (сервіси з `core`, `Clock`), `ServletConfig` (сервлети і фільтр), `DatabaseConfig` (створення схеми)
- `@Service` - `StatsService`
- `@Component` - `StartupReport`, тут ін'єкція через поля (`@Autowired`) і `@PostConstruct` / `@PreDestroy`
- `@ConfigurationProperties` - `AppProperties`, читає `app.*` з `application.yml`

Запуск:

```
mvn clean install
java -jar web/target/web.war
```

або `cd web` і `mvn spring-boot:run`.

Після старту в лозі видно, які наші біни піднялись. Додатково є `GET /info` - назва застосунку з налаштувань і кількість книг.

## Тести

`mvn test` запускає ArchUnit-перевірки в кожному модулі і тест правила 24 годин.
