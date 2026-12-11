package sumdu.edu.ua.web;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import sumdu.edu.ua.config.AppProperties;

import java.util.Arrays;

@Component
public class StartupReport implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupReport.class);

    @Autowired
    private ApplicationContext context;

    @Autowired
    private AppProperties props;

    @Value("${server.port:8080}")
    private int port;

    @PostConstruct
    void created() {
        log.info("StartupReport bean created");
    }

    @Override
    public void run(ApplicationArguments args) {
        String[] ours = Arrays.stream(context.getBeanDefinitionNames())
                .filter(name -> {
                    Object bean = context.getBean(name);
                    return bean.getClass().getName().startsWith("sumdu.edu.ua");
                })
                .sorted()
                .toArray(String[]::new);
        log.info("{} is running on http://localhost:{}/", props.title(), port);
        log.info("Beans in context: {}, our beans: {}", context.getBeanDefinitionCount(), String.join(", ", ours));
    }

    @PreDestroy
    void stopping() {
        log.info("{} is stopping", props.title());
    }
}
