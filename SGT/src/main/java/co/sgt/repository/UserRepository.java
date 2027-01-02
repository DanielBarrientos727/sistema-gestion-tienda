package co.sgt.repository;

import co.sgt.model.Role;
import co.sgt.model.User;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public final class UserRepository {
    public record Credentials(User user, String passwordHash) { }

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getLong("id"), rs.getString("username"), rs.getString("full_name"),
                Role.valueOf(rs.getString("role")), rs.getBoolean("active"));
    }

    public Optional<Credentials> findCredentials(Connection c, String username) throws SQLException {
        return Sql.list(c, rs -> new Credentials(map(rs), rs.getString("password_hash")),
                "SELECT * FROM users WHERE username = ?", username).stream().findFirst();
    }

    public List<User> findAll(Connection c) throws SQLException {
        return Sql.list(c, UserRepository::map, "SELECT * FROM users ORDER BY full_name");
    }

    public boolean usernameTaken(Connection c, String username, long exceptId) throws SQLException {
        return !Sql.list(c, rs -> 1, "SELECT 1 FROM users WHERE username = ? AND id <> ?",
                username, exceptId).isEmpty();
    }

    public void insert(Connection c, User u, String hash) throws SQLException {
        Sql.insert(c, "INSERT INTO users(username, full_name, password_hash, role, active) VALUES (?,?,?,?,?)",
                u.username(), u.fullName(), hash, u.role().name(), u.active() ? 1 : 0);
    }

    public void update(Connection c, User u) throws SQLException {
        Sql.update(c, "UPDATE users SET username=?, full_name=?, role=?, active=? WHERE id=?",
                u.username(), u.fullName(), u.role().name(), u.active() ? 1 : 0, u.id());
    }

    public void updatePassword(Connection c, long id, String hash) throws SQLException {
        Sql.update(c, "UPDATE users SET password_hash=? WHERE id=?", hash, id);
    }
}
