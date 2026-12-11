package sumdu.edu.ua.core.exception;

public class CommentTooOldException extends RuntimeException {

    public static final String MESSAGE = "Коментар створено більше ніж 24 години тому і не може бути видалений";

    public CommentTooOldException() {
        super(MESSAGE);
    }
}
