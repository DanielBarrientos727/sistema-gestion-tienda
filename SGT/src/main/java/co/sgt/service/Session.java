package co.sgt.service;

import co.sgt.model.User;

/** Usuario autenticado. Los servicios consultan aquí los permisos. */
public final class Session {
    private User user;

    void start(User authenticated) {
        user = authenticated;
    }

    public void close() {
        user = null;
    }

    public User require() {
        if (user == null) {
            throw new AppException("Debes iniciar sesión.");
        }
        return user;
    }

    public User requireAdmin() {
        if (!require().isAdmin()) {
            throw new AppException("Solo un administrador puede hacer esto.");
        }
        return user;
    }

    /** null para administradores (ven todo); su id para vendedores. */
    Long sellerFilter() {
        return require().isAdmin() ? null : user.id();
    }
}
