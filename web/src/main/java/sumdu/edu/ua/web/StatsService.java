package sumdu.edu.ua.web;

import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class StatsService {

    private final CatalogService catalog;

    public StatsService(CatalogService catalog) {
        this.catalog = catalog;
    }

    public Map<String, Object> stats(String title) {
        var data = new LinkedHashMap<String, Object>();
        data.put("app", title);
        data.put("books", catalog.search(null, new PageRequest(0, 1)).getTotal());
        return data;
    }
}
