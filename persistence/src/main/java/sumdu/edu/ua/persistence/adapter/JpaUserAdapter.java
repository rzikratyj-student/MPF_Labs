package sumdu.edu.ua.persistence.adapter;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.persistence.entity.UserEntity;
import sumdu.edu.ua.persistence.repository.UserRepository;

import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class JpaUserAdapter implements UserRepositoryPort {

    private final UserRepository users;

    public JpaUserAdapter(UserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<User> findById(long id) {
        return users.findById(id).map(Mapper::user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return users.findByUsername(username).map(Mapper::user);
    }

    @Override
    public Optional<User> findByConfirmCode(String code) {
        return users.findByConfirmCode(code).map(Mapper::user);
    }

    @Override
    @Transactional
    public User create(String username, String password, String role, boolean enabled, String confirmCode) {
        var entity = new UserEntity(username, password, role);
        entity.setEnabled(enabled);
        entity.setConfirmCode(confirmCode);
        return Mapper.user(users.save(entity));
    }

    @Override
    @Transactional
    public void enable(long id) {
        users.findById(id).ifPresent(u -> {
            u.setEnabled(true);
            u.setConfirmCode(null);
        });
    }
}
