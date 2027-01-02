package co.sgt.config;

import co.sgt.service.AppException;
import co.sgt.util.PasswordHasher;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Abre conexiones SQLite, crea el esquema y ejecuta transacciones. */
public final class Database {

    @FunctionalInterface
    public interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    private final String url;

    public Database(Path file) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            Files.createDirectories(parent);
        } catch (IOException e) {
            throw new AppException("No se pudo crear la carpeta de datos.", e);
        }
        this.url = "jdbc:sqlite:" + file.toAbsolutePath();
        createSchema();
    }

    private Connection open() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (var statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }
        return connection;
    }

    /** Consulta o escritura simple (autocommit). */
    public <T> T query(Work<T> work) {
        try (Connection connection = open()) {
            return work.run(connection);
        } catch (SQLException e) {
            throw new AppException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    /** Todo o nada: cualquier excepción revierte los cambios. */
    public <T> T transaction(Work<T> work) {
        return query(connection -> {
            connection.setAutoCommit(false);
            boolean committed = false;
            try {
                T result = work.run(connection);
                connection.commit();
                committed = true;
                return result;
            } finally {
                if (!committed) {
                    connection.rollback();
                }
            }
        });
    }

    private void createSchema() {
        String script;
        try (InputStream in = Database.class.getResourceAsStream("/co/sgt/schema.sql")) {
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AppException("No se pudo leer el esquema.", e);
        }
        transaction(connection -> {
            try (var statement = connection.createStatement()) {
                for (String sql : script.split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
                try (var rs = statement.executeQuery("SELECT COUNT(*) FROM users")) {
                    if (rs.getInt(1) > 0) {
                        return null;
                    }
                }
            }
            try (var insert = connection.prepareStatement(
                    "INSERT INTO users(username, full_name, password_hash, role) VALUES (?,?,?,?)")) {
                insert.setString(1, "admin");
                insert.setString(2, "Administrador");
                insert.setString(3, PasswordHasher.hash("Admin123*"));
                insert.setString(4, "ADMIN");
                insert.executeUpdate();
            }
            return null;
        });
    }
}
