package sumdu.edu.ua.web.controller;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.web.mail.MailService;

@Controller
public class MailPreviewController {

    private final CatalogService catalog;
    private final MailService mailService;

    public MailPreviewController(CatalogService catalog, MailService mailService) {
        this.catalog = catalog;
        this.mailService = mailService;
    }

    @GetMapping(value = "/mail/preview/{id}", produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
    @ResponseBody
    public String preview(@PathVariable long id) {
        return mailService.renderNewBook(catalog.get(id));
    }
}
