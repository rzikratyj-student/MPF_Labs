package sumdu.edu.ua.core.service;

import jakarta.transaction.Transactional;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.UserRepositoryPort;

public class UserService {

    public static final String ROLE_USER = "USER";

    private final UserRepositoryPort users;

    public UserService(UserRepositoryPort users) {
        this.users = users;
    }

    public User findById(long id) {
        return users.findById(id)
                .orElseThrow(() -> new NotFoundException("User " + id + " not found"));
    }

    @Transactional
    public User getOrCreate(String username) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("username is required");
        }
        String name = username.trim();
        return users.findByUsername(name)
                .orElseGet(() -> users.create(name, "-", ROLE_USER));
    }
}
