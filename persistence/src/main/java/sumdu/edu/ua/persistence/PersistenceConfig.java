package sumdu.edu.ua.persistence;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories("sumdu.edu.ua.persistence.repository")
@EntityScan("sumdu.edu.ua.persistence.entity")
public class PersistenceConfig {
}
