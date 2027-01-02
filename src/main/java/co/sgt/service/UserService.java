package co.sgt.service;

import co.sgt.config.Database;
import co.sgt.model.Role;
import co.sgt.model.User;
import co.sgt.repository.UserRepository;
import co.sgt.util.PasswordHasher;
import java.util.List;

public final class UserService {
    private final Database db;
    private final Session session;
    private final UserRepository users = new UserRepository();

    public UserService(Database db, Session session) {
        this.db = db;
        this.session = session;
    }

    public void login(String username, String password) {
        var found = db.query(c -> users.findCredentials(c, username.trim()));
        if (found.isEmpty() || !found.get().user().active()
                || !PasswordHasher.matches(password, found.get().passwordHash())) {
            throw new AppException("Usuario o contraseña incorrectos, o cuenta desactivada.");
        }
        session.start(found.get().user());
    }

    public List<User> all() {
        session.requireAdmin();
        return db.query(users::findAll);
    }

    /** id = 0 crea la cuenta. Al editar, una contraseña vacía conserva la actual. */
    public void save(long id, String username, String fullName, Role role, boolean active, String password) {
        User actor = session.requireAdmin();
        String login = username.trim();
        if (!login.matches("[A-Za-z0-9._-]{3,30}")) {
            throw new AppException("El usuario debe tener de 3 a 30 letras, números, punto o guion.");
        }
        if (fullName.isBlank()) {
            throw new AppException("Escribe el nombre completo.");
        }
        boolean changesPassword = id == 0 || !password.isEmpty();
        if (changesPassword && password.length() < 8) {
            throw new AppException("La contraseña debe tener al menos 8 caracteres.");
        }
        // Como quien edita es un admin activo, esto garantiza que siempre quede al menos uno
        if (id == actor.id() && (!active || role != Role.ADMIN)) {
            throw new AppException("No puedes desactivar ni quitar el rol a tu propia cuenta.");
        }
        User user = new User(id, login, fullName.trim(), role, active);
        db.transaction(c -> {
            if (users.usernameTaken(c, login, id)) {
                throw new AppException("Ese nombre de usuario ya existe.");
            }
            if (id == 0) {
                users.insert(c, user, PasswordHasher.hash(password));
            } else {
                users.update(c, user);
                if (changesPassword) {
                    users.updatePassword(c, id, PasswordHasher.hash(password));
                }
            }
            return null;
        });
        if (id == actor.id()) {
            session.start(user);
        }
    }
}
