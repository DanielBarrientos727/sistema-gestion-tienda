package co.sgt.view;

import co.sgt.config.Services;
import co.sgt.model.DaySummary;
import co.sgt.model.Sale;
import co.sgt.util.Money;
import java.util.function.Consumer;
import javafx.scene.control.TableView;
import javafx.scene.layout.*;

final class DashboardView extends StackPane {
    DashboardView(Services services, Consumer<String> open) {
        DaySummary day = services.sales().today();
        boolean admin = services.session().require().isAdmin();

        HBox stats = new HBox(14,
                stat("Productos registrados", String.valueOf(day.products()), false),
                stat("Con existencias bajas", String.valueOf(day.lowStock()), day.lowStock() > 0),
                stat(admin ? "Ventas de hoy" : "Mis ventas de hoy", String.valueOf(day.salesToday()), false),
                stat(admin ? "Ingresos de hoy" : "Mis ingresos de hoy", Money.format(day.revenueToday()), false));

        HBox shortcuts = Ui.row(
                Ui.button("Nueva venta", "primary", () -> open.accept("Vender")),
                Ui.button("Ver productos", null, () -> open.accept("Productos")),
                Ui.button("Ver inventario", null, () -> open.accept("Inventario")));

        TableView<Sale> recent = Ui.table("Aún no hay ventas. Registra la primera desde Vender.");
        Ui.column(recent, "Venta", 80, Sale::id);
        Ui.column(recent, "Fecha", 200, Sale::createdAt);
        Ui.column(recent, "Vendedor", 160, Sale::seller);
        Ui.column(recent, "Total", 140, s -> Money.format(s.total()));
        recent.getItems().setAll(services.sales().latest(8));

        getChildren().add(Ui.page("Resumen del día", stats, shortcuts,
                Ui.label("Últimas ventas", "section"), recent));
    }

    private static VBox stat(String name, String value, boolean warning) {
        VBox card = new VBox(4, Ui.label(name, "muted"), Ui.label(value, "stat-value"));
        card.getStyleClass().add("card");
        if (warning) {
            card.getStyleClass().add("warning");
        }
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }
}
