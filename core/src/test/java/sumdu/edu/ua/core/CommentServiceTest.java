package sumdu.edu.ua.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.exception.BadCommentTextException;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CommentServiceTest {

    private final Instant now = Instant.parse("2026-12-01T12:00:00Z");

    private CommentRepositoryPort repo;
    private CatalogRepositoryPort books;
    private CommentService service;

    @BeforeEach
    void setUp() {
        repo = mock(CommentRepositoryPort.class);
        books = mock(CatalogRepositoryPort.class);
        service = new CommentService(repo, books, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void zeroBookIdIsRejected() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(0, 5, now));
        verifyNoInteractions(repo);
    }

    @Test
    void negativeCommentIdIsRejected() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, -3, now));
        verifyNoInteractions(repo);
    }

    @Test
    void missingCreatedAtIsRejected() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, 5, null));
        verifyNoInteractions(repo);
    }

    @Test
    void oldCommentIsNotDeleted() {
        var ex = assertThrows(CommentTooOldException.class,
                () -> service.delete(1, 5, now.minus(Duration.ofHours(25))));
        assertEquals("Коментар створено більше ніж 24 години тому і не може бути видалений", ex.getMessage());
        verifyNoInteractions(repo);
    }

    @Test
    void freshCommentIsDeleted() {
        service.delete(1, 5, now.minus(Duration.ofHours(2)));
        verify(repo).delete(1, 5);
    }

    @Test
    void commentExactly24HoursOldCanStillBeDeleted() {
        service.delete(1, 5, now.minus(Duration.ofHours(24)));
        verify(repo).delete(1, 5);
    }

    @Test
    void emptyTextIsRejected() {
        assertThrows(BadCommentTextException.class, () -> service.add(1, "olena", "   "));
        verify(repo, never()).add(anyLong(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void tooLongTextIsRejected() {
        String text = "а".repeat(CommentService.MAX_TEXT + 1);
        assertThrows(BadCommentTextException.class, () -> service.add(1, "olena", text));
        verifyNoInteractions(repo);
    }

    @Test
    void bannedWordIsRejected() {
        var ex = assertThrows(BadCommentTextException.class,
                () -> service.add(1, "olena", "Заходьте в наше Казино"));
        assertEquals("Коментар містить заборонене слово: казино", ex.getMessage());
        verifyNoInteractions(repo);
    }

    @Test
    void commentForMissingBookIsRejected() {
        when(books.findById(7)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> service.add(7, "olena", "Гарна книга"));
        verifyNoInteractions(repo);
    }

    @Test
    void goodCommentIsSavedTrimmed() {
        when(books.findById(1)).thenReturn(Optional.of(new Book(1, "Кобзар", "Шевченко", 1840)));
        service.add(1, " olena ", "  Гарна книга  ");
        verify(repo).add(1, "olena", "Гарна книга");
    }
}
