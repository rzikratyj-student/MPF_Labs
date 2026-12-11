package sumdu.edu.ua.web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.db.CommentDao;

public class AppInit implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppInit.class);

    @Override
    public void contextInitialized(ServletContextEvent e) {
        try {
            new CommentDao().init();
            log.info("Database is ready");
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
