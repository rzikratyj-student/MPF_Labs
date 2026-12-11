package sumdu.edu.ua.core.service;

import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.ConflictException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class CommentService {

    public static final Duration DELETE_WINDOW = Duration.ofHours(24);

    private final CommentRepositoryPort repo;
    private final CatalogRepositoryPort books;
    private final Clock clock;

    public CommentService(CommentRepositoryPort repo, CatalogRepositoryPort books) {
        this(repo, books, Clock.systemUTC());
    }

    public CommentService(CommentRepositoryPort repo, CatalogRepositoryPort books, Clock clock) {
        this.repo = repo;
        this.books = books;
        this.clock = clock;
    }

    public Page<Comment> list(long bookId, PageRequest request) {
        checkBook(bookId);
        return repo.list(bookId, null, null, request);
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public Comment add(long bookId, String author, String text) {
        if (author == null || author.isBlank() || text == null || text.isBlank()) {
            throw new ValidationException("author and text are required");
        }
        if (author.trim().length() > 64) {
            throw new ValidationException("author is longer than 64 chars");
        }
        if (text.trim().length() > 1000) {
            throw new ValidationException("text is longer than 1000 chars");
        }
        checkBook(bookId);
        return repo.add(bookId, author.trim(), text.trim());
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long bookId, long commentId) {
        Comment comment = repo.findById(bookId, commentId)
                .orElseThrow(() -> new NotFoundException("Comment " + commentId + " not found"));
        if (isTooOld(comment.getCreatedAt())) {
            throw new ConflictException("Comment is older than 24 hours and can not be deleted");
        }
        repo.delete(bookId, commentId);
    }

    public List<Comment> getCommentsByUser(long userId) {
        return repo.findByUser(userId);
    }

    boolean isTooOld(Instant createdAt) {
        return Duration.between(createdAt, Instant.now(clock)).compareTo(DELETE_WINDOW) > 0;
    }

    private void checkBook(long bookId) {
        if (books.findById(bookId).isEmpty()) {
            throw new NotFoundException("Book " + bookId + " not found");
        }
    }
}
