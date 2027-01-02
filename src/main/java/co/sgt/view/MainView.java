package co.sgt.view;

import co.sgt.config.Services;
import co.sgt.model.User;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;

/** Menú lateral y área central. */
final class MainView extends BorderPane {
    private final VBox menu = new VBox(4);
    private final List<Button> items = new ArrayList<>();

    MainView(Services services, Runnable onLogout) {
        User user = services.session().require();
        menu.getStyleClass().add("sidebar");
        menu.getChildren().add(Ui.label("SGT", "logo"));

        add("Inicio", "M2 8 L9 2 L16 8 V16 H2 Z", () -> new DashboardView(services, this::open));
        add("Vender", "M1 2 H4 L6 12 H15 L17 5 H5 M7 15 h.1 M14 15 h.1", () -> new SalesView(services));
        add("Productos", "M2 5 L9 2 L16 5 V13 L9 16 L2 13 Z M2 5 L9 8 L16 5 M9 8 V16",
                () -> new ProductsView(services));
        add("Inventario", "M2 3 H16 M2 9 H16 M2 15 H16", () -> new InventoryView(services));
        if (user.isAdmin()) {
            add("Usuarios", "M9 2 a3.5 3.5 0 1 0 .1 0 M2 16 C3 9 15 9 16 16", () -> new UsersView(services));
        }

        Region gap = new Region();
        VBox.setVgrow(gap, Priority.ALWAYS);
        Button logout = Ui.button("Cerrar sesión", "nav", onLogout);
        logout.setMaxWidth(Double.MAX_VALUE);
        menu.getChildren().addAll(gap, Ui.label(user.fullName(), "who"),
                Ui.label(user.isAdmin() ? "Administrador" : "Vendedor", "who-role"), logout);
        setLeft(menu);
        open("Inicio");
    }

    private void add(String name, String icon, Supplier<Node> view) {
        SVGPath path = new SVGPath();
        path.setContent(icon);
        path.getStyleClass().add("icon");
        Button button = new Button(name, path);
        button.getStyleClass().add("nav");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> Ui.run(() -> {
            // Cada vista se crea de nuevo para mostrar datos actuales
            setCenter(view.get());
            items.forEach(item -> item.getStyleClass().remove("selected"));
            button.getStyleClass().add("selected");
        }));
        items.add(button);
        menu.getChildren().add(button);
    }

    private void open(String name) {
        items.stream().filter(b -> b.getText().equals(name)).findFirst().ifPresent(Button::fire);
    }
}
