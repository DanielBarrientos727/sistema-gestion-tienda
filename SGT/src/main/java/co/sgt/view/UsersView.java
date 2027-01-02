package co.sgt.view;

import co.sgt.config.Services;
import co.sgt.model.Role;
import co.sgt.model.User;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;

final class UsersView extends StackPane {
    private final Services services;
    private final TableView<User> table = Ui.table("No hay usuarios.");

    UsersView(Services services) {
        this.services = services;
        Ui.column(table, "Usuario", 160, User::username);
        Ui.column(table, "Nombre completo", 260, User::fullName);
        Ui.column(table, "Rol", 130, User::role);
        Ui.column(table, "Estado", 100, u -> u.active() ? "Activo" : "Inactivo");
        var toolbar = Ui.row(Ui.spacer(),
                Ui.button("Editar, activar o desactivar", null, () -> edit(Ui.selected(table))),
                Ui.button("Nuevo usuario", "primary", () -> edit(null)));
        getChildren().add(Ui.page("Usuarios", toolbar, table));
        refresh();
    }

    private void refresh() {
        table.getItems().setAll(services.users().all());
    }

    private void edit(User u) {
        TextField username = new TextField(u == null ? "" : u.username());
        TextField name = new TextField(u == null ? "" : u.fullName());
        ComboBox<Role> role = new ComboBox<>();
        role.getItems().setAll(Role.values());
        role.setValue(u == null ? Role.VENDEDOR : u.role());
        CheckBox active = new CheckBox("Cuenta activa");
        active.setSelected(u == null || u.active());
        PasswordField password = new PasswordField();
        password.setPromptText(u == null ? "Mínimo 8 caracteres" : "Vacía: no cambia");

        Ui.form(u == null ? "Nuevo usuario" : "Editar usuario",
                () -> services.users().save(u == null ? 0 : u.id(), username.getText(), name.getText(),
                        role.getValue(), active.isSelected(), password.getText()),
                "Usuario", username, "Nombre completo", name, "Rol", role,
                "Contraseña", password, "Estado", active);
        refresh();
    }
}
