package sumdu.edu.ua.persistence.jdbc;

import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Optional;

@Repository
public class JdbcCommentRepository implements CommentRepositoryPort {

    @Override
    public Comment add(long bookId, String author, String text) {
        try (var c = Db.get();
             var ps = c.prepareStatement("insert into comments(book_id, author, text) values (?, ?, ?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, bookId);
            ps.setString(2, author);
            ps.setString(3, text);
            ps.executeUpdate();
            try (var keys = ps.getGeneratedKeys()) {
                keys.next();
                long id = keys.getLong(1);
                return findById(bookId, id).orElseThrow();
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB insert error", e);
        }
    }

    @Override
    public Page<Comment> list(long bookId, String author, Instant since, PageRequest request) {
        var where = new StringBuilder(" where book_id = ?");
        if (author != null && !author.isBlank()) {
            where.append(" and author like ?");
        }
        if (since != null) {
            where.append(" and created_at >= ?");
        }

        try (var c = Db.get();
             var ps = c.prepareStatement("select id, book_id, author, text, created_at from comments"
                     + where + " order by created_at desc, id desc limit ? offset ?");
             var countPs = c.prepareStatement("select count(*) from comments" + where)) {
            int i = 1;
            ps.setLong(i, bookId);
            countPs.setLong(i++, bookId);
            if (author != null && !author.isBlank()) {
                ps.setString(i, "%" + author + "%");
                countPs.setString(i++, "%" + author + "%");
            }
            if (since != null) {
                ps.setTimestamp(i, Timestamp.from(since));
                countPs.setTimestamp(i++, Timestamp.from(since));
            }
            ps.setInt(i++, request.getSize());
            ps.setInt(i, request.getOffset());

            var items = new ArrayList<Comment>();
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
    public Optional<Comment> findById(long bookId, long commentId) {
        try (var c = Db.get();
             var ps = c.prepareStatement(
                     "select id, book_id, author, text, created_at from comments where id = ? and book_id = ?")) {
            ps.setLong(1, commentId);
            ps.setLong(2, bookId);
            try (var rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB query error", e);
        }
    }

    @Override
    public void delete(long bookId, long commentId) {
        try (var c = Db.get();
             var ps = c.prepareStatement("delete from comments where id = ? and book_id = ?")) {
            ps.setLong(1, commentId);
            ps.setLong(2, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DB delete error", e);
        }
    }

    private Comment map(ResultSet rs) throws SQLException {
        return new Comment(rs.getLong("id"), rs.getLong("book_id"), rs.getString("author"),
                rs.getString("text"), rs.getTimestamp("created_at").toInstant());
    }
}
