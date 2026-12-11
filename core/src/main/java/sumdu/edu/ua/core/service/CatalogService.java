package sumdu.edu.ua.core.service;

import jakarta.transaction.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

import java.time.Year;
import java.util.Set;

public class CatalogService {

    private static final Set<String> SORT_FIELDS = Set.of("id", "title", "author", "pubYear");

    private final CatalogRepositoryPort repo;

    public CatalogService(CatalogRepositoryPort repo) {
        this.repo = repo;
    }

    public Page<Book> search(String query, PageRequest request) {
        if (request.getPage() < 0) {
            throw new ValidationException("page must be 0 or more");
        }
        if (request.getSize() < 1 || request.getSize() > PageRequest.MAX_SIZE) {
            throw new ValidationException("size must be between 1 and " + PageRequest.MAX_SIZE);
        }
        if (!SORT_FIELDS.contains(request.getSort())) {
            throw new ValidationException("sort must be one of " + SORT_FIELDS);
        }
        String q = query == null ? null : query.trim();
        return repo.search(q, request);
    }

    public Book get(long id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Book add(String title, String author, int pubYear) {
        if (title == null || title.isBlank() || author == null || author.isBlank()) {
            throw new ValidationException("title and author are required");
        }
        if (pubYear < 1 || pubYear > Year.now().getValue()) {
            throw new ValidationException("pubYear is not valid");
        }
        return repo.add(title.trim(), author.trim(), pubYear);
    }
}
