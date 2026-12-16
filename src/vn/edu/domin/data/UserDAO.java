package vn.edu.domin.data;

import vn.edu.domin.model.User;
import vn.edu.domin.security.PasswordHasher;
import vn.edu.domin.service.Validation;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public final class UserDAO {
    private final DatabaseConnection database;

    public UserDAO(DatabaseConnection database) {
        this.database = database;
    }

    public User register(String rawName, char[] password) throws SQLException {
        String username = Validation.username(rawName);
        Validation.password(password);
        String encoded = PasswordHasher.hash(password);
        try (var connection = database.open();
                var statement =
                        connection.prepareStatement(
                                "INSERT INTO users(username, password_hash) VALUES (?, ?)",
                                Statement.RETURN_GENERATED_KEYS)) {
            statement.setQueryTimeout(8);
            statement.setString(1, username);
            statement.setString(2, encoded);
            statement.executeUpdate();
            try (var keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Không lấy được mã tài khoản vừa tạo.");
                return new User(keys.getLong(1), username);
            }
        }
    }

    public Optional<User> login(String rawName, char[] password) throws SQLException {
        String username = Validation.username(rawName);
        Validation.password(password);
        try (var connection = database.open();
                var statement =
                        connection.prepareStatement(
                                "SELECT id, username, password_hash, `role`, is_locked"
                                        + " FROM users WHERE username = ?")) {
            statement.setQueryTimeout(8);
            statement.setString(1, username);
            try (var result = statement.executeQuery()) {
                if (result.next()
                        && PasswordHasher.verify(password, result.getString("password_hash"))) {
                    if (result.getBoolean("is_locked"))
                        throw new IllegalArgumentException("Tài khoản đã bị khóa.");
                    return Optional.of(
                            new User(
                                    result.getLong("id"),
                                    result.getString("username"),
                                    User.Role.valueOf(result.getString("role"))));
                }
                return Optional.empty();
            }
        }
    }
}
