package sumdu.edu.ua.web.controller.api;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Instant;
import java.util.Map;

@RestController
public class CommentsController {

    private final CommentService commentService;

    public CommentsController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/comments/delete")
    public Map<String, Object> delete(@RequestParam long bookId,
                                      @RequestParam long commentId,
                                      @RequestParam(required = false)
                                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAt) {
        commentService.delete(bookId, commentId, createdAt);
        return Map.of("deleted", commentId, "bookId", bookId);
    }
}
