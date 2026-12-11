package sumdu.edu.ua.persistence.jdbc;

import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcBookRepository implements CatalogRepositoryPort {

    private static final Map<String, String> COLUMNS = Map.of(
            "id", "id",
            "title", "title",
            "author", "author",
            "pubYear", "pub_year");

    @Override
    public Page<Book> search(String q, PageRequest request) {
        boolean filter = q != null && !q.isBlank();
        String where = filter ? " where lower(title) like ? or lower(author) like ?" : "";
        String order = " order by " + COLUMNS.getOrDefault(request.getSort(), "id")
                + (request.isDesc() ? " desc" : " asc");

        try (var c = Db.get();
             var ps = c.prepareStatement("select id, title, author, pub_year from books"
                     + where + order + " limit ? offset ?");
             var countPs = c.prepareStatement("select count(*) from books" + where)) {
            int i = 1;
            if (filter) {
                String pattern = "%" + q.toLowerCase() + "%";
                ps.setString(i++, pattern);
                ps.setString(i++, pattern);
                countPs.setString(1, pattern);
                countPs.setString(2, pattern);
            }
            ps.setInt(i++, request.getSize());
            ps.setInt(i, request.getOffset());

            var items = new ArrayList<Book>();
            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(map(rs));
                }
            }
            long total;
            try (var rs = countPs.executeQuery()) {
                rs.next();
                total = rs.getLong(1);
            }
            return new Page<>(items, request, total);
        } catch (SQLException e) {
            throw new RuntimeException("DB query error", e);
        }
    }

    @Override
    public Optional<Book> findById(long id) {
        try (var c = Db.get();
             var ps = c.prepareStatement("select id, title, author, pub_year from books where id = ?")) {
            ps.setLong(1, id);
            try (var rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB query error", e);
        }
    }

    @Override
    public Book add(String title, String author, int pubYear) {
        try (var c = Db.get();
             var ps = c.prepareStatement("insert into books(title, author, pub_year) values (?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setInt(3, pubYear);
            ps.executeUpdate();
            try (var keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Book(keys.getLong(1), title, author, pubYear);
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB insert error", e);
        }
    }

    private Book map(ResultSet rs) throws SQLException {
        return new Book(rs.getLong("id"), rs.getString("title"), rs.getString("author"), rs.getInt("pub_year"));
    }
}
