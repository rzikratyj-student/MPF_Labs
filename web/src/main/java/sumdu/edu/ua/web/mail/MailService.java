package sumdu.edu.ua.web.mail;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.domain.Book;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JavaMailSender mailSender;
    private final EmailTemplateProcessor templates;
    private final AppProperties.Mail settings;
    private final String baseUrl;

    public MailService(JavaMailSender mailSender, EmailTemplateProcessor templates, AppProperties props) {
        this.mailSender = mailSender;
        this.templates = templates;
        this.settings = props.mail();
        this.baseUrl = props.baseUrl();
    }

    public String renderNewBook(Book book) {
        Map<String, Object> model = new HashMap<>();
        model.put("title", book.getTitle());
        model.put("author", book.getAuthor());
        model.put("year", String.valueOf(book.getPubYear()));
        model.put("added", LocalDateTime.now(ZoneId.of("Europe/Kyiv")).format(DATE));
        model.put("logoUrl", settings.logoUrl());
        model.put("bookUrl", baseUrl + "/books/" + book.getId());
        return templates.process("new_book.ftl", model);
    }

    public void sendConfirmation(String username, String link) {
        if (!settings.enabled() || settings.to() == null || settings.to().isBlank()) {
            log.info("Mail is turned off, confirmation link for {}: {}", username, link);
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(settings.to());
            helper.setFrom(settings.from());
            helper.setSubject("Підтвердження реєстрації в каталозі");
            helper.setText("<p>Привіт, " + username + "!</p><p>Щоб увімкнути акаунт, перейдіть за посиланням: "
                    + "<a href=\"" + link + "\">" + link + "</a></p>", true);
            mailSender.send(message);
            log.info("Confirmation email for {} sent", username);
        } catch (Exception e) {
            log.error("Confirmation email for {} was not sent: {}. Link: {}", username, e.getMessage(), link);
        }
    }

    public void sendNewBookEmail(Book book) {
        if (!settings.enabled() || settings.to() == null || settings.to().isBlank()) {
            log.info("Mail is turned off, letter about '{}' was not sent", book.getTitle());
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, "UTF-8");
            helper.setTo(settings.to());
            helper.setFrom(settings.from());
            helper.setSubject("Нова книга в каталозі: " + book.getTitle());
            helper.setText(renderNewBook(book), true);
            mailSender.send(message);
            log.info("Email about new book '{}' sent to {}", book.getTitle(), settings.to());
        } catch (Exception e) {
            log.error("Email about new book '{}' was not sent: {}", book.getTitle(), e.getMessage());
        }
    }
}
