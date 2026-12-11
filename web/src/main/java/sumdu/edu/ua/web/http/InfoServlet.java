package sumdu.edu.ua.web.http;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.web.StatsService;

import java.io.IOException;

public class InfoServlet extends HttpServlet {

    private final StatsService stats;
    private final AppProperties props;

    public InfoServlet(StatsService stats, AppProperties props) {
        this.stats = stats;
        this.props = props;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Json.send(resp, 200, stats.stats(props.title()));
    }
}
