package sumdu.edu.ua.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Controller
public class UsersController {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.of("Europe/Kyiv"));

    private final CommentService commentService;
    private final UserService userService;

    public UsersController(CommentService commentService, UserService userService) {
        this.commentService = commentService;
        this.userService = userService;
    }

    @GetMapping("/users/{id}/comments")
    public String userComments(@PathVariable Long id, Model model) {
        var user = userService.findById(id);
        var comments = commentService.getCommentsByUser(id).stream()
                .map(c -> Map.of(
                        "createdAt", DATE.format(c.getCreatedAt()),
                        "text", c.getText(),
                        "bookId", c.getBookId(),
                        "bookTitle", c.getBookTitle()))
                .toList();
        model.addAttribute("comments", comments);
        model.addAttribute("username", user.getUsername());
        return "user-comments";
    }
}
