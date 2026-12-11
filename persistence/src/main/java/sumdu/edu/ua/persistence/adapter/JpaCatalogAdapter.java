package sumdu.edu.ua.persistence.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.persistence.entity.BookEntity;
import sumdu.edu.ua.persistence.repository.BookRepository;

import java.util.Map;
import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class JpaCatalogAdapter implements CatalogRepositoryPort {

    private static final Map<String, String> FIELDS = Map.of("pubYear", "year");

    private final BookRepository books;

    public JpaCatalogAdapter(BookRepository books) {
        this.books = books;
    }

    @Override
    public Page<Book> search(String query, PageRequest request) {
        String field = FIELDS.getOrDefault(request.getSort(), request.getSort());
        Sort sort = Sort.by(request.isDesc() ? Sort.Direction.DESC : Sort.Direction.ASC, field);
        var pageable = org.springframework.data.domain.PageRequest.of(request.getPage(), request.getSize(), sort);

        var result = query == null || query.isBlank()
                ? books.findAll(pageable)
                : books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query, pageable);
        return new Page<>(result.map(Mapper::book).getContent(), request, result.getTotalElements());
    }

    @Override
    public Optional<Book> findById(long id) {
        return books.findById(id).map(Mapper::book);
    }

    @Override
    @Transactional
    public Book add(String title, String author, int pubYear) {
        return Mapper.book(books.save(new BookEntity(title, author, pubYear)));
    }
}
