package sumdu.edu.ua.web.http;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.error.BadRequestException;
import sumdu.edu.ua.web.error.ErrorFilter;

import java.io.IOException;
import java.util.Map;

public class BooksServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(BooksServlet.class);

    private final CatalogService catalog;
    private final CommentService comments;
    private final AppProperties props;

    public BooksServlet(CatalogService catalog, CommentService comments, AppProperties props) {
        this.catalog = catalog;
        this.comments = comments;
        this.props = props;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String[] parts = parts(req);
        if (parts.length == 0) {
            list(req, resp);
        } else if (parts.length == 1) {
            long id = Params.id(parts[0], "id");
            Book book = catalog.get(id);
            var list = comments.list(id, new PageRequest(0, props.commentsOnPage()));
            Json.send(resp, 200, Map.of("book", book, "comments", list));
        } else if (parts.length == 2 && parts[1].equals("comments")) {
            long id = Params.id(parts[0], "id");
            int page = Params.intOr(req.getParameter("page"), 0, "page");
            int size = Params.intOr(req.getParameter("size"), props.commentsOnPage(), "size");
            Json.send(resp, 200, comments.list(id, new PageRequest(page, size)));
        } else {
            notFound(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String[] parts = parts(req);
        if (parts.length == 0) {
            JsonNode body = readJson(req);
            Book saved = catalog.add(text(body, "title"), text(body, "author"),
                    body.path("pubYear").asInt(0));
            log.info("New book #{} '{}'", saved.getId(), saved.getTitle());
            Json.send(resp, 201, saved);
        } else if (parts.length == 2 && parts[1].equals("comments")) {
            long bookId = Params.id(parts[0], "id");
            var comment = comments.add(bookId, req.getParameter("author"), req.getParameter("text"));
            log.info("New comment #{} for book {} from '{}', length {}",
                    comment.getId(), bookId, comment.getAuthor(), comment.getText().length());
            Json.send(resp, 201, comment);
        } else {
            notFound(req, resp);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String[] parts = parts(req);
        if (parts.length == 3 && parts[1].equals("comments")) {
            long bookId = Params.id(parts[0], "id");
            long commentId = Params.id(parts[2], "commentId");
            comments.delete(bookId, commentId);
            log.info("Deleted comment #{} of book {}", commentId, bookId);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            notFound(req, resp);
        }
    }

    private void list(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int page = Params.intOr(req.getParameter("page"), 0, "page");
        int size = Params.intOr(req.getParameter("size"), props.pageSize(), "size");
        String sort = req.getParameter("sort");
        boolean desc = false;
        if (sort == null || sort.isBlank()) {
            sort = "id";
        } else if (sort.startsWith("-")) {
            desc = true;
            sort = sort.substring(1);
        }
        var result = catalog.search(req.getParameter("q"), new PageRequest(page, size, sort, desc));
        Json.send(resp, 200, result);
    }

    private String[] parts(HttpServletRequest req) {
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            return new String[0];
        }
        return path.substring(1).split("/");
    }

    private JsonNode readJson(HttpServletRequest req) {
        try {
            return Json.MAPPER.readTree(req.getInputStream());
        } catch (Exception e) {
            throw new BadRequestException("Body must be valid JSON");
        }
    }

    private String text(JsonNode body, String field) {
        return body.hasNonNull(field) ? body.get(field).asText() : null;
    }

    private void notFound(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        log.warn("{} {} -> 404", req.getMethod(), req.getRequestURI());
        ErrorFilter.write(resp, 404, "No such address", req.getRequestURI());
    }
}
