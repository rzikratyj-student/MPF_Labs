package sumdu.edu.ua.web.controller.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import sumdu.edu.ua.config.AppProperties;
import sumdu.edu.ua.web.StatsService;

import java.util.Map;

@RestController
public class InfoController {

    private final StatsService stats;
    private final AppProperties props;

    public InfoController(StatsService stats, AppProperties props) {
        this.stats = stats;
        this.props = props;
    }

    @GetMapping("/api/info")
    public Map<String, Object> info() {
        return stats.stats(props.title());
    }
}
