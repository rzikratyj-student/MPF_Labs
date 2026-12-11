package sumdu.edu.ua.web.controller.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.dto.CommentRequest;

import java.security.Principal;

@RestController
public class CommentsApiController {

    private static final Logger log = LoggerFactory.getLogger(CommentsApiController.class);

    private final CommentService comments;

    public CommentsApiController(CommentService comments) {
        this.comments = comments;
    }

    @GetMapping("/api/books/{bookId}/comments")
    public Page<Comment> list(@PathVariable long bookId,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "20") int size) {
        return comments.list(bookId, new PageRequest(page, size));
    }

    @PostMapping("/api/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public Comment add(@RequestBody CommentRequest body, Principal principal) {
        if (body.bookId() == null || body.bookId() < 1) {
            throw new ValidationException("bookId is required");
        }
        Comment saved = comments.add(body.bookId(), principal.getName(), body.text());
        log.info("New comment #{} for book {} from '{}', length {}",
                saved.getId(), saved.getBookId(), saved.getAuthor(), saved.getText().length());
        return saved;
    }

    @DeleteMapping("/api/books/{bookId}/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long bookId, @PathVariable long commentId) {
        var comment = comments.get(bookId, commentId);
        comments.delete(bookId, commentId, comment.getCreatedAt());
        log.info("Deleted comment #{} of book {}", commentId, bookId);
    }
}
