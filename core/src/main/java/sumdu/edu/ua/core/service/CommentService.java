package sumdu.edu.ua.core.service;

import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.BadCommentTextException;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CommentService {

    public static final Duration DELETE_WINDOW = Duration.ofHours(24);
    public static final int MAX_TEXT = 1000;
    public static final Set<String> BANNED_WORDS = Set.of("казино", "ставки", "spam");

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

    public Comment get(long bookId, long commentId) {
        return repo.findById(bookId, commentId)
                .orElseThrow(() -> new NotFoundException("Коментар " + commentId + " не знайдено"));
    }

    @Transactional
    @PreAuthorize("isAuthenticated()")
    public Comment add(long bookId, String author, String text) {
        if (author == null || author.isBlank()) {
            throw new ValidationException("author is required");
        }
        String clean = checkText(text);
        checkBook(bookId);
        return repo.add(bookId, author.trim(), clean);
    }

    public String checkText(String text) {
        if (text == null || text.isBlank()) {
            throw new BadCommentTextException("Текст коментаря порожній");
        }
        String clean = text.trim();
        if (clean.length() > MAX_TEXT) {
            throw new BadCommentTextException("Коментар довший за " + MAX_TEXT + " символів");
        }
        String lower = clean.toLowerCase(Locale.ROOT);
        for (String word : BANNED_WORDS) {
            if (lower.contains(word)) {
                throw new BadCommentTextException("Коментар містить заборонене слово: " + word);
            }
        }
        return clean;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long bookId, long commentId, Instant createdAt) {
        if (bookId <= 0 || commentId <= 0) {
            throw new InvalidCommentDeleteException("bookId і commentId мають бути більші за нуль");
        }
        if (createdAt == null) {
            throw new InvalidCommentDeleteException("Не вказано дату створення коментаря");
        }
        if (isTooOld(createdAt)) {
            throw new CommentTooOldException();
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
            throw new BookNotFoundException(bookId);
        }
    }
}
