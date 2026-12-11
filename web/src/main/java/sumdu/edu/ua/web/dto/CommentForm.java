package sumdu.edu.ua.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CommentForm {

    @NotBlank(message = "{comment.error.author}")
    @Size(max = 64, message = "{comment.error.authorLong}")
    private String author;

    @NotBlank(message = "{comment.error.text}")
    @Size(max = 1000, message = "{comment.error.textLong}")
    private String text;

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
