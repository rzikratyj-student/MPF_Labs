package sumdu.edu.ua.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.persistence.jdbc.DbInit;

@Configuration
public class DatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);

    @PostConstruct
    void createSchema() {
        DbInit.init();
        log.info("Database schema is ready");
    }
}
