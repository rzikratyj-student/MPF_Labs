package sumdu.edu.ua.core;

import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.ConflictException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentServiceTest {

    private final Instant now = Instant.parse("2026-12-01T12:00:00Z");
    private final FakeComments comments = new FakeComments();
    private final CommentService service = new CommentService(comments, new OneBook(),
            Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void freshCommentIsDeleted() {
        comments.saved = new Comment(5, 1, "Іра", "ok", now.minus(Duration.ofHours(2)));
        service.delete(1, 5);
        assertEquals(List.of(5L), comments.deleted);
    }

    @Test
    void oldCommentIsNotDeleted() {
        comments.saved = new Comment(5, 1, "Іра", "ok", now.minus(Duration.ofHours(25)));
        assertThrows(ConflictException.class, () -> service.delete(1, 5));
        assertTrue(comments.deleted.isEmpty());
    }

    @Test
    void emptyTextIsRejected() {
        assertThrows(ValidationException.class, () -> service.add(1, "Іра", "  "));
    }

    static class OneBook implements CatalogRepositoryPort {
        public Page<Book> search(String query, PageRequest request) {
            return new Page<>(List.of(), request, 0);
        }

        public Optional<Book> findById(long id) {
            return id == 1 ? Optional.of(new Book(1, "Кобзар", "Шевченко", 1840)) : Optional.empty();
        }

        public Book add(String title, String author, int pubYear) {
            return null;
        }
    }

    static class FakeComments implements CommentRepositoryPort {
        Comment saved;
        List<Long> deleted = new ArrayList<>();

        public Comment add(long bookId, String author, String text) {
            return null;
        }

        public Page<Comment> list(long bookId, String author, Instant since, PageRequest request) {
            return new Page<>(List.of(), request, 0);
        }

        public Optional<Comment> findById(long bookId, long commentId) {
            return Optional.ofNullable(saved);
        }

        public void delete(long bookId, long commentId) {
            deleted.add(commentId);
        }

        public List<Comment> findByUser(long userId) {
            return List.of();
        }
    }
}
