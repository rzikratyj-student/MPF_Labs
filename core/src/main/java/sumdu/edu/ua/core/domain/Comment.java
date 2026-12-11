package sumdu.edu.ua.core.domain;

import java.time.Instant;

public class Comment {

    private final long id;
    private final long bookId;
    private final String author;
    private final String text;
    private final Instant createdAt;
    private final Long userId;
    private final String bookTitle;

    public Comment(long id, long bookId, String author, String text, Instant createdAt) {
        this(id, bookId, author, text, createdAt, null, null);
    }

    public Comment(long id, long bookId, String author, String text, Instant createdAt,
                   Long userId, String bookTitle) {
        this.id = id;
        this.bookId = bookId;
        this.author = author;
        this.text = text;
        this.createdAt = createdAt;
        this.userId = userId;
        this.bookTitle = bookTitle;
    }

    public long getId() {
        return id;
    }

    public long getBookId() {
        return bookId;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getUserId() {
        return userId;
    }

    public String getBookTitle() {
        return bookTitle;
    }
}
