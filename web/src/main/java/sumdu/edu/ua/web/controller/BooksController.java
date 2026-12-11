package sumdu.edu.ua.web.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.dto.BookForm;
import sumdu.edu.ua.web.dto.CommentForm;
import sumdu.edu.ua.web.mail.MailService;

@Controller
@RequestMapping("/books")
public class BooksController {

    private static final Logger log = LoggerFactory.getLogger(BooksController.class);

    private final CatalogService catalog;
    private final CommentService comments;
    private final AppProperties props;
    private final MailService mailService;

    public BooksController(CatalogService catalog, CommentService comments, AppProperties props,
                           MailService mailService) {
        this.catalog = catalog;
        this.comments = comments;
        this.props = props;
        this.mailService = mailService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "id") String sort,
                       Model model) {
        boolean desc = sort.startsWith("-");
        String field = desc ? sort.substring(1) : sort;
        var result = catalog.search(q, new PageRequest(Math.max(page, 0), props.pageSize(), field, desc));
        model.addAttribute("books", result.getItems());
        model.addAttribute("page", result);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        return "books";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable long id, Model model) {
        model.addAttribute("book", catalog.get(id));
        model.addAttribute("comments", comments.list(id, new PageRequest(0, props.commentsOnPage())).getItems());
        if (!model.containsAttribute("commentForm")) {
            model.addAttribute("commentForm", new CommentForm());
        }
        return "book";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("book", new BookForm());
        return "book-form";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("book") BookForm form, BindingResult errors,
                      RedirectAttributes flash) {
        if (errors.hasErrors()) {
            return "book-form";
        }
        Book saved = catalog.add(form.getTitle(), form.getAuthor(), form.getPubYear());
        log.info("New book #{} '{}' added from form", saved.getId(), saved.getTitle());
        mailService.sendNewBookEmail(saved);
        flash.addFlashAttribute("message", "book.added");
        return "redirect:/books/" + saved.getId();
    }

    @PostMapping("/{id}/comments")
    public String addComment(@PathVariable long id, @Valid @ModelAttribute("commentForm") CommentForm form,
                             BindingResult errors, Model model, Principal principal) {
        if (errors.hasErrors()) {
            model.addAttribute("book", catalog.get(id));
            model.addAttribute("comments", comments.list(id, new PageRequest(0, props.commentsOnPage())).getItems());
            return "book";
        }
        var saved = comments.add(id, principal.getName(), form.getText());
        log.info("New comment #{} for book {} from '{}', length {}",
                saved.getId(), id, saved.getAuthor(), saved.getText().length());
        return "redirect:/books/" + id;
    }

    @PostMapping("/{id}/comments/{commentId}/delete")
    public String deleteComment(@PathVariable long id, @PathVariable long commentId) {
        var comment = comments.get(id, commentId);
        comments.delete(id, commentId, comment.getCreatedAt());
        log.info("Deleted comment #{} of book {}", commentId, id);
        return "redirect:/books/" + id;
    }
}
