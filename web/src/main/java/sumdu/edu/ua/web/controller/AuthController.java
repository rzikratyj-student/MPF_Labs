package sumdu.edu.ua.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.exception.ConflictException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.service.UserService;
import sumdu.edu.ua.web.dto.RegisterForm;
import sumdu.edu.ua.web.mail.MailService;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService users;
    private final MailService mail;
    private final AppProperties props;

    public AuthController(UserService users, MailService mail, AppProperties props) {
        this.users = users;
        this.mail = mail;
        this.props = props;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("form") RegisterForm form, HttpServletRequest req,
                           Model model, RedirectAttributes flash) {
        boolean needConfirm = props.mail().enabled();
        try {
            var user = users.register(form.getUsername(), form.getPassword(), form.getRepeat(), needConfirm);
            log.info("New user registered: {}", user.getUsername());
            if (needConfirm) {
                String link = req.getRequestURL().toString().replace("/register", "/confirm?code=" + user.getConfirmCode());
                mail.sendConfirmation(user.getUsername(), link);
                flash.addFlashAttribute("message", "register.checkMail");
            } else {
                flash.addFlashAttribute("message", "register.done");
            }
            return "redirect:/login";
        } catch (ValidationException | ConflictException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/confirm")
    public String confirm(@RequestParam(required = false) String code, RedirectAttributes flash) {
        try {
            var user = users.confirm(code);
            log.info("User {} confirmed the account", user.getUsername());
            flash.addFlashAttribute("message", "register.confirmed");
        } catch (NotFoundException e) {
            flash.addFlashAttribute("message", "register.badCode");
        }
        return "redirect:/login";
    }

    @GetMapping("/oops")
    public String oops(Model model) {
        model.addAttribute("status", "Ой");
        model.addAttribute("messageKey", "error.general");
        return "error";
    }

    @RequestMapping("/403")
    public String forbidden(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("messageKey", "error.forbidden");
        return "error";
    }
}
