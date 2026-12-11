package sumdu.edu.ua.persistence.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.persistence.entity.CommentEntity;
import sumdu.edu.ua.persistence.entity.UserEntity;
import sumdu.edu.ua.persistence.repository.BookRepository;
import sumdu.edu.ua.persistence.repository.CommentRepository;
import sumdu.edu.ua.persistence.repository.UserRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class JpaCommentAdapter implements CommentRepositoryPort {

    private final CommentRepository comments;
    private final BookRepository books;
    private final UserRepository users;

    public JpaCommentAdapter(CommentRepository comments, BookRepository books, UserRepository users) {
        this.comments = comments;
        this.books = books;
        this.users = users;
    }

    @Override
    @Transactional
    public Comment add(long bookId, String author, String text) {
        var book = books.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book " + bookId + " not found"));
        var user = users.findByUsername(author)
                .orElseGet(() -> users.save(new UserEntity(author, "-", "USER")));
        var comment = new CommentEntity(text);
        book.addComment(comment);
        user.addComment(comment);
        return Mapper.comment(comments.saveAndFlush(comment));
    }

    @Override
    public Page<Comment> list(long bookId, String author, Instant since, PageRequest request) {
        var pageable = org.springframework.data.domain.PageRequest.of(request.getPage(), request.getSize(),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        var result = comments.findByBookId(bookId, pageable);
        return new Page<>(result.map(Mapper::comment).getContent(), request, result.getTotalElements());
    }

    @Override
    public Optional<Comment> findById(long bookId, long commentId) {
        return comments.findByIdAndBookId(commentId, bookId).map(Mapper::comment);
    }

    @Override
    @Transactional
    public void delete(long bookId, long commentId) {
        comments.findByIdAndBookId(commentId, bookId).ifPresent(c -> c.getBook().removeComment(c));
    }

    @Override
    public List<Comment> findByUser(long userId) {
        return comments.findByUserId(userId).stream().map(Mapper::comment).toList();
    }
}
