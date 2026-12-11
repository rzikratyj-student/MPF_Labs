package sumdu.edu.ua.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

import java.time.Clock;

@Configuration
public class ServiceConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public CatalogService catalogService(CatalogRepositoryPort bookRepo) {
        return new CatalogService(bookRepo);
    }

    @Bean
    public CommentService commentService(CommentRepositoryPort commentRepo, CatalogRepositoryPort bookRepo, Clock clock) {
        return new CommentService(commentRepo, bookRepo, clock);
    }

    @Bean
    public UserService userService(UserRepositoryPort userRepo) {
        return new UserService(userRepo);
    }
}
