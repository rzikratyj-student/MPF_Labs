package sumdu.edu.ua.web.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.support.RequestContextUtils;
import sumdu.edu.ua.core.exception.CommentTooOldException;
import sumdu.edu.ua.core.exception.ConflictException;
import sumdu.edu.ua.core.exception.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;

@ControllerAdvice(annotations = Controller.class)
public class PageExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(PageExceptionHandler.class);

    @ExceptionHandler({CommentTooOldException.class, InvalidCommentDeleteException.class})
    public String commentProblem(RuntimeException e, HttpServletRequest req) {
        log.warn("{} {} -> redirect with error: {}", req.getMethod(), req.getRequestURI(), e.getMessage());
        var flash = RequestContextUtils.getOutputFlashMap(req);
        flash.put("errorText", e.getMessage());
        return "redirect:/oops";
    }

    @ExceptionHandler(NotFoundException.class)
    public String notFound(NotFoundException e, HttpServletRequest req, HttpServletResponse resp, Model model) {
        return show(404, "error.notFound", e.getMessage(), req, resp, model);
    }

    @ExceptionHandler({ValidationException.class, MethodArgumentTypeMismatchException.class})
    public String badRequest(Exception e, HttpServletRequest req, HttpServletResponse resp, Model model) {
        return show(400, "error.badRequest", e.getMessage(), req, resp, model);
    }

    @ExceptionHandler(ConflictException.class)
    public String conflict(ConflictException e, HttpServletRequest req, HttpServletResponse resp, Model model) {
        return show(409, "error.badRequest", e.getMessage(), req, resp, model);
    }

    private String show(int status, String key, String details, HttpServletRequest req,
                        HttpServletResponse resp, Model model) {
        log.warn("{} {} -> {}: {}", req.getMethod(), req.getRequestURI(), status, details);
        resp.setStatus(status);
        model.addAttribute("status", status);
        model.addAttribute("messageKey", key);
        model.addAttribute("errorText", details);
        return "error";
    }
}
