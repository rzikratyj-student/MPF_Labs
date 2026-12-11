package sumdu.edu.ua.core.service;

import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.exception.ConflictException;
import sumdu.edu.ua.core.exception.NotFoundException;
import sumdu.edu.ua.core.exception.ValidationException;
import sumdu.edu.ua.core.port.UserRepositoryPort;

import java.util.UUID;

public class UserService {

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    private final UserRepositoryPort users;
    private final PasswordEncoder encoder;

    public UserService(UserRepositoryPort users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public User findById(long id) {
        return users.findById(id)
                .orElseThrow(() -> new NotFoundException("User " + id + " not found"));
    }

    public User findByUsername(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User " + username + " not found"));
    }

    @Transactional
    public User register(String username, String password, String repeat, boolean needConfirm) {
        String name = username == null ? "" : username.trim();
        if (!name.matches("[A-Za-z0-9_.-]{3,32}")) {
            throw new ValidationException("Login: 3-32 latin letters, digits, dot, dash or underscore");
        }
        if (password == null || password.length() < 6) {
            throw new ValidationException("Password must have at least 6 characters");
        }
        if (!password.equals(repeat)) {
            throw new ValidationException("Passwords do not match");
        }
        if (users.findByUsername(name).isPresent()) {
            throw new ConflictException("User " + name + " already exists");
        }
        String code = needConfirm ? UUID.randomUUID().toString() : null;
        return users.create(name, encoder.encode(password), ROLE_USER, !needConfirm, code);
    }

    @Transactional
    public User confirm(String code) {
        User user = users.findByConfirmCode(code == null ? "" : code)
                .orElseThrow(() -> new NotFoundException("Confirmation code is not valid"));
        users.enable(user.getId());
        return user;
    }
}
