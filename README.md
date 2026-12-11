# Каталог книг з відгуками

Багатомодульний Maven-проєкт:

- `core` - доменні класи (Book, Comment, Page, PageRequest), порти репозиторіїв і сервіси з правилами
- `persistence` - реалізація портів на JDBC + H2, схема в `schema.sql`, тестові книги в `data.sql`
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

## API

| Метод | Адреса | Відповідь |
|---|---|---|
| GET | `/books?q=&page=0&size=10&sort=title` | сторінка книг. `sort`: id, title, author, pubYear, з мінусом спереду - у зворотному порядку |
| GET | `/books/{id}` | книга і її відгуки |
| POST | `/books` | нова книга, JSON `{"title","author","pubYear"}`, 201 |
| GET | `/books/{id}/comments` | відгуки до книги |
| POST | `/books/{id}/comments` | новий відгук (`author`, `text`), 201 |
| DELETE | `/books/{id}/comments/{commentId}` | видалити відгук, 204. Старший за 24 години - 409 |

Помилки завжди в одному вигляді:

```json
{"status":404,"error":"Not Found","message":"Book 999 not found","path":"/books/999","timestamp":"..."}
```

400 - кривий параметр або пусте поле, 404 - немає такої книги/відгуку, 409 - відгук уже не можна видалити, 500 - щось з базою.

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
