package sumdu.edu.ua.web.error;

import java.time.Instant;

public record ApiError(String error, int status, String path, Instant timestamp) {
}
