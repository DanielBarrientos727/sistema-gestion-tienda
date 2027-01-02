package co.sgt.view;

import co.sgt.config.Services;
import co.sgt.model.Product;
import co.sgt.util.Money;
import co.sgt.util.Numbers;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;

final class ProductsView extends StackPane {
    private final Services services;
    private final TextField search = new TextField();
    private final TableView<Product> table = Ui.table("No hay productos que mostrar.");

    ProductsView(Services services) {
        this.services = services;
        boolean admin = services.session().require().isAdmin();
        search.setPromptText("Buscar por nombre o código");
        search.setPrefWidth(320);
        search.textProperty().addListener((o, old, text) -> Ui.run(this::refresh));

        Ui.column(table, "Código", 100, Product::code);
        Ui.column(table, "Nombre", 240, Product::name);
        Ui.column(table, "Categoría", 130, Product::category);
        if (admin) {
            Ui.column(table, "Compra", 110, p -> Money.format(p.purchasePrice()));
        }
        Ui.column(table, "Venta", 110, p -> Money.format(p.salePrice()));
        Ui.column(table, "Stock", 70, Product::stock);
        Ui.column(table, "Mínimo", 70, Product::minStock);

        var toolbar = Ui.row(search, Ui.spacer());
        if (admin) {
            toolbar.getChildren().addAll(
                    Ui.button("Editar", null, () -> edit(Ui.selected(table))),
                    Ui.button("Eliminar", "danger", this::delete),
                    Ui.button("Nuevo producto", "primary", () -> edit(null)));
        }
        getChildren().add(Ui.page("Productos", toolbar, table));
        refresh();
    }

    private void refresh() {
        table.getItems().setAll(services.products().search(search.getText()));
    }

    private void delete() {
        Product p = Ui.selected(table);
        if (Ui.confirm("¿Eliminar " + p.name() + "? Si tiene movimientos, se retira del catálogo "
                + "y su historial se conserva.")) {
            services.products().delete(p.id());
            refresh();
        }
    }

    private void edit(Product p) {
        TextField code = new TextField(p == null ? "" : p.code());
        TextField name = new TextField(p == null ? "" : p.name());
        ComboBox<String> category = new ComboBox<>();
        category.setEditable(true);
        category.getItems().setAll(services.products().categories());
        category.getEditor().setText(p == null ? "" : p.category());
        TextField purchase = new TextField(p == null ? "" : String.valueOf(p.purchasePrice()));
        TextField sale = new TextField(p == null ? "" : String.valueOf(p.salePrice()));
        TextField minimum = new TextField(p == null ? "0" : String.valueOf(p.minStock()));
        TextField stock = new TextField(p == null ? "0" : String.valueOf(p.stock()));
        stock.setDisable(p != null);

        Ui.form(p == null ? "Nuevo producto" : "Editar producto", () -> {
            Product input = new Product(p == null ? 0 : p.id(), code.getText(), name.getText(),
                    category.getEditor().getText(), Money.parse(purchase.getText()),
                    Money.parse(sale.getText()), 0, Numbers.parseQuantity(minimum.getText(), "El mínimo"));
            int initial = p == null ? Numbers.parseQuantity(stock.getText(), "La cantidad") : 0;
            services.products().save(input, initial);
        }, "Código", code, "Nombre", name, "Categoría", category, "Precio de compra", purchase,
                "Precio de venta", sale, "Stock mínimo", minimum, "Cantidad disponible", stock);
        refresh();
    }
}
