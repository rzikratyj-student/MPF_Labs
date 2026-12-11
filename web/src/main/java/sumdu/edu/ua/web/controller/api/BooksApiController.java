package sumdu.edu.ua.web.controller.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.dto.BookDetails;
import sumdu.edu.ua.web.dto.BookRequest;

@RestController
@RequestMapping("/api/books")
public class BooksApiController {

    private static final Logger log = LoggerFactory.getLogger(BooksApiController.class);

    private final CatalogService catalog;
    private final CommentService comments;
    private final AppProperties props;

    public BooksApiController(CatalogService catalog, CommentService comments, AppProperties props) {
        this.catalog = catalog;
        this.comments = comments;
        this.props = props;
    }

    @GetMapping
    public Page<Book> list(@RequestParam(required = false) String q,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(required = false) Integer size,
                           @RequestParam(defaultValue = "id") String sort) {
        boolean desc = sort.startsWith("-");
        String field = desc ? sort.substring(1) : sort;
        int pageSize = size == null ? props.pageSize() : size;
        return catalog.search(q, new PageRequest(page, pageSize, field, desc));
    }

    @GetMapping("/{id}")
    public BookDetails get(@PathVariable long id) {
        Book book = catalog.get(id);
        return new BookDetails(book, comments.list(id, new PageRequest(0, props.commentsOnPage())));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book add(@RequestBody BookRequest body) {
        int year = body.pubYear() == null ? 0 : body.pubYear();
        Book saved = catalog.add(body.title(), body.author(), year);
        log.info("New book #{} '{}'", saved.getId(), saved.getTitle());
        return saved;
    }
}
