package sumdu.edu.ua.core.domain;

public class User {

    private final long id;
    private final String username;
    private final String password;
    private final String role;
    private final boolean enabled;
    private final String confirmCode;

    public User(long id, String username, String password, String role) {
        this(id, username, password, role, true, null);
    }

    public User(long id, String username, String password, String role, boolean enabled, String confirmCode) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.enabled = enabled;
        this.confirmCode = confirmCode;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getConfirmCode() {
        return confirmCode;
    }
}
