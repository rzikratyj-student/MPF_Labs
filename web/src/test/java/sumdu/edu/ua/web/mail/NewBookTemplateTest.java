package sumdu.edu.ua.web.mail;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NewBookTemplateTest {

    private final EmailTemplateProcessor processor =
            new EmailTemplateProcessor(new EmailFreemarkerConfig().freemarkerEmailConfig());

    private String render(String year) {
        return processor.process("new_book.ftl", Map.of(
                "title", "Кобзар",
                "author", "Тарас Шевченко",
                "year", year,
                "added", "2026-12-11 16:00",
                "logoUrl", "https://example.com/logo.png",
                "bookUrl", "http://localhost:8080/books/1"));
    }

    @Test
    void oldBookIsMarkedAsRare() {
        String html = render("1840");
        assertTrue(html.contains("Кобзар"));
        assertTrue(html.contains("Раритетне видання!"));
        assertTrue(html.contains("2026-12-11 16:00"));
    }

    @Test
    void newBookIsNotRare() {
        assertFalse(render("2017").contains("Раритетне"));
    }
}
