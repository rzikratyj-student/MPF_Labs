# Каталог книг з відгуками

Багатомодульний Maven-проєкт:

- `core` - доменні класи (Book, Comment, Page, PageRequest), порти репозиторіїв і сервіси з правилами
- `persistence` - JPA/Hibernate: сутності, репозиторії Spring Data і адаптери, які реалізують порти з `core`. Схему БД веде Flyway
- `web` - сервлети, фільтр помилок, сторінки `index.html` і `book.html`

Залежності йдуть тільки так: `web -> core`, `persistence -> core`. `web` бачить `persistence` лише в пакеті `config`, де все збирається докупи.

## Запуск

JDK 21, Maven 3.9.

```
mvn clean install
cd web
mvn jetty:run
```

Відкрити http://localhost:8080/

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
| POST | `/api/comments` | новий відгук, JSON `{"bookId","author","text"}`, 201 |
| DELETE | `/api/books/{id}/comments/{commentId}` | видалити відгук, 204. Старший за 24 години - 409 |
| GET | `/api/info` | назва застосунку і кількість книг |

Приклади:

```
curl "http://localhost:8080/api/books?q=жадан"
curl http://localhost:8080/api/books/1
curl -X POST -H "Content-Type: application/json" -d "{\"bookId\":1,\"author\":\"Іра\",\"text\":\"Класна\"}" http://localhost:8080/api/comments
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
