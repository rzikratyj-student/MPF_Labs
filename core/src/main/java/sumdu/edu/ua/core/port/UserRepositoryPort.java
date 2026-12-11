package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.User;

import java.util.Optional;

public interface UserRepositoryPort {

    Optional<User> findById(long id);

    Optional<User> findByUsername(String username);

    Optional<User> findByConfirmCode(String code);

    User create(String username, String password, String role, boolean enabled, String confirmCode);

    void enable(long id);
}
