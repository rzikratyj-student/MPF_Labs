package sumdu.edu.ua.web.dto;

public record CommentRequest(Long bookId, String author, String text) {
}
