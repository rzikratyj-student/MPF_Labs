package sumdu.edu.ua.web;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.staticfiles.Location;
import io.javalin.json.JavalinJackson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.config.Beans;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.ConflictException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.web.error.ApiError;
import sumdu.edu.ua.web.http.Json;

import java.time.Instant;
import java.util.Map;

public class JavalinBookApp {

    private static final Logger log = LoggerFactory.getLogger(JavalinBookApp.class);

    public static void main(String[] args) {
        Beans.init();
        int port = Integer.parseInt(System.getProperty("port", "7000"));
        create().start(port);
        log.info("Javalin app started at http://localhost:{}/", port);
    }

    public static Javalin create() {
        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson(Json.MAPPER, false));
            config.staticFiles.add(files -> {
                files.hostedPath = "/";
                files.directory = "src/main/webapp";
                files.location = Location.EXTERNAL;
            });
            config.showJavalinBanner = false;
        });

        app.before(ctx -> ctx.attribute("start", System.nanoTime()));
        app.before("/api/*", ctx -> log.info("--> {} {}", ctx.method(), ctx.fullUrl()));
        app.after("/api/*", ctx -> {
            Long start = ctx.attribute("start");
            long ms = start == null ? 0 : (System.nanoTime() - start) / 1_000_000;
            log.info("<-- {} {} {} ({} ms)", ctx.method(), ctx.path(), ctx.status().getCode(), ms);
        });

        for (String prefix : new String[]{"/api", ""}) {
            app.get(prefix + "/books", JavalinBookApp::listBooks);
            app.get(prefix + "/books/{id}", JavalinBookApp::getBook);
            app.post(prefix + "/books", JavalinBookApp::addBook);
            app.get(prefix + "/books/{id}/comments", JavalinBookApp::listComments);
            app.post(prefix + "/books/{id}/comments", JavalinBookApp::addComment);
            app.delete(prefix + "/books/{id}/comments/{commentId}", JavalinBookApp::deleteComment);
        }

        app.exception(ValidationException.class, (e, ctx) -> error(ctx, HttpStatus.BAD_REQUEST, e.getMessage()));
        app.exception(NumberFormatException.class, (e, ctx) -> error(ctx, HttpStatus.BAD_REQUEST, "id must be a number"));
        app.exception(NotFoundException.class, (e, ctx) -> error(ctx, HttpStatus.NOT_FOUND, e.getMessage()));
        app.exception(ConflictException.class, (e, ctx) -> error(ctx, HttpStatus.CONFLICT, e.getMessage()));
        app.exception(Exception.class, (e, ctx) -> {
            log.error("Unexpected error on {} {}", ctx.method(), ctx.path(), e);
            error(ctx, HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on the server");
        });
        app.error(404, ctx -> {
            if (ctx.path().startsWith("/api")) {
                error(ctx, HttpStatus.NOT_FOUND, "No such address");
            }
        });

        return app;
    }

    private static void listBooks(Context ctx) {
        int page = ctx.queryParamAsClass("page", Integer.class).getOrDefault(0);
        int size = ctx.queryParamAsClass("size", Integer.class).getOrDefault(10);
        String sort = ctx.queryParam("sort");
        boolean desc = sort != null && sort.startsWith("-");
        if (sort == null || sort.isBlank()) {
            sort = "id";
        } else if (desc) {
            sort = sort.substring(1);
        }
        ctx.json(Beans.catalog().search(ctx.queryParam("q"), new PageRequest(page, size, sort, desc)));
    }

    private static void getBook(Context ctx) {
        long id = Long.parseLong(ctx.pathParam("id"));
        Book book = Beans.catalog().get(id);
        ctx.json(Map.of("book", book, "comments", Beans.comments().list(id, new PageRequest(0, 20))));
    }

    private static void addBook(Context ctx) {
        Book body = ctx.bodyAsClass(Book.class);
        Book saved = Beans.catalog().add(body.getTitle(), body.getAuthor(), body.getPubYear());
        log.info("New book #{} '{}'", saved.getId(), saved.getTitle());
        ctx.status(HttpStatus.CREATED).json(saved);
    }

    private static void listComments(Context ctx) {
        long id = Long.parseLong(ctx.pathParam("id"));
        int page = ctx.queryParamAsClass("page", Integer.class).getOrDefault(0);
        int size = ctx.queryParamAsClass("size", Integer.class).getOrDefault(20);
        ctx.json(Beans.comments().list(id, new PageRequest(page, size)));
    }

    private static void addComment(Context ctx) {
        long id = Long.parseLong(ctx.pathParam("id"));
        String author = ctx.formParam("author");
        String text = ctx.formParam("text");
        if (ctx.isJson()) {
            Map<?, ?> body = ctx.bodyAsClass(Map.class);
            author = (String) body.get("author");
            text = (String) body.get("text");
        }
        Comment saved = Beans.comments().add(id, author, text);
        log.info("New comment #{} for book {} from '{}', length {}",
                saved.getId(), id, saved.getAuthor(), saved.getText().length());
        ctx.status(HttpStatus.CREATED).json(saved);
    }

    private static void deleteComment(Context ctx) {
        long id = Long.parseLong(ctx.pathParam("id"));
        long commentId = Long.parseLong(ctx.pathParam("commentId"));
        Beans.comments().delete(id, commentId);
        log.info("Deleted comment #{} of book {}", commentId, id);
        ctx.status(HttpStatus.NO_CONTENT);
    }

    private static void error(Context ctx, HttpStatus status, String message) {
        if (status.getCode() < 500) {
            log.warn("{} {} -> {}: {}", ctx.method(), ctx.path(), status.getCode(), message);
        }
        ctx.status(status).json(new ApiError(status.getCode(), status.getMessage(), message, ctx.path(), Instant.now()));
    }
}
