package co.sgt.view;

import co.sgt.config.Services;
import co.sgt.model.Movement;
import co.sgt.model.MovementType;
import co.sgt.model.Product;
import co.sgt.util.Numbers;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;

final class InventoryView extends StackPane {
    private final Services services;
    private final TableView<Product> stock = Ui.table("No hay productos para este filtro.");
    private final TableView<Movement> history = Ui.table("Todavía no hay movimientos.");
    private final CheckBox onlyLow = new CheckBox("Solo existencias bajas");

    InventoryView(Services services) {
        this.services = services;
        Ui.column(stock, "Código", 110, Product::code);
        Ui.column(stock, "Producto", 280, Product::name);
        Ui.column(stock, "Existencias", 110, Product::stock);
        Ui.column(stock, "Mínimo", 90, Product::minStock);
        Ui.column(stock, "Estado", 120, p -> p.stock() == 0 ? "Agotado" : p.lowStock() ? "Bajo" : "Suficiente");

        Ui.column(history, "Fecha", 160, Movement::createdAt);
        Ui.column(history, "Producto", 200, Movement::product);
        Ui.column(history, "Tipo", 80, Movement::type);
        Ui.column(history, "Cantidad", 80, Movement::quantity);
        Ui.column(history, "Motivo", 200, Movement::note);
        Ui.column(history, "Usuario", 100, Movement::user);

        onlyLow.setOnAction(e -> Ui.run(this::refresh));
        var toolbar = Ui.row(onlyLow, Ui.spacer());
        if (services.session().require().isAdmin()) {
            toolbar.getChildren().addAll(
                    Ui.button("Registrar salida", null, () -> move(MovementType.SALIDA)),
                    Ui.button("Registrar entrada", "primary", () -> move(MovementType.ENTRADA)));
        }
        getChildren().add(Ui.page("Inventario", toolbar, stock,
                Ui.label("Historial de movimientos (últimos 500)", "section"), history));
        refresh();
    }

    private void refresh() {
        stock.getItems().setAll(services.products().search("").stream()
                .filter(p -> !onlyLow.isSelected() || p.lowStock()).toList());
        history.getItems().setAll(services.inventory().history());
    }

    private void move(MovementType type) {
        Product p = Ui.selected(stock);
        TextField quantity = new TextField();
        TextField note = new TextField();
        note.setPromptText(type == MovementType.ENTRADA ? "Compra a proveedor" : "Producto dañado");
        Ui.form(type + ": " + p.name(), () -> services.inventory().register(p.id(), type,
                Numbers.parseQuantity(quantity.getText(), "La cantidad"), note.getText()),
                "Cantidad", quantity, "Motivo", note);
        refresh();
    }
}
