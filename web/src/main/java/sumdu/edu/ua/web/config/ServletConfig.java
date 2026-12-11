package sumdu.edu.ua.web.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.error.ErrorFilter;
import sumdu.edu.ua.web.StatsService;
import sumdu.edu.ua.web.http.BooksServlet;
import sumdu.edu.ua.web.http.InfoServlet;

@Configuration
public class ServletConfig {

    @Bean
    public ServletRegistrationBean<BooksServlet> booksServlet(CatalogService catalog, CommentService comments,
                                                              AppProperties props) {
        return new ServletRegistrationBean<>(new BooksServlet(catalog, comments, props), "/books/*");
    }

    @Bean
    public ServletRegistrationBean<InfoServlet> infoServlet(StatsService stats, AppProperties props) {
        return new ServletRegistrationBean<>(new InfoServlet(stats, props), "/info");
    }

    @Bean
    public FilterRegistrationBean<ErrorFilter> errorFilter() {
        var bean = new FilterRegistrationBean<>(new ErrorFilter());
        bean.addUrlPatterns("/books/*");
        return bean;
    }
}
