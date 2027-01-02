package co.sgt.view;

import co.sgt.config.Services;
import co.sgt.model.CartItem;
import co.sgt.model.Product;
import co.sgt.model.Sale;
import co.sgt.model.SaleLine;
import co.sgt.service.AppException;
import co.sgt.util.Money;
import co.sgt.util.Numbers;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Punto de venta (con la cuenta en forma de tirilla) e historial. */
final class SalesView extends StackPane {
    private final Services services;
    private final TextField search = new TextField();
    private final TableView<Product> catalog = Ui.table("No hay productos que coincidan.");
    private final TableView<CartItem> cart = Ui.table("Agrega productos a la cuenta.");
    private final Label total = Ui.label(Money.format(0), "total");
    private final TableView<Sale> history = Ui.table("No hay ventas registradas.");

    SalesView(Services services) {
        this.services = services;
        TabPane tabs = new TabPane(new Tab("Punto de venta", posTab()), new Tab("Historial", historyTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        getChildren().add(Ui.page("Vender", tabs));
        Ui.run(this::refresh);
    }

    private HBox posTab() {
        search.setId("search");
        search.setPromptText("Nombre o código, Enter para agregar");
        search.textProperty().addListener((o, old, text) -> Ui.run(this::searchProducts));
        search.setOnAction(e -> Ui.run(() -> {
            var found = catalog.getItems();
            Product match = found.stream().filter(p -> p.code().equalsIgnoreCase(search.getText().trim()))
                    .findFirst().orElse(found.size() == 1 ? found.get(0) : null);
            if (match == null) {
                throw new AppException("Escribe un código exacto o selecciona un producto de la lista.");
            }
            add(match, 1);
            search.clear();
        }));
        catalog.setId("catalog");
        Ui.column(catalog, "Código", 80, Product::code);
        Ui.column(catalog, "Producto", 180, Product::name);
        Ui.column(catalog, "Precio", 90, p -> Money.format(p.salePrice()));
        Ui.column(catalog, "Stock", 60, Product::stock);
        catalog.setRowFactory(t -> {
            TableRow<Product> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    Ui.run(() -> add(row.getItem(), 1));
                }
            });
            return row;
        });
        Button addButton = Ui.button("Agregar a la cuenta", null, () -> add(Ui.selected(catalog), 1));
        addButton.setId("add");
        VBox left = new VBox(10, search, catalog, addButton);
        HBox.setHgrow(left, Priority.ALWAYS);

        Ui.column(cart, "Producto", 150, i -> i.product().name());
        Ui.column(cart, "Cant.", 55, CartItem::quantity);
        Ui.column(cart, "Subtotal", 95, i -> Money.format(i.subtotal()));
        Button charge = Ui.button("Registrar venta", "primary", this::charge);
        charge.setId("charge");
        charge.setMaxWidth(Double.MAX_VALUE);
        VBox ticket = new VBox(10, Ui.label("Cuenta", "section"), cart,
                Ui.row(Ui.button("Cambiar cantidad", null, this::changeQuantity),
                        Ui.button("Quitar", "danger", () -> {
                            cart.getItems().remove(Ui.selected(cart));
                            updateTotal();
                        })),
                Ui.row(new Label("Total"), Ui.spacer(), total), charge);
        ticket.getStyleClass().add("ticket");
        ticket.setPrefWidth(340);
        ticket.setMinWidth(340);
        HBox box = new HBox(16, left, ticket);
        box.getStyleClass().add("tab-body");
        return box;
    }

    private VBox historyTab() {
        Ui.column(history, "Venta", 80, Sale::id);
        Ui.column(history, "Fecha", 200, Sale::createdAt);
        Ui.column(history, "Vendedor", 160, Sale::seller);
        Ui.column(history, "Total", 140, s -> Money.format(s.total()));
        VBox box = new VBox(10, history, Ui.button("Ver detalle", null, this::details));
        box.getStyleClass().add("tab-body");
        return box;
    }

    private void searchProducts() {
        catalog.getItems().setAll(services.products().search(search.getText()));
    }

    private void refresh() {
        searchProducts();
        history.getItems().setAll(services.sales().latest(500));
    }

    private void add(Product product, int quantity) {
        int current = cart.getItems().stream().filter(i -> i.product().id() == product.id())
                .mapToInt(CartItem::quantity).sum();
        put(product, current + quantity);
    }

    private void put(Product product, int quantity) {
        if (quantity <= 0) {
            throw new AppException("La cantidad debe ser mayor que cero.");
        }
        if (quantity > product.stock()) {
            throw new AppException("Solo hay " + product.stock() + " unidades de " + product.name() + ".");
        }
        var items = cart.getItems();
        CartItem item = new CartItem(product, quantity);
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).product().id() == product.id()) {
                items.set(i, item);
                updateTotal();
                return;
            }
        }
        items.add(item);
        updateTotal();
    }

    private void changeQuantity() {
        CartItem item = Ui.selected(cart);
        TextField quantity = new TextField(String.valueOf(item.quantity()));
        Ui.form(item.product().name(),
                () -> put(item.product(), Numbers.parseQuantity(quantity.getText(), "La cantidad")),
                "Cantidad", quantity);
    }

    private void updateTotal() {
        total.setText(Money.format(cart.getItems().stream().mapToLong(CartItem::subtotal).sum()));
    }

    private void charge() {
        if (!cart.getItems().isEmpty() && !Ui.confirm("¿Registrar la venta por " + total.getText() + "?")) {
            return;
        }
        long id = services.sales().register(java.util.List.copyOf(cart.getItems()));
        cart.getItems().clear();
        updateTotal();
        refresh();
        Ui.info("Venta #" + id + " registrada.");
    }

    private void details() {
        Sale sale = Ui.selected(history);
        StringBuilder text = new StringBuilder("Venta #" + sale.id() + "\n" + sale.createdAt()
                + " · " + sale.seller() + "\n\n");
        for (SaleLine line : services.sales().lines(sale.id())) {
            text.append(line.quantity()).append(" × ").append(line.productName()).append(" (")
                    .append(Money.format(line.unitPrice())).append(") = ")
                    .append(Money.format(line.subtotal())).append('\n');
        }
        Ui.info(text.append("\nTotal: ").append(Money.format(sale.total())).toString());
    }
}
