package sumdu.edu.ua.web.error;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import sumdu.edu.ua.core.exception.BookNotFoundException;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.ConflictException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;

import java.time.Instant;

@RestControllerAdvice(annotations = RestController.class)
public class GlobalApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalApiExceptionHandler.class);

    @ExceptionHandler(InvalidCommentDeleteException.class)
    public ResponseEntity<ApiError> invalidDelete(InvalidCommentDeleteException e, HttpServletRequest req) {
        log.warn("Comment delete rejected, bad data: {}", e.getMessage());
        return reply(HttpStatus.BAD_REQUEST, e.getMessage(), req);
    }

    @ExceptionHandler(CommentTooOldException.class)
    public ResponseEntity<ApiError> tooOld(CommentTooOldException e, HttpServletRequest req) {
        log.info("Comment delete rejected, comment is too old");
        return reply(HttpStatus.BAD_REQUEST, e.getMessage(), req);
    }

    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<ApiError> bookNotFound(BookNotFoundException e, HttpServletRequest req) {
        log.warn("Book not found: {}", e.getMessage());
        return reply(HttpStatus.NOT_FOUND, e.getMessage(), req);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiError> validation(ValidationException e, HttpServletRequest req) {
        return reply(HttpStatus.BAD_REQUEST, e.getMessage(), req);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> badType(MethodArgumentTypeMismatchException e, HttpServletRequest req) {
        return reply(HttpStatus.BAD_REQUEST, "Параметр " + e.getName() + " має неправильне значення '" + e.getValue() + "'", req);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> missing(MissingServletRequestParameterException e, HttpServletRequest req) {
        return reply(HttpStatus.BAD_REQUEST, "Не вказано параметр " + e.getParameterName(), req);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> badBody(HttpMessageNotReadableException e, HttpServletRequest req) {
        return reply(HttpStatus.BAD_REQUEST, "Тіло запиту порожнє або це не JSON", req);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException e, HttpServletRequest req) {
        return reply(HttpStatus.NOT_FOUND, e.getMessage(), req);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> method(HttpRequestMethodNotSupportedException e, HttpServletRequest req) {
        return reply(HttpStatus.METHOD_NOT_ALLOWED, "Метод " + e.getMethod() + " тут не підтримується", req);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> conflict(ConflictException e, HttpServletRequest req) {
        return reply(HttpStatus.CONFLICT, e.getMessage(), req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> denied(AccessDeniedException e, HttpServletRequest req) {
        return reply(HttpStatus.FORBIDDEN, "Недостатньо прав", req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> other(Exception e, HttpServletRequest req) {
        log.error("{} {} failed", req.getMethod(), req.getRequestURI(), e);
        return reply(HttpStatus.INTERNAL_SERVER_ERROR, "Помилка на сервері", req);
    }

    private ResponseEntity<ApiError> reply(HttpStatus status, String message, HttpServletRequest req) {
        if (status.is4xxClientError()) {
            log.warn("{} {} -> {}: {}", req.getMethod(), req.getRequestURI(), status.value(), message);
        }
        return ResponseEntity.status(status).body(new ApiError(message, status.value(), req.getRequestURI(), Instant.now()));
    }
}
