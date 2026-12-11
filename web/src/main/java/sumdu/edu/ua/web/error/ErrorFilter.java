package sumdu.edu.ua.web.error;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.exception.ConflictException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.web.http.Json;

import java.io.IOException;
import java.time.Instant;

public class ErrorFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(ErrorFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        var req = (HttpServletRequest) request;
        var resp = (HttpServletResponse) response;
        request.setCharacterEncoding("UTF-8");
        try {
            chain.doFilter(request, response);
        } catch (Exception e) {
            Throwable cause = e instanceof ServletException && e.getCause() != null ? e.getCause() : e;
            int status = statusFor(cause);
            String path = req.getMethod() + " " + req.getRequestURI();
            if (status >= 500) {
                log.error("{} failed", path, cause);
            } else {
                log.warn("{} -> {}: {}", path, status, cause.getMessage());
            }
            if (!resp.isCommitted()) {
                String message = status >= 500 ? "Something went wrong on the server" : cause.getMessage();
                write(resp, status, message, req.getRequestURI());
            }
        }
    }

    public static void write(HttpServletResponse resp, int status, String message, String path) throws IOException {
        resp.reset();
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        Json.MAPPER.writeValue(resp.getWriter(),
                new ApiError(status, reason(status), message, path, Instant.now()));
    }

    private static int statusFor(Throwable e) {
        if (e instanceof ValidationException || e instanceof BadRequestException) {
            return 400;
        }
        if (e instanceof NotFoundException) {
            return 404;
        }
        if (e instanceof ConflictException) {
            return 409;
        }
        return 500;
    }

    private static String reason(int status) {
        return switch (status) {
            case 400 -> "Bad Request";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 409 -> "Conflict";
            default -> "Internal Server Error";
        };
    }
}
