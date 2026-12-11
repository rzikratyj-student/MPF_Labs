package sumdu.edu.ua.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(String title, int pageSize, int commentsOnPage, String baseUrl, Mail mail) {

    public record Mail(boolean enabled, String from, String to, String logoUrl) {
    }
}
